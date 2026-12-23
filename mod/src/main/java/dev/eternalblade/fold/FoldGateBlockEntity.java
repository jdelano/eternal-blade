package dev.eternalblade.fold;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.block.WaygatePortalBlock;
import dev.eternalblade.power.Power;
import dev.eternalblade.registry.ModBlockEntities;
import dev.eternalblade.registry.ModBlocks;
import dev.eternalblade.registry.ModItems;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.world.chunk.RegisterTicketControllersEvent;
import net.neoforged.neoforge.common.world.chunk.TicketController;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jspecify.annotations.Nullable;

/**
 * The Fold Gate Controller (DESIGN.md, "The finale: the Fold"): one block of the Gate's frame ({@link FoldGateFrame}),
 * with a slot for the Fold Coordinates, or the Outer Fold's, and power going in on every side. The card decides where it
 * opens to: the arena, or the landing outside the arena's wall ({@link OuterFold}).
 *
 * <ul>
 * <li><b>Charging:</b> with the frame whole and the card in, it takes FE up to {@link #CHARGE}, and five seconds of
 * upkeep ({@link #RESERVE}) on top, in a 64-bit count. It takes nothing it has no use for.</li>
 * <li><b>Opening:</b> once charged, it spends the charge and the field fills the opening. Walking into it takes a
 * player into the Fold ({@link Fold#enterThrough}).</li>
 * <li><b>Keeping it open:</b> {@link #UPKEEP} FE every tick, from what it holds, which the power coming in tops up to
 * the five seconds' reserve. While the reserve runs down, it warns the players it let in, and anyone near it.</li>
 * <li><b>Collapse:</b> when the reserve can't pay a tick, the frame breaks, the card comes out (or is changed for the
 * other) or the controller is
 * broken, the field goes, the charge is gone, and the Fold throws out everyone who came through it
 * ({@link Fold#gateClosed}); with no one left in there, Entropy recovers. Opening it again takes a full charge.</li>
 * </ul>
 *
 * <p>While it's open it keeps its own chunk loaded, so it goes on drawing power with everyone in the Fold. The power
 * plant feeding it has to be loaded too, or the Gate starves.
 */
public class FoldGateBlockEntity extends BlockEntity {
    /** Opening: five minutes of a 15M FE/t plant (DESIGN.md's reference plant). */
    public static final long CHARGE = 90_000_000_000L;
    /** Keeping it open, every tick: about a quarter of the same plant. */
    public static final long UPKEEP = 4_000_000L;
    /** Five seconds of upkeep, held on top of the charge and kept topped up while it's open. */
    public static final long RESERVE = UPKEEP * 100;
    /** How long a gap in its power it warns of before collapsing, in ticks. */
    private static final int WARN_BELOW = 80;

    /** Keeps an open Gate's chunk loaded. A ticket whose controller isn't an open Gate any more is dropped when the world loads. */
    public static final TicketController TICKETS = new TicketController(EternalBlade.id("fold_gate"), (level, tickets) -> {
        for (BlockPos owner : List.copyOf(tickets.getBlockTickets().keySet())) {
            BlockState state = level.getBlockState(owner);
            if (!state.is(ModBlocks.FOLD_GATE_CONTROLLER.get()) || !state.getValue(FoldGateBlock.OPEN)) tickets.removeAllTickets(owner);
        }
    });

    /** Why a Gate closed. */
    public enum Reason {
        POWER, FRAME, CARD, BROKEN;

        public Component message() {
            return Component.translatable("message.eternalblade.gate.closed." + name().toLowerCase(Locale.ROOT));
        }
    }

    private final Energy energy = new Energy();
    /** The card's slot: either set of coordinates, one at most. Taking it out of an open Gate closes it (see tick). */
    private final ItemStacksResourceHandler cardSlot = new ItemStacksResourceHandler(1) {
        @Override
        public boolean isValid(int index, ItemResource resource) {
            return isCard(resource);
        }

        @Override
        protected int getCapacity(int index, ItemResource resource) {
            return 1;
        }

        @Override
        protected void onContentsChanged(int index, ItemStack previousContents) {
            setChanged();
        }
    };
    /** What's wrong with the frame as of the last check, while it isn't whole: how many places, and the first. */
    private int problems;
    private FoldGateFrame.@Nullable Problem firstProblem;
    /** FE held: the charge while it's closed, the reserve while it's open. */
    private long stored;
    private boolean open;
    /** Whether it opened to the Outer Fold, by the card it had then. */
    private boolean leadsOut;
    /** The frame it opened in, to clear the field from even after the frame breaks. */
    private @Nullable FoldGateFrame openFrame;
    /** The frame as of the last check, once a second; null if it isn't whole. */
    private @Nullable FoldGateFrame frame;
    private boolean checked;
    private long received;
    private long rate;

