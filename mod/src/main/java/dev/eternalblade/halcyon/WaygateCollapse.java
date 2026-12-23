package dev.eternalblade.halcyon;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.registry.ModBlocks;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

/**
 * The Waygate at home falling back into the ruin it was found as, once its core is taken off its socket (John's ask): the
 * ring shudders, then its pieces come loose one after another and tumble down. About half of them come to rest on the
 * platform and the others shatter, as the ruin has them. Set the core back and the ring pulls itself together again
 * ({@link WaygateAssembly}), so taking it off costs nothing but the core's charge.
 *
 * <p>The falling pieces are block displays, which are never saved: if the game stops partway they're set down at once, and
 * if their land is unloaded partway they're gone, and rise out of the platform with the other lost pieces next time.
 */
public final class WaygateCollapse {
    /** Marks the falling pieces, so none is ever loaded back from disk. */
    private static final String TAG = "eternalblade_waygate_rubble";
    /** How much of the ring above the platform's edge comes down: what the ruin is missing, on average. */
    private static final float SHARE = 0.4f;
    /** How long the ring shudders before the first piece goes, and the longest wait between one piece and the next. */
    private static final int SHUDDER = 16, STAGGER = 6;
    /** How much faster a piece falls each tick. */
    private static final float GRAVITY = 0.05f;
    private static final List<WaygateCollapse> ACTIVE = new ArrayList<>();

    private final ServerLevel level;
    private final WaygateRing ring;
    private final RandomSource random;
    private final List<Piece> pieces = new ArrayList<>();
    private int age;

    /** A piece of the ring: where it stood, where it comes down, whether it stays there, and how it falls. */
    private static final class Piece {
        final BlockPos from;
        final BlockPos to;
        final boolean stays;
        final int launch;
        final int fall;
        final Vector3f spinAxis;
        Display.@Nullable BlockDisplay display;
        boolean done;

        Piece(BlockPos from, BlockPos to, boolean stays, int launch, RandomSource random) {
            this.from = from;
            this.to = to;
            this.stays = stays;
            this.launch = launch;
            this.fall = Math.max(6, Mth.ceil(Math.sqrt(2.0f * (from.getY() - to.getY()) / GRAVITY)));
            Vector3f axis = new Vector3f(random.nextFloat() - 0.5f, random.nextFloat() - 0.5f, random.nextFloat() - 0.5f);
            this.spinAxis = axis.lengthSquared() < 1.0e-4f ? new Vector3f(1, 0, 0) : axis.normalize();
        }
    }

    private WaygateCollapse(ServerLevel level, WaygateRing ring) {
        this.level = level;
        this.ring = ring;
        this.random = level.getRandom();
    }

    public static void register(IEventBus bus) {
        bus.addListener(WaygateCollapse::onLevelTick);
        bus.addListener(WaygateCollapse::onServerStopping);
        bus.addListener(WaygateCollapse::onEntityJoin);
    }

    /** Whether this ring is coming down now. */
    public static boolean busy(ServerLevel level, WaygateRing ring) {
        for (WaygateCollapse collapse : ACTIVE) {
            if (collapse.level == level && collapse.ring.origin().equals(ring.origin())) return true;
        }
        return false;
    }

