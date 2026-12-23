package dev.eternalblade.forge;

import dev.eternalblade.armor.EternalArmorItem;
import dev.eternalblade.recipe.ForgingRecipe;
import dev.eternalblade.registry.ModBlockEntities;
import dev.eternalblade.registry.ModItems;
import dev.eternalblade.registry.ModRecipes;
import dev.eternalblade.registry.ModSounds;
import dev.eternalblade.relic.Relic;
import dev.eternalblade.story.Stings;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.DelegatingResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jspecify.annotations.Nullable;

/**
 * The Eternal Forge's panel: a 3×3 crafting grid that runs on FE (DESIGN.md, "The Eternal Forge"). Lay a forging
 * recipe ({@link ForgingRecipe}) in the grid and press Craft, or pulse the Forge Interface with redstone: the Forge
 * takes the recipe's FE through its Power Port, the arrow filling as it comes in, and when it's all in, uses up one of
 * each item in the grid and puts what it made in the output. Nothing starts on its own, so nothing laid in the grid is
 * used up by accident. A piece made from another item keeps what that carried (an Eternal Armor piece its MekaSuit
 * piece's modules); modules it can't take come back into the grid where the MekaSuit piece was.
 *
 * <p>Each press makes one; presses wait while there's no room in the output, and are dropped once the grid stops
 * holding a recipe, so a stray pulse can't later make something a player is still laying out. It works only while the
 * cube is whole and all nine different Relics are on its mounts (which it never uses up). Power goes in with no cap: the
 * more FE a tick, the sooner it's done. It counts the FE in 64 bits and takes only what the craft still needs, so none
 * is wasted while it has nothing to do; FE already put in stays when the work stops for a while.
 */
public class EternalForgeBlockEntity extends BlockEntity {
    /** The grid's slots, in reading order, then the output. */
    public static final int GRID = 9, OUTPUT = 9, SLOTS = 10;
    /** The most presses it keeps waiting. */
    public static final int MAX_QUEUED = 64;
    /** The size of the inventory a Forge kept before it had a grid (twelve inputs and three outputs). */
    private static final int OLD_SLOTS = 15;

    private final ItemStacksResourceHandler items = new ItemStacksResourceHandler(SLOTS) {
        @Override
        protected void onContentsChanged(int index, ItemStack previousContents) {
            changed = true;
            setChanged();
        }
    };
    /**
     * What the Forge Interface offers: slots 0 to 8 are the grid in reading order (as the screen shows it), which take
     * the Forge's ingredients in and give nothing back; slot 9 is the output, which gives up what the Forge made and
     * takes nothing.
     */
    private final ResourceHandler<ItemResource> interfaceHandler = new DelegatingResourceHandler<>(items) {
        @Override
        public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
            return index < GRID && isIngredient(resource) ? super.insert(index, resource, amount, transaction) : 0;
        }