    public FoldGateBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FOLD_GATE.get(), pos, state);
    }

    public static void registerTickets(IEventBus modBus) {
        modBus.addListener((RegisterTicketControllersEvent event) -> event.register(TICKETS));
    }

    public EnergyHandler energy() {
        return energy;
    }

    public boolean isOpen() {
        return open;
    }

    /** Whether it's a card the Gate takes: the Fold Coordinates, or the Outer Fold's. */
    static boolean isCard(ItemResource resource) {
        return resource.is(ModItems.FOLD_COORDINATES.get()) || resource.is(ModItems.OUTER_FOLD_COORDINATES.get());
    }

    /** Whether the open Gate leads to the Outer Fold, and not to the arena. */
    public boolean leadsOut() {
        return open && leadsOut;
    }

    private boolean cardLeadsOut() {
        return cardSlot.getResource(0).is(ModItems.OUTER_FOLD_COORDINATES.get());
    }

    public ItemStacksResourceHandler cardSlot() {
        return cardSlot;
    }

    public boolean hasCard() {
        return !cardSlot.getResource(0).isEmpty();
    }

    public @Nullable FoldGateFrame openFrame() {
        return open ? openFrame : null;
    }

    private GlobalPos where() {
        return GlobalPos.of(level.dimension(), getBlockPos());
    }

    /** What it holds the most of: the charge and reserve while it's waiting to open, the reserve while it's open. */
    private long capacity() {
        if (open) return RESERVE;
        return frame != null && hasCard() ? CHARGE + RESERVE : 0;
    }

    // --- Work

    public static void serverTick(Level level, BlockPos pos, BlockState state, FoldGateBlockEntity gate) {
        if (level instanceof ServerLevel server) gate.tick(server);
    }

    private void tick(ServerLevel level) {
        if (!checked || level.getGameTime() % 20 == 0) {
            rate = received / 20;
            received = 0;
            if (FoldGateFrame.loaded(level, getBlockPos())) {
                frame = FoldGateFrame.find(level, getBlockPos());
                checked = true;
                List<FoldGateFrame.Problem> found = frame == null ? FoldGateFrame.closest(level, getBlockPos()) : List.of();
                problems = found.size();
                firstProblem = found.isEmpty() ? null : found.getFirst();
                if (open && frame == null) {
                    collapse(level, Reason.FRAME);
                    return;
                }
            }
            if (open) warn(level);
        }
        if (open && (!hasCard() || cardLeadsOut() != leadsOut)) {
            collapse(level, Reason.CARD);
            return;
        }
        if (open) {
            if (stored < UPKEEP) {
                collapse(level, Reason.POWER);
                return;
            }
            stored -= UPKEEP;
            setChanged();
        } else if (checked && frame != null && hasCard() && stored >= CHARGE + RESERVE) {
            open(level, frame);
        }
    }

    private void open(ServerLevel level, FoldGateFrame frame) {
        stored -= CHARGE;
        open = true;
        leadsOut = cardLeadsOut();
        openFrame = frame;
        setChanged();
        level.setBlock(getBlockPos(), getBlockState().setValue(FoldGateBlock.OPEN, true), Block.UPDATE_ALL);
        BlockState field = ModBlocks.FOLD_PORTAL.get().defaultBlockState().setValue(WaygatePortalBlock.AXIS, frame.axis());
        for (BlockPos pos : frame.opening()) level.setBlock(pos, field, Block.UPDATE_ALL);
        TICKETS.forceChunk(level, getBlockPos(), getBlockPos().getX() >> 4, getBlockPos().getZ() >> 4, true, false);
        Vec3 middle = middle(frame);
        level.playSound(null, middle.x, middle.y, middle.z, SoundEvents.END_PORTAL_SPAWN, SoundSource.BLOCKS, 1.0F, 0.8F);
        level.playSound(null, middle.x, middle.y, middle.z, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.5F, 0.6F);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, middle.x, middle.y, middle.z, 120, 0.8, 1.2, 0.8, 0.3);
        // Once Entropy has fallen and Ada is out, the surge pulls Entropy back together for a rematch: only if it leads there.
        boolean reformed = !leadsOut && Fold.gateOpened(level.getServer());
        if (reformed) level.playSound(null, middle.x, middle.y, middle.z, SoundEvents.WARDEN_EMERGE, SoundSource.HOSTILE, 1.5F, 0.5F);
        tellNear(level, getBlockPos(), Component.translatable(leadsOut ? "message.eternalblade.gate.opened_out"
                : reformed ? "message.eternalblade.gate.entropy_reforms" : "message.eternalblade.gate.opened"));
    }

    /**
     * Closes the Gate: the charge is gone, the field goes, and the Fold throws out everyone who came through. With
     * {@code removing}, the controller is being broken: its own block is left alone, and the rest waits for the break
     * to finish.
     */
    private void collapse(ServerLevel level, Reason reason, boolean removing) {
        if (!open) return;
        open = false;
        stored = 0;
        setChanged();
        FoldGateFrame frame = openFrame;
        openFrame = null;
        BlockPos pos = getBlockPos();
        boolean out = leadsOut;
        if (removing) {
            level.getServer().schedule(new TickTask(level.getServer().getTickCount(), () -> aftermath(level, pos, frame, reason, out)));
        } else {
            level.setBlock(pos, getBlockState().setValue(FoldGateBlock.OPEN, false), Block.UPDATE_ALL);
            aftermath(level, pos, frame, reason, out);
        }
    }

    private void collapse(ServerLevel level, Reason reason) {
        collapse(level, reason, false);
    }

    /** What a Gate's closing leaves to do: its field goes, its chunk is let go, and the Fold throws out its players. */
    private static void aftermath(ServerLevel level, BlockPos pos, @Nullable FoldGateFrame frame, Reason reason,
                                  boolean leadsOut) {
        if (frame != null) {
            for (BlockPos at : frame.opening()) {
                if (level.getBlockState(at).is(ModBlocks.FOLD_PORTAL.get())) level.setBlock(at, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            }
            Vec3 middle = middle(frame);
            level.playSound(null, middle.x, middle.y, middle.z, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 1.5F, 0.5F);
            level.playSound(null, middle.x, middle.y, middle.z, SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), SoundSource.BLOCKS, 1.5F, 0.6F);
            level.sendParticles(ParticleTypes.SMOKE, middle.x, middle.y, middle.z, 60, 0.8, 1.2, 0.8, 0.05);
        }
        TICKETS.forceChunk(level, pos, pos.getX() >> 4, pos.getZ() >> 4, false, false);
        tellNear(level, pos, reason.message());
        Fold.gateClosed(level.getServer(), GlobalPos.of(level.dimension(), pos), reason, leadsOut);
    }

    /** While the reserve is running down, how long it has, to the players it let in and anyone near it. */
    private void warn(ServerLevel level) {
        long deficit = UPKEEP - rate;
        if (deficit <= 0 || stored >= RESERVE) return;
        long ticks = stored / deficit;
        if (ticks > WARN_BELOW) return;
        Component warning = Component.translatable("message.eternalblade.gate.failing", Math.max(1, ticks / 20)).withStyle(ChatFormatting.RED);
        tellNear(level, getBlockPos(), warning);
        for (ServerPlayer player : Fold.travelers(level.getServer(), where())) player.sendOverlayMessage(warning);
    }

    private static void tellNear(ServerLevel level, BlockPos pos, Component message) {
        for (ServerPlayer player : level.players()) {
            if (player.blockPosition().closerThan(pos, 24)) player.sendOverlayMessage(message);
        }
    }

    private static Vec3 middle(FoldGateFrame frame) {
        return Vec3.atCenterOf(frame.at(FoldGateFrame.CONTROLLER_DX, FoldGateFrame.HEIGHT / 2));
    }

    /** For testing: fills it, the charge and the reserve if it's closed, the reserve if it's open. */
    public void fill() {
        stored = open ? RESERVE : CHARGE + RESERVE;
        setChanged();
    }

    // --- The card

    /** Puts a set of coordinates in its slot, if it's empty: a player used the card on the controller. */
    public boolean insertCard(ItemStack stack) {
        if (hasCard() || !isCard(ItemResource.of(stack))) return false;
        cardSlot.set(0, ItemResource.of(stack), 1);
        return true;
    }

    /** The controller is being broken: the card drops, and an open Gate collapses. */
    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (!(level instanceof ServerLevel server)) return;
        ItemStack card = cardSlot.getResource(0).toStack(cardSlot.getAmountAsInt(0));
        if (!card.isEmpty()) Containers.dropItemStack(server, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, card);
        cardSlot.set(0, ItemResource.EMPTY, 0);
        collapse(server, Reason.BROKEN, true);
    }

    // --- What it tells a player who uses it

    public Component status(ServerLevel level) {
        if (FoldGateFrame.loaded(level, getBlockPos())) frame = FoldGateFrame.find(level, getBlockPos());
        Component in = Component.literal(Power.format(rate)).withStyle(ChatFormatting.AQUA);
        if (open) {
            return Component.translatable("message.eternalblade.gate.status.open", Component.literal(Power.format(UPKEEP)),
                    in, Component.literal(Power.format(stored)).withStyle(ChatFormatting.AQUA), Component.literal(Power.format(RESERVE)));
        }
        if (frame == null) {
            List<FoldGateFrame.Problem> problems = FoldGateFrame.closest(level, getBlockPos());
            if (problems.isEmpty()) return Component.translatable("message.eternalblade.gate.status.no_frame.unknown");
            FoldGateFrame.Problem first = problems.getFirst();
            BlockPos at = first.pos();
            return Component.translatable("message.eternalblade.gate.status.no_frame", problems.size(),
                    Component.translatable("message.eternalblade.gate.part." + (first.opening() ? "opening" : "frame")),
                    at.getX(), at.getY(), at.getZ());
        }
        if (!hasCard()) return Component.translatable("message.eternalblade.gate.status.no_card");
        long need = CHARGE + RESERVE;
        Component charge = Component.translatable("message.eternalblade.gate.status.charging",
                Component.literal(Power.format(stored)).withStyle(ChatFormatting.AQUA), Component.literal(Power.format(need)), in);
        if (rate <= 0) return charge;
        return charge.copy().append(" ").append(Component.translatable("message.eternalblade.gate.status.time", Power.time((need - stored) / rate)));
    }

    // --- What the screen shows

    public static final int DATA_COUNT = 17;
    public static final int FLAG_OPEN = 1, FLAG_FRAME = 2, FLAG_CARD = 4, FLAG_OPENING = 8;

    /**
     * For the screen, in 16 bits a value: the FE held (0-3) and coming in a tick (4-7), the flags (8), how many places
     * of the frame are wrong (9), and the first one's x, y and z (10-15, two halves each).
     */
    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            if (index < 8) {
                long value = index < 4 ? stored : rate;
                return (int) ((value >>> (16 * (index % 4))) & 0xFFFF);
            }
            if (index == 8) {
                return (open ? FLAG_OPEN : 0) | (frame != null ? FLAG_FRAME : 0) | (hasCard() ? FLAG_CARD : 0)
                        | (firstProblem != null && firstProblem.opening() ? FLAG_OPENING : 0);
            }
            if (index == 9) return problems;
            if (index < 16) {
                BlockPos at = firstProblem == null ? BlockPos.ZERO : firstProblem.pos();
                int i = (index - 10) / 2;
                int value = i == 0 ? at.getX() : i == 1 ? at.getY() : at.getZ();
                return (index - 10) % 2 == 0 ? value & 0xFFFF : (value >>> 16) & 0xFFFF;
            }
            return 0;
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

    // --- Power

    /** The Gate's power: it takes FE only up to what it holds the most of now, in a 64-bit count. Nothing can be taken back out. */
    private final class Energy extends SnapshotJournal<Long> implements EnergyHandler {
        @Override
        public long getAmountAsLong() {
            return stored;
        }

        @Override
        public long getCapacityAsLong() {
            return Math.max(stored, capacity());
        }

        @Override
        public int insert(int amount, TransactionContext transaction) {
            TransferPreconditions.checkNonNegative(amount);
            int accepted = (int) Math.min(amount, Math.max(0, capacity() - stored));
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

    // --- Saving

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        cardSlot.serialize(output);
        output.putLong("stored", stored);
        output.putBoolean("open", open);
        output.putBoolean("leads_out", leadsOut);
        if (openFrame != null) {
            output.store("frame_origin", BlockPos.CODEC, openFrame.origin());
            output.store("frame_right", Direction.CODEC, openFrame.right());
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        cardSlot.deserialize(input);
        // A controller saved before the slot was an inventory kept its card as "card".
        input.read("card", ItemStack.CODEC).filter(card -> !card.isEmpty() && !hasCard())
                .ifPresent(card -> cardSlot.set(0, ItemResource.of(card), 1));
        stored = Math.max(0, input.getLongOr("stored", 0));
        open = input.getBooleanOr("open", false);
        leadsOut = input.getBooleanOr("leads_out", false);
        BlockPos origin = input.read("frame_origin", BlockPos.CODEC).orElse(null);
        Direction right = input.read("frame_right", Direction.CODEC).orElse(null);
        openFrame = origin != null && right != null ? new FoldGateFrame(origin, right) : null;
    }
}
