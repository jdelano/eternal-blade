package dev.eternalblade.forge;

import dev.eternalblade.armor.EternalMekaSuit;
import dev.eternalblade.item.EternalBladeItem;
import dev.eternalblade.registry.ModBlockEntities;
import dev.eternalblade.registry.ModItems;
import dev.eternalblade.relic.Relic;
import dev.eternalblade.relic.RelicItem;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import mekanism.common.registries.MekanismItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.DelegatingResourceHandler;
import net.neoforged.neoforge.transfer.RangedResourceHandler;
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
 * The Eternal Forge's panel: the Forge's inventory, power and work. It works like a powered furnace whose fuel is FE:
 *
 * <ul>
 * <li>One Eternium Blend and one netherite ingot make one Eternium Ingot, for {@link #ETERNIUM_COST} FE. It does this on
 * its own whenever both are in the input.</li>
 * <li>Once the Forge button is pressed, it forges a piece of the Eternal Armor from its MekaSuit piece and Eternium
 * Ingots in the input ({@link Job}): the Crown also fuses the nine Relics into it. The piece keeps what the MekaSuit
 * piece carried, its modules among them ({@link EternalMekaSuit#forge}).</li>
 * </ul>
 *
 * <p>It works only while the cube is whole and all nine different Relics are on its mounts (which it never uses up).
 * Power goes in through the Power Port with no cap: the more FE a tick, the sooner the job is done. It counts the FE put
 * toward the job in a 64-bit counter, since a job takes far more than an int holds, and takes only what the job still
 * needs, so nothing is wasted while it has nothing to do. FE already put in stays when the work stops for a while.
 */
public class EternalForgeBlockEntity extends BlockEntity {
    public static final int INPUTS = 12;
    public static final int OUTPUTS = 3;
    public static final int SLOTS = INPUTS + OUTPUTS;
    /** A minute of a 15M FE/t fusion plant. */
    public static final long ETERNIUM_COST = 18_000_000_000L;
    /**
     * Two minutes of the same plant. The armor's cost is mostly in its Eternium; forging the pieces is a step, not a wait.
     */
    public static final long CROWN_COST = 36_000_000_000L;
    /** A minute of the same plant: the chestplate, leggings and boots each, and the Blade. */
    public static final long PIECE_COST = 18_000_000_000L;

    /**
     * What the Forge is working on. The armor jobs each take their MekaSuit piece and Eternium Ingots, the Crown the nine
     * Relics too; the Blade takes an Atomic Disassembler and two Eternium Ingots. The costs are drafts.
     */
    public enum Job {
        NONE(0, null, 0),
        ETERNIUM(ETERNIUM_COST, null, 0),
        CROWN(CROWN_COST, EquipmentSlot.HEAD, 5),
        CHESTPLATE(PIECE_COST, EquipmentSlot.CHEST, 8),
        LEGGINGS(PIECE_COST, EquipmentSlot.LEGS, 7),
        BOOTS(PIECE_COST, EquipmentSlot.FEET, 4),
        BLADE(PIECE_COST, null, 2);

        /** The armor jobs. */
        public static final List<Job> ARMOR = List.of(CROWN, CHESTPLATE, LEGGINGS, BOOTS);
        /** What the Forge button orders: the armor pieces and the Blade, in the order it picks between them. */
        public static final List<Job> FORGED = List.of(CROWN, CHESTPLATE, LEGGINGS, BOOTS, BLADE);

        public final long cost;
        /** The armor piece it makes, or null. */
        public final @Nullable EquipmentSlot slot;
        public final int ingots;

        Job(long cost, @Nullable EquipmentSlot slot, int ingots) {
            this.cost = cost;
            this.slot = slot;
            this.ingots = ingots;
        }

        public boolean armor() {
            return slot != null;
        }

        /** Whether the Forge button orders it: an armor piece or the Blade. */
        public boolean forged() {
            return armor() || this == BLADE;
        }

        /** The piece it makes. */
        public Item piece() {
            return this == BLADE ? ModItems.ETERNAL_BLADE.get() : ModItems.ETERNAL_ARMOR.get(slot).get();
        }
    }

    private final ItemStacksResourceHandler items = new ItemStacksResourceHandler(SLOTS) {
        @Override
        public boolean isValid(int index, ItemResource resource) {
            // The outputs take whatever the Forge makes (the hatch and the screen let nothing else in).
            return index >= INPUTS || isIngredient(resource);
        }

        @Override
        protected void onContentsChanged(int index, ItemStack previousContents) {
            setChanged();
        }
    };
    private final ResourceHandler<ItemResource> inputs = RangedResourceHandler.of(items, 0, INPUTS);
    private final ResourceHandler<ItemResource> outputs = RangedResourceHandler.of(items, INPUTS, SLOTS);
    /** What the Input Hatch offers: the input slots, which take only the Forge's ingredients and give nothing back. */
    private final ResourceHandler<ItemResource> inputHatch = new DelegatingResourceHandler<>(inputs) {
        @Override
        public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
            return 0;
        }
    };
    /** What the Output Hatch offers: the output slots, which give up what the Forge made and take nothing. */
    private final ResourceHandler<ItemResource> outputHatch = new DelegatingResourceHandler<>(outputs) {
        @Override
        public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
            return 0;
        }
    };
    private final Energy energy = new Energy();

    /** FE put toward the job. */
    private long stored;
    /** The armor piece the Forge button ordered, made before any more Eternium; null if none. */
    private @Nullable Job ordered;
    // Worked out each tick, for the energy handler and the screen.
    private Job job = Job.NONE;
    /** The first armor piece whose ingredients are in, with room for it, which the Forge button would order. */
    private Job ready = Job.NONE;
    private int mounted;
    private long received;
    private long rate;

    public EternalForgeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ETERNAL_FORGE.get(), pos, state);
    }

    /** What the input slots take: the Blend, netherite ingots, Eternium Ingots, Relics, MekaSuit pieces and Atomic Disassemblers. */
    public static boolean isIngredient(ItemResource resource) {
        if (resource.is(ModItems.ETERNIUM_BLEND.get()) || resource.is(Items.NETHERITE_INGOT)
                || resource.is(ModItems.ETERNIUM_INGOT.get()) || resource.getItem() instanceof RelicItem
                || resource.is(MekanismItems.ATOMIC_DISASSEMBLER.get())) return true;
        for (Job job : Job.ARMOR) {
            if (resource.is(EternalMekaSuit.mekaSuitPiece(job.slot))) return true;
        }
        return false;
    }

    public ItemStacksResourceHandler items() {
        return items;
    }

    public ResourceHandler<ItemResource> inputHatch() {
        return inputHatch;
    }

    public ResourceHandler<ItemResource> outputHatch() {
        return outputHatch;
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

    // --- Work

    public static void serverTick(Level level, BlockPos pos, BlockState state, EternalForgeBlockEntity forge) {
        if (level instanceof ServerLevel server) forge.tick(server);
    }

    private void tick(ServerLevel level) {
        if (level.getGameTime() % 20 == 0) {
            checkStructure(level);
            rate = received / 20;
            received = 0;
        }
        boolean formed = isFormed();
        mounted = formed ? countMounted(level) : 0;
        boolean working = formed && mounted == Relic.values().length;
        ready = Job.NONE;
        if (working) {
            for (Job piece : Job.FORGED) {
                if (canForge(level, piece)) {
                    ready = piece;
                    break;
                }
            }
        }
        boolean orderedFits = ordered != null && working && canForge(level, ordered);
        // An order stands while its ingredients are in, even with no room for the piece yet.
        if (ordered != null && !orderedFits && !hasIngredients(ordered)) ordered = null;
        job = !working ? Job.NONE : orderedFits ? ordered : canForgeEternium() ? Job.ETERNIUM : Job.NONE;
        if (job != Job.NONE && stored >= job.cost) finish(level, job);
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

    private boolean canForgeEternium() {
        try (Transaction tx = Transaction.openRoot()) {
            return takeEterniumIngredients(tx) && outputs.insert(ItemResource.of(ModItems.ETERNIUM_INGOT.get()), 1, tx) == 1;
        }
    }

    private boolean canForge(ServerLevel level, Job armor) {
        try (Transaction tx = Transaction.openRoot()) {
            return forgeArmor(level, armor, tx);
        }
    }

    private boolean hasIngredients(Job armor) {
        try (Transaction tx = Transaction.openRoot()) {
            return takeArmorIngredients(armor, tx) != null;
        }
    }

    private boolean takeEterniumIngredients(TransactionContext tx) {
        return inputs.extract(ItemResource.of(ModItems.ETERNIUM_BLEND.get()), 1, tx) == 1
                && inputs.extract(ItemResource.of(Items.NETHERITE_INGOT), 1, tx) == 1;
    }

    /**
     * Takes a forging job's ingredients: its Eternium Ingots, the nine Relics for the Crown, and what it's forged from (a
     * MekaSuit piece, or the Blade's Atomic Disassembler), as it is (modules, tanks, enchantments, power), which it
     * gives back; null if any is missing.
     */
    private @Nullable ItemResource takeArmorIngredients(Job armor, TransactionContext tx) {
        if (armor == Job.CROWN) {
            for (Relic relic : Relic.values()) {
                if (inputs.extract(ItemResource.of(relic.item()), 1, tx) != 1) return null;
            }
        }
        if (inputs.extract(ItemResource.of(ModItems.ETERNIUM_INGOT.get()), armor.ingots, tx) != armor.ingots) return null;
        Item from = armor == Job.BLADE ? MekanismItems.ATOMIC_DISASSEMBLER.get() : EternalMekaSuit.mekaSuitPiece(armor.slot);
        for (int i = 0; i < inputs.size(); i++) {
            ItemResource resource = inputs.getResource(i);
            if (resource.is(from) && inputs.extract(i, resource, 1, tx) == 1) return resource;
        }
        return null;
    }

    /** Takes a forging job's ingredients and puts the piece (and any modules an armor piece gave back) in the output. */
    private boolean forgeArmor(ServerLevel level, Job armor, TransactionContext tx) {
        ItemResource mekaSuit = takeArmorIngredients(armor, tx);
        if (mekaSuit == null) return false;
        if (armor == Job.BLADE) {
            ItemStack blade = EternalBladeItem.forgedFrom(mekaSuit.toStack(1));
            return outputs.insert(ItemResource.of(blade), 1, tx) == 1;
        }
        EternalMekaSuit.Forged forged = EternalMekaSuit.forge(mekaSuit.toStack(1), armor.slot, level.registryAccess());
        if (outputs.insert(ItemResource.of(forged.piece()), 1, tx) != 1) return false;
        for (ItemStack back : forged.returned()) {
            if (outputs.insert(ItemResource.of(back), back.getCount(), tx) != back.getCount()) return false;
        }
        return true;
    }

    private void finish(ServerLevel level, Job done) {
        try (Transaction tx = Transaction.openRoot()) {
            boolean ok = done.forged() ? forgeArmor(level, done, tx)
                    : takeEterniumIngredients(tx) && outputs.insert(ItemResource.of(ModItems.ETERNIUM_INGOT.get()), 1, tx) == 1;
            if (!ok) return;
            tx.commit();
        }
        stored -= done.cost;
        setChanged();
        BlockPos pos = getBlockPos();
        if (done.forged()) {
            ordered = null;
            level.playSound(null, pos, SoundEvents.END_PORTAL_SPAWN, SoundSource.BLOCKS, 1.0f, 1.0f);
            level.playSound(null, pos, done == Job.CROWN ? SoundEvents.TOTEM_USE : done == Job.BLADE ? SoundEvents.TRIDENT_RETURN
                    : SoundEvents.ARMOR_EQUIP_NETHERITE.value(), SoundSource.BLOCKS, 1.0f, 0.8f);
        } else {
            level.playSound(null, pos, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 1.0f, 0.6f);
            level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 1.0f, 0.8f);
        }
    }

    /** The Forge button: forge the armor piece or Blade whose ingredients are in next (the first, if more than one's are). */
    public boolean orderArmor() {
        if (ready == Job.NONE || ordered != null) return false;
        ordered = ready;
        setChanged();
        return true;
    }

    /** Drops what's in the Forge when the panel is broken. */
    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level == null) return;
        for (int i = 0; i < SLOTS; i++) {
            ItemStack stack = items.getResource(i).toStack(items.getAmountAsInt(i));
            if (!stack.isEmpty()) Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack);
        }
    }

    // --- Power

    /**
     * The Forge's power: it takes FE only while it has a job, and only as much as the job still needs, in a 64-bit count.
     * Nothing can be taken back out.
     */
    private final class Energy extends SnapshotJournal<Long> implements EnergyHandler {
        @Override
        public long getAmountAsLong() {
            return stored;
        }

        @Override
        public long getCapacityAsLong() {
            return Math.max(stored, job.cost);
        }

        @Override
        public int insert(int amount, TransactionContext transaction) {
            TransferPreconditions.checkNonNegative(amount);
            if (job == Job.NONE) return 0;
            int accepted = (int) Math.min(amount, Math.max(0, job.cost - stored));
            if (accepted > 0) {
                updateSnapshots(transaction);
                stored += accepted;
            }
            return accepted;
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

    public static final int DATA_COUNT = 14;
    public static final int FLAG_FORMED = 1;
    /** Where the flags value keeps the job, the piece ready to order and the piece ordered: three bits each. */
    public static final int JOB_SHIFT = 1, READY_SHIFT = 4, ORDERED_SHIFT = 7;

    /**
     * For the screen: the FE stored, the job's cost and the FE a tick coming in (16 bits a value), flags (with the job, the
     * piece ready to order and the piece ordered, {@link Job#NONE} for none) and the Relics mounted.
     */
    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            if (index < 12) {
                long value = index < 4 ? stored : index < 8 ? job.cost : rate;
                return (int) ((value >>> (16 * (index % 4))) & 0xFFFF);
            }
            if (index == 12) {
                return (isFormed() ? FLAG_FORMED : 0) | job.ordinal() << JOB_SHIFT | ready.ordinal() << READY_SHIFT
                        | (ordered == null ? Job.NONE : ordered).ordinal() << ORDERED_SHIFT;
            }
            return mounted;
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
        items.serialize(output);
        output.putLong("stored", stored);
        if (ordered != null) output.putString("ordered", ordered.name());
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        items.deserialize(input);
        stored = Math.max(0, input.getLongOr("stored", 0));
        String order = input.getStringOr("ordered", input.getBooleanOr("crown_ordered", false) ? Job.CROWN.name() : "");
        ordered = Job.FORGED.stream().filter(piece -> piece.name().equals(order)).findFirst().orElse(null);
    }
}