        @Override
        public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
            return index == OUTPUT ? super.extract(index, resource, amount, transaction) : 0;
        }
    };
    private final Energy energy = new Energy();

    /** FE put toward the craft. */
    private long stored;
    /**
     * The most FE the Forge stores ahead of a craft: what the dearest recipe takes (the Eternal Blade's 36 billion), so a
     * craft can start fully charged. A dearer recipe, should one be added, still fills to its own cost while it's forged.
     */
    public static final long CAPACITY = 36_000_000_000L;
    /** Presses of Craft (or pulses on the Interface) waiting. */
    private int queued;
    /** What a Forge saved before it had a grid held, put back on its first tick. */
    private List<ItemStack> old = List.of();
    /** The grid or output changed (or a second went by) since the recipe was last worked out. */
    private boolean changed = true;
    // Worked out each tick, for the energy handler and the screen.
    private @Nullable RecipeHolder<ForgingRecipe> recipe;
    private boolean room;
    private @Nullable RecipeHolder<ForgingRecipe> job;
    private int mounted;
    private long received;
    private long rate;

    public EternalForgeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ETERNAL_FORGE.get(), pos, state);
    }

    public ItemStacksResourceHandler items() {
        return items;
    }

    public ResourceHandler<ItemResource> interfaceHandler() {
        return interfaceHandler;
    }

    public EnergyHandler energy() {
        return energy;
    }

    public boolean isFormed() {
        BlockState state = getBlockState();
        return state.hasProperty(ForgeStructure.FORMED) && state.getValue(ForgeStructure.FORMED);
    }

    private Direction right() {
        return getBlockState().getValue(ForgeStructure.FACING);
    }

    /** Whether some forging recipe takes the item: what the Interface lets into the grid. */
    private boolean isIngredient(ItemResource resource) {
        if (!(level instanceof ServerLevel server)) return false;
        ItemStack stack = resource.toStack(1);
        for (RecipeHolder<ForgingRecipe> holder : server.recipeAccess().recipeMap().byType(ModRecipes.FORGING_TYPE.get())) {
            for (Optional<Ingredient> ingredient : holder.value().pattern().ingredients()) {
                if (ingredient.isPresent() && ingredient.get().test(stack)) return true;
            }
        }
        return false;
    }

    // --- Work

    public static void serverTick(Level level, BlockPos pos, BlockState state, EternalForgeBlockEntity forge) {
        if (level instanceof ServerLevel server) forge.tick(server);
    }

    private void tick(ServerLevel level) {
        if (!old.isEmpty()) putBackOld(level);
        if (level.getGameTime() % 20 == 0) {
            checkStructure(level);
            rate = received / 20;
            received = 0;
            changed = true; // the recipes may have been reloaded
        }
        boolean formed = isFormed();
        mounted = formed ? countMounted(level) : 0;
        boolean working = formed && mounted == Relic.values().length;
        if (changed) {
            changed = false;
            recipe = level.recipeAccess().getRecipeFor(ModRecipes.FORGING_TYPE.get(), input(), level).orElse(null);
            room = recipe != null && canCraft(level, recipe.value());
            // No more presses wait than the grid can make, so none is left over for whatever is laid in it next.
            int most = recipe == null ? 0 : batches();
            if (queued > most) {
                queued = most;
                setChanged();
            }
        }
        job = working && queued > 0 && room ? recipe : null;
        if (job != null && stored >= job.value().energy()) finish(level, job.value());
    }

    /** The grid's items, as stacks in reading order. */
    private List<ItemStack> grid() {
        List<ItemStack> grid = new ArrayList<>(GRID);
        for (int i = 0; i < GRID; i++) grid.add(items.getResource(i).toStack(items.getAmountAsInt(i)));
        return grid;
    }

    /** The grid as a crafting input, trimmed to the rows and columns that hold anything, as a crafting table's is. */
    private CraftingInput input() {
        return CraftingInput.ofPositioned(3, 3, grid()).input();
    }

    /** How many times over the grid's items make its recipe: each craft uses one from every slot that holds any. */
    private int batches() {
        int batches = Integer.MAX_VALUE;
        for (int i = 0; i < GRID; i++) {
            if (!items.getResource(i).isEmpty()) batches = Math.min(batches, items.getAmountAsInt(i));
        }
        return batches == Integer.MAX_VALUE ? 0 : batches;
    }

    private boolean canCraft(ServerLevel level, ForgingRecipe recipe) {
        try (Transaction tx = Transaction.openRoot()) {
            return craft(level, recipe, tx);
        }
    }

    /**
     * Uses up one of each item in the grid and puts what the recipe makes in the output, and anything that comes back
     * (a MekaSuit piece's Energy Units) in the grid, where the MekaSuit piece was if there's room.
     */
    private boolean craft(ServerLevel level, ForgingRecipe recipe, TransactionContext tx) {
        List<ItemStack> grid = grid();
        ForgingRecipe.Forged forged = recipe.forge(grid, level.registryAccess());
        int from = recipe.fromIndex(grid);
        for (int i = 0; i < GRID; i++) {
            ItemResource resource = items.getResource(i);
            if (!resource.isEmpty() && items.extract(i, resource, 1, tx) != 1) return false;
        }
        ItemStack made = forged.result();
        if (items.insert(OUTPUT, ItemResource.of(made), made.getCount(), tx) != made.getCount()) return false;
        for (ItemStack back : forged.returned()) {
            int left = back.getCount();
            if (from >= 0) left -= items.insert(from, ItemResource.of(back), left, tx);
            for (int i = 0; i < GRID && left > 0; i++) left -= items.insert(i, ItemResource.of(back), left, tx);
            if (left > 0) return false;
        }
        return true;
    }

    private void finish(ServerLevel level, ForgingRecipe done) {
        try (Transaction tx = Transaction.openRoot()) {
            if (!craft(level, done, tx)) return;
            tx.commit();
        }
        stored -= done.energy();
        queued--;
        setChanged();
        BlockPos pos = getBlockPos();
        ItemStack made = done.result();
        if (made.is(ModItems.ETERNIUM_INGOT.get())) {
            level.playSound(null, pos, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 1.0f, 0.6f);
            level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 1.0f, 0.8f);
        } else {
            level.playSound(null, pos, SoundEvents.END_PORTAL_SPAWN, SoundSource.BLOCKS, 1.0f, 1.0f);
            if (made.is(ModItems.ETERNAL_BLADE.get())) Stings.playNear(level, pos, ModSounds.BLADE_FORGED, Stings.BLADE_TICKS);
            level.playSound(null, pos, made.is(ModItems.ETERNAL_BLADE.get()) ? SoundEvents.TRIDENT_RETURN
                    : made.is(ModItems.ETERNIUM_PAXEL.get()) ? SoundEvents.ANVIL_USE
                    : made.getItem() instanceof EternalArmorItem ? SoundEvents.ARMOR_EQUIP_NETHERITE.value() : SoundEvents.TOTEM_USE,
                    SoundSource.BLOCKS, 1.0f, 0.8f);
        }
    }

    /**
     * The Craft button, or a redstone pulse on the Interface: make what's in the grid, once more. The next tick drops
     * presses past what the grid can make.
     */
    public void press() {
        if (queued >= MAX_QUEUED) return;
        queued++;
        changed = true;
        setChanged();
    }

    /** Checks the cube once a second: lights a Forge that has just been made whole, and puts out one that has broken. */
    public void checkStructure(ServerLevel level) {
        BlockPos pos = getBlockPos();
        Direction facing = right();
        if (!ForgeStructure.loaded(level, pos, facing)) return;
        if (isFormed()) {
            if (!ForgeStructure.problems(level, pos, facing).isEmpty()) {
                ForgeStructure.unform(level, pos, facing);
                level.playSound(null, pos, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 1.0f, 0.7f);
            }
            return;
        }
        Direction right = ForgeStructure.find(level, pos, facing);
        if (right != null) {
            ForgeStructure.form(level, pos, right);
            level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.5f, 0.7f);
        }
    }

    /** What's in the wrong place, to tell a player who uses an unfinished Forge. */
    public @Nullable Component problem(ServerLevel level) {
        List<ForgeStructure.Problem> problems = ForgeStructure.closest(level, getBlockPos(), right());
        if (problems.isEmpty()) return null;
        ForgeStructure.Problem first = problems.getFirst();
        BlockPos at = first.pos();
        return Component.translatable("message.eternalblade.forge_incomplete", problems.size(),
                Component.translatable("message.eternalblade.forge_part." + first.role().name().toLowerCase(java.util.Locale.ROOT)),
                at.getX(), at.getY(), at.getZ());
    }

    private int countMounted(Level level) {
        Set<Relic> relics = EnumSet.noneOf(Relic.class);
        for (BlockPos pos : ForgeStructure.mounts(getBlockPos(), right())) {
            if (level.getBlockEntity(pos) instanceof RelicMountBlockEntity mount && mount.mounted() != null) relics.add(mount.mounted());
        }
        return relics.size();
    }

    /** Puts what a Forge saved before it had a grid held into the grid and output, dropping what doesn't fit. */
    private void putBackOld(ServerLevel level) {
        BlockPos pos = getBlockPos();
        for (ItemStack stack : old) {
            int left = stack.getCount();
            try (Transaction tx = Transaction.openRoot()) {
                for (int i = 0; i < SLOTS && left > 0; i++) left -= items.insert(i, ItemResource.of(stack), left, tx);
                tx.commit();
            }
            if (left > 0) Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, stack.copyWithCount(left));
        }
        old = List.of();
        setChanged();
    }

    /** Drops what's in the Forge when the panel is broken. */
    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level == null) return;
        List<ItemStack> drops = new ArrayList<>(old);
        for (int i = 0; i < SLOTS; i++) drops.add(items.getResource(i).toStack(items.getAmountAsInt(i)));
        for (ItemStack stack : drops) {
            if (!stack.isEmpty()) Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack);
        }
    }

    // --- Power

    /**
     * The Forge's power, in a 64-bit count: whenever it's whole it takes FE up to {@link #CAPACITY} (or the craft's cost,
     * if that's more), crafting or not, so it charges ahead like any machine and a craft whose power is stored finishes
     * the moment Craft is pressed (John's call). Nothing can be taken back out.
     */
    private final class Energy extends SnapshotJournal<Long> implements EnergyHandler {
        @Override
        public long getAmountAsLong() {
            return stored;
        }

        @Override
        public long getCapacityAsLong() {
            return Math.max(stored, limit());
        }

        @Override
        public int insert(int amount, TransactionContext transaction) {
            TransferPreconditions.checkNonNegative(amount);
            int accepted = (int) Math.min(amount, Math.max(0, limit() - stored));
            if (accepted > 0) {
                updateSnapshots(transaction);
                stored += accepted;
            }
            return accepted;
        }

        /** How full the Forge fills: its capacity, or the craft's cost if that's more. */
        private long limit() {
            return Math.max(CAPACITY, job == null ? 0 : job.value().energy());
        }

        @Override
        public int extract(int amount, TransactionContext transaction) {
            TransferPreconditions.checkNonNegative(amount);
            return 0;
        }

        @Override
        protected Long createSnapshot() {
            return stored;
        }

        @Override
        protected void revertToSnapshot(Long snapshot) {
            stored = snapshot;
        }

        @Override
        protected void onRootCommit(Long originalState) {
            if (stored != originalState) {
                received += stored - originalState;
                setChanged();
            }
        }
    }

    // --- What the screen shows

    public static final int DATA_COUNT = 17;
    public static final int FLAG_FORMED = 1, FLAG_RECIPE = 2, FLAG_ROOM = 4, FLAG_CRAFTING = 8;
    /** Where the flags value keeps the presses waiting. */
    public static final int QUEUED_SHIFT = 8;

    /**
     * For the screen: the FE stored, what the recipe in the grid takes and the FE a tick coming in (16 bits a value),
     * flags (with the presses waiting), the Relics mounted, and what the recipe in the grid makes (its item's number, in
     * two halves, or -1) and how many.
     */
    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            if (index < 12) {
                long value = index < 4 ? stored : index < 8 ? (recipe == null ? 0 : recipe.value().energy()) : rate;
                return (int) ((value >>> (16 * (index % 4))) & 0xFFFF);
            }
            if (index == 12) {
                return (isFormed() ? FLAG_FORMED : 0) | (recipe != null ? FLAG_RECIPE : 0) | (room ? FLAG_ROOM : 0)
                        | (job != null ? FLAG_CRAFTING : 0) | queued << QUEUED_SHIFT;
            }
            if (index == 13) return mounted;
            if (index == 16) return recipe == null ? 0 : recipe.value().result().getCount();
            int item = recipe == null ? -1 : BuiltInRegistries.ITEM.getId(recipe.value().result().getItem());
            return index == 14 ? item & 0xFFFF : (item >> 16) & 0xFFFF;
        }

        @Override
        public void set(int index, int value) {}

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public ContainerData data() {
        return data;
    }

    // --- Saving

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        items.serialize(output.child("forge"));
        if (!old.isEmpty()) output.store("old_items", ItemStack.CODEC.listOf(), old);
        output.putLong("stored", stored);
        output.putInt("queued", queued);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        Optional<ValueInput> forge = input.child("forge");
        List<ItemStack> kept = new ArrayList<>(input.read("old_items", ItemStack.CODEC.listOf()).orElse(List.of()));
        if (forge.isPresent()) {
            items.deserialize(forge.get());
        } else {
            // A Forge saved before it had a grid: its inputs and outputs go back in on its first tick.
            ItemStacksResourceHandler before = new ItemStacksResourceHandler(OLD_SLOTS);
            before.deserialize(input);
            for (int i = 0; i < before.size(); i++) {
                ItemStack stack = before.getResource(i).toStack(before.getAmountAsInt(i));
                if (!stack.isEmpty()) kept.add(stack);
            }
        }
        old = kept;
        stored = Math.max(0, input.getLongOr("stored", 0));
        queued = Math.clamp(input.getIntOr("queued", 0), 0, MAX_QUEUED);
        changed = true;
    }
}