    /** Brings the ring down. If it was still putting itself together, it lets go of the pieces in the air first. */
    public static void start(ServerLevel level, WaygateRing ring) {
        if (busy(level, ring)) return;
        WaygateAssembly.stop(level, ring);
        List<BlockPos> loose = ring.loose();
        int missing = ring.gaps().size();
        int falling = Math.min(loose.size(), Math.round((loose.size() + missing) * SHARE) - missing);
        if (falling <= 0) return;
        WaygateCollapse collapse = new WaygateCollapse(level, ring);
        RandomSource random = collapse.random;
        Util.shuffle(loose, random);
        int launch = SHUDDER;
        for (int i = 0; i < falling; i++) {
            BlockPos from = loose.get(i);
            collapse.pieces.add(new Piece(from, collapse.restingPlace(from), random.nextBoolean(), launch, random));
            launch += 1 + random.nextInt(STAGGER);
        }
        Vec3 middle = Vec3.atCenterOf(ring.center());
        level.playSound(null, middle.x, middle.y, middle.z, SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), SoundSource.BLOCKS, 2.0f, 0.5f);
        level.playSound(null, middle.x, middle.y, middle.z, SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.BLOCKS, 2.0f, 0.5f);
        ACTIVE.add(collapse);
    }

    /** A clear spot on the platform no other piece is falling to, the nearest of a few. */
    private BlockPos restingPlace(BlockPos from) {
        BlockPos best = null;
        for (int tries = 0; tries < 8; tries++) {
            BlockPos spot = ring.rubbleSpot(random);
            boolean taken = false;
            for (Piece piece : pieces) taken |= piece.to.equals(spot);
            if (!taken && (best == null || across(from, spot) < across(from, best))) best = spot;
        }
        return best == null ? ring.rubbleSpot(random) : best;
    }

    private static int across(BlockPos a, BlockPos b) {
        int dx = a.getX() - b.getX(), dz = a.getZ() - b.getZ();
        return dx * dx + dz * dz;
    }

    // --- Running

    private static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || ACTIVE.isEmpty()) return;
        for (Iterator<WaygateCollapse> it = ACTIVE.iterator(); it.hasNext(); ) {
            WaygateCollapse collapse = it.next();
            if (collapse.level == level && collapse.tick()) it.remove();
        }
    }

    /** One tick; true once every piece is down (or its land was unloaded). */
    private boolean tick() {
        age++;
        boolean falling = false;
        for (Piece piece : pieces) {
            if (piece.done) continue;
            if (piece.display != null && piece.display.isRemoved()) {
                for (Piece other : pieces) if (other.display != null) other.display.discard();
                return true;
            }
            falling = true;
            if (age < piece.launch) shudder(piece);
            else if (piece.display == null) letGo(piece);
            else fall(piece);
        }
        if (!falling) EternalBlade.LOGGER.info("The Waygate at {} has fallen apart", ring.origin().toShortString());
        return !falling;
    }

    /** Dust and a crack from a piece about to go. */
    private void shudder(Piece piece) {
        int left = piece.launch - age;
        if (left > SHUDDER || left % 4 != 0) return;
        level.sendParticles(new BlockParticleOption(ParticleTypes.FALLING_DUST, frame()), piece.from.getX() + 0.5, piece.from.getY() - 0.05,
                piece.from.getZ() + 0.5, 3, 0.3, 0.0, 0.3, 0.0);
        if (left == 4) level.playSound(null, piece.from, SoundEvents.DEEPSLATE_BRICKS_HIT, SoundSource.BLOCKS, 1.0f, 0.5f + random.nextFloat() * 0.3f);
    }

    /** The piece comes out of the ring: its block goes, and a display takes its place. */
    private void letGo(Piece piece) {
        if (!level.getBlockState(piece.from).is(ModBlocks.WAYGATE_FRAME.get())) {
            piece.done = true;
            return;
        }
        level.setBlock(piece.from, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        piece.display = WaygateAssembly.display(level, piece.from, TAG);
        WaygateAssembly.place(piece.display, piece.from, middle(piece.from), new Quaternionf(), false);
        level.addFreshEntity(piece.display);
        level.playSound(null, piece.from, SoundEvents.DEEPSLATE_BRICKS_BREAK, SoundSource.BLOCKS, 1.2f, 0.5f + random.nextFloat() * 0.3f);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, frame()), piece.from.getX() + 0.5, piece.from.getY() + 0.5,
                piece.from.getZ() + 0.5, 10, 0.3, 0.3, 0.3, 0.02);
    }

    /** Down, faster and faster, tumbling once over on the way so it lands square. */
    private void fall(Piece piece) {
        int fallen = age - piece.launch;
        if (fallen >= piece.fall) {
            land(piece);
            return;
        }
        if (fallen % 2 != 0) return;
        float t = Math.min(1.0f, (fallen + 2) / (float) piece.fall);
        Vector3f start = middle(piece.from), end = middle(piece.to);
        Vector3f at = new Vector3f(Mth.lerp(t, start.x, end.x), Mth.lerp(t * t, start.y, end.y), Mth.lerp(t, start.z, end.z));
        WaygateAssembly.place(piece.display, piece.from, at, new Quaternionf().rotateAxis(Mth.TWO_PI * t, piece.spinAxis), true);
    }

    private void land(Piece piece) {
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, frame()), piece.to.getX() + 0.5, piece.to.getY() + 0.3,
                piece.to.getZ() + 0.5, 24, 0.4, 0.2, 0.4, 0.05);
        level.playSound(null, piece.to, SoundEvents.DEEPSLATE_BRICKS_BREAK, SoundSource.BLOCKS, 1.4f, 0.6f + random.nextFloat() * 0.2f);
        level.playSound(null, piece.to, SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.BLOCKS, 0.8f, 0.6f + random.nextFloat() * 0.3f);
        settle(piece);
    }

    /** Leaves the piece lying where it came down, if it's one that stays and nothing and nobody is there. */
    private void settle(Piece piece) {
        piece.done = true;
        if (piece.display != null) piece.display.discard();
        if (piece.stays && level.getBlockState(piece.to).isAir() && level.getEntitiesOfClass(LivingEntity.class, new AABB(piece.to)).isEmpty()) {
            level.setBlock(piece.to, frame(), Block.UPDATE_ALL);
        }
    }

    private static BlockState frame() {
        return ModBlocks.WAYGATE_FRAME.get().defaultBlockState();
    }

    private static Vector3f middle(BlockPos pos) {
        return new Vector3f(pos.getX() + 0.5f, pos.getY() + 0.5f, pos.getZ() + 0.5f);
    }

    // --- Never left behind

    private static void onServerStopping(ServerStoppingEvent event) {
        for (WaygateCollapse collapse : ACTIVE) {
            for (Piece piece : collapse.pieces) {
                if (piece.done) continue;
                if (piece.display == null && collapse.level.getBlockState(piece.from).is(ModBlocks.WAYGATE_FRAME.get())) {
                    collapse.level.setBlock(piece.from, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                }
                collapse.settle(piece);
            }
        }
        ACTIVE.clear();
    }

    private static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.loadedFromDisk() && event.getEntity().entityTags().contains(TAG)) event.setCanceled(true);
    }
}
