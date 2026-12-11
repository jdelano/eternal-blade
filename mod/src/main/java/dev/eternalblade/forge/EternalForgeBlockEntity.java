package dev.eternalblade.forge;

import dev.eternalblade.registry.ModBlockEntities;
import dev.eternalblade.registry.ModItems;
import dev.eternalblade.relic.Relic;
import dev.eternalblade.relic.RelicItem;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.ContainerData;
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
 * <li>Once the Forge button is pressed, the nine Relics and five Eternium Ingots in the input are fused into the Eternal
 * Crown, for {@link #CROWN_COST} FE.</li>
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
    /** Twenty minutes of the same plant. */
    public static final long CROWN_COST = 360_000_000_000L;
    public static final int CROWN_INGOTS = 5;

    public enum Job {
        NONE(0), ETERNIUM(ETERNIUM_COST), CROWN(CROWN_COST);

        public final long cost;

        Job(long cost) {
            this.cost = cost;
        }
    }

    private final ItemStacksResourceHandler items = new ItemStacksResourceHandler(SLOTS) {
        @Override
        public boolean isValid(int index, ItemResource resource) {
            return index < INPUTS ? isIngredient(resource) : resource.is(ModItems.ETERNIUM_INGOT.get()) || resource.is(crown());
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
    /** The Forge button was pressed: fuse the Crown before making more Eternium. */
    private boolean crownOrdered;
    // Worked out each tick, for the energy handler and the screen.
    private Job job = Job.NONE;
    private boolean crownReady;
    private int mounted;
    private long received;
    private long rate;

    public EternalForgeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ETERNAL_FORGE.get(), pos, state);
    }

    private static net.minecraft.world.item.Item crown() {
        return ModItems.ETERNAL_ARMOR.get(EquipmentSlot.HEAD).get();
    }

    /** What the input slots take: the Blend, netherite ingots, Eternium Ingots and Relics. */
    public static boolean isIngredient(ItemResource resource) {
        return resource.is(ModItems.ETERNIUM_BLEND.get()) || resource.is(Items.NETHERITE_INGOT)
                || resource.is(ModItems.ETERNIUM_INGOT.get()) || resource.getItem() instanceof RelicItem;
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
        boolean ready = formed && mounted == Relic.values().length;
        crownReady = ready && canForgeCrown();
        if (crownOrdered && !crownReady && !hasCrownIngredients()) crownOrdered = false;
        job = !ready ? Job.NONE : crownOrdered && crownReady ? Job.CROWN : canForgeEternium() ? Job.ETERNIUM : Job.NONE;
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

    private boolean canForgeCrown() {
        try (Transaction tx = Transaction.openRoot()) {
            return takeCrownIngredients(tx) && outputs.insert(ItemResource.of(crown()), 1, tx) == 1;
        }
    }

    private boolean hasCrownIngredients() {
        try (Transaction tx = Transaction.openRoot()) {
            return takeCrownIngredients(tx);
        }
    }

    private boolean takeEterniumIngredients(TransactionContext tx) {
        return inputs.extract(ItemResource.of(ModItems.ETERNIUM_BLEND.get()), 1, tx) == 1
                && inputs.extract(ItemResource.of(Items.NETHERITE_INGOT), 1, tx) == 1;
    }

    private boolean takeCrownIngredients(TransactionContext tx) {
        for (Relic relic : Relic.values()) {
            if (inputs.extract(ItemResource.of(relic.item()), 1, tx) != 1) return false;
        }
        return inputs.extract(ItemResource.of(ModItems.ETERNIUM_INGOT.get()), CROWN_INGOTS, tx) == CROWN_INGOTS;
    }

    private void finish(ServerLevel level, Job done) {
        try (Transaction tx = Transaction.openRoot()) {
            boolean ok = done == Job.CROWN
                    ? takeCrownIngredients(tx) && outputs.insert(ItemResource.of(crown()), 1, tx) == 1
                    : takeEterniumIngredients(tx) && outputs.insert(ItemResource.of(ModItems.ETERNIUM_INGOT.get()), 1, tx) == 1;
            if (!ok) return;
            tx.commit();
        }
        stored -= done.cost;
        setChanged();
        BlockPos pos = getBlockPos();
        if (done == Job.CROWN) {
            crownOrdered = false;
            level.playSound(null, pos, SoundEvents.END_PORTAL_SPAWN, SoundSource.BLOCKS, 1.0f, 1.0f);
            level.playSound(null, pos, SoundEvents.TOTEM_USE, SoundSource.BLOCKS, 1.0f, 0.8f);
        } else {
            level.playSound(null, pos, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 1.0f, 0.6f);
            level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 1.0f, 0.8f);
        }
    }

    /** The Forge button: fuse the Crown next, if its ingredients are in. */
    public boolean orderCrown() {
        if (!crownReady) return false;
        crownOrdered = true;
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
    public static final int FLAG_FORMED = 1, FLAG_CROWN_READY = 2, FLAG_CROWN_ORDERED = 4;

    /** For the screen: the FE stored, the job's cost and the FE a tick coming in (16 bits a value), flags and the Relics mounted. */
    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            if (index < 12) {
                long value = index < 4 ? stored : index < 8 ? job.cost : rate;
                return (int) ((value >>> (16 * (index % 4))) & 0xFFFF);
            }
            if (index == 12) {
                return (isFormed() ? FLAG_FORMED : 0) | (crownReady ? FLAG_CROWN_READY : 0) | (crownOrdered ? FLAG_CROWN_ORDERED : 0)
                        | job.ordinal() << 3;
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
        output.putBoolean("crown_ordered", crownOrdered);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        items.deserialize(input);
        stored = Math.max(0, input.getLongOr("stored", 0));
        crownOrdered = input.getBooleanOr("crown_ordered", false);
    }
}
