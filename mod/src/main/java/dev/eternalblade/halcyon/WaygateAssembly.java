package dev.eternalblade.halcyon;

import com.mojang.math.Transformation;
import dev.eternalblade.EternalBlade;
import dev.eternalblade.mixin.display.BlockDisplayInvoker;
import dev.eternalblade.mixin.display.DisplayInvoker;
import dev.eternalblade.registry.ModBlocks;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * A Waygate's ring pulling itself back together once a core sits on its socket. First its fallen pieces shake and
 * rattle where they lie (and pieces long lost rise out of the platform), then one by one, lowest place first, they
 * lift, tumble through the air and settle into the ring with a chime. Takes about six seconds.
 *
 * <p>The moving pieces are block displays, which are never saved: if the game stops partway the ring is finished at
 * once, and if its land is unloaded partway the core starts again when it's back (see
 * {@link dev.eternalblade.block.entity.WaygateCoreBlockEntity}).
 */
public final class WaygateAssembly {
    /** Marks the moving pieces, so none is ever loaded back from disk. */
    private static final String TAG = "eternalblade_waygate_piece";
    /** How long the pieces shake before the first lifts, how far apart they lift, and how long each takes to fly. */
    private static final int SHAKE = 40, STAGGER = 5, FLIGHT = 28;
    private static final List<WaygateAssembly> ACTIVE = new ArrayList<>();
    private static final Vector3f HALF = new Vector3f(0.5f);

    private final ServerLevel level;
    private final WaygateRing ring;
    private final RandomSource random;
    private final List<Piece> pieces = new ArrayList<>();
    private int age;

    /** A piece on its way: where its display stands (the corner of the block it lay in), where it goes, and how. */
    private static final class Piece {
        final Display.BlockDisplay display;
        final BlockPos from;
        final BlockPos to;
        /** Lost pieces start sunk in the platform. */
        final float sunk;
        final int launch;
        final Vector3f spinAxis;
        final float spin;
        boolean landed;

        Piece(Display.BlockDisplay display, BlockPos from, BlockPos to, float sunk, int launch, RandomSource random) {
            this.display = display;
            this.from = from;
            this.to = to;
            this.sunk = sunk;
            this.launch = launch;
            this.spinAxis = new Vector3f(random.nextFloat() - 0.5f, random.nextFloat() - 0.5f, random.nextFloat() - 0.5f).normalize();
            this.spin = Mth.PI * (1.0f + random.nextFloat());
        }
    }

    private WaygateAssembly(ServerLevel level, WaygateRing ring) {
        this.level = level;
        this.ring = ring;
        this.random = level.getRandom();
    }

    public static void register(IEventBus bus) {
        bus.addListener(WaygateAssembly::onLevelTick);
        bus.addListener(WaygateAssembly::onServerStopping);
        bus.addListener(WaygateAssembly::onEntityJoin);
    }

    /** Whether this ring is putting itself together now. */
    public static boolean busy(ServerLevel level, WaygateRing ring) {
        for (WaygateAssembly assembly : ACTIVE) {
            if (assembly.level == level && assembly.ring.origin().equals(ring.origin())) return true;
        }
        return false;
    }

    /** Starts putting the ring back together, unless it's whole or already at it. */
    public static void start(ServerLevel level, WaygateRing ring) {
        if (busy(level, ring) || WaygateCollapse.busy(level, ring)) return;
        List<BlockPos> gaps = ring.gaps();
        if (gaps.isEmpty()) {
            ring.repair();
            return;
        }
        WaygateAssembly assembly = new WaygateAssembly(level, ring);
        RandomSource random = assembly.random;
        List<BlockPos> fallen = new ArrayList<>(ring.fallen());
        // Lowest places first, so the ring climbs back up both sides and closes at the top.
        gaps.sort(Comparator.comparingInt(BlockPos::getY));
        for (int i = 0; i < gaps.size(); i++) {
            BlockPos from;
            float sunk;
            if (!fallen.isEmpty()) {
                from = fallen.remove(random.nextInt(fallen.size()));
                level.setBlock(from, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                sunk = 0.0f;
            } else {
                // Somewhere no other piece is rising from.
                from = ring.rubbleSpot(random);
                for (int tries = 0; tries < 8 && assembly.startsAt(from); tries++) from = ring.rubbleSpot(random);
                sunk = 0.9f;
            }
            Display.BlockDisplay display = display(level, from, TAG);
            Piece piece = new Piece(display, from, gaps.get(i), sunk, SHAKE + i * STAGGER, random);
            assembly.place(piece, assembly.center(piece, sunk), new Quaternionf(), false);
            level.addFreshEntity(display);
            assembly.pieces.add(piece);
        }
        // Pieces with nowhere to go (there shouldn't be any) crumble away.
        for (BlockPos extra : fallen) level.destroyBlock(extra, false);
        Vec3 core = Vec3.atCenterOf(ring.center());
        level.playSound(null, core.x, core.y, core.z, SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.BLOCKS, 2.0f, 0.5f);
        level.playSound(null, core.x, core.y, core.z, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 2.0f, 0.5f);
        ACTIVE.add(assembly);
    }

    /** Stops a ring putting itself together, if it is: pieces not yet in place drop back where they lay. */
    static void stop(ServerLevel level, WaygateRing ring) {
        for (Iterator<WaygateAssembly> it = ACTIVE.iterator(); it.hasNext(); ) {
            WaygateAssembly assembly = it.next();
            if (assembly.level != level || !assembly.ring.origin().equals(ring.origin())) continue;
            for (Piece piece : assembly.pieces) {
                if (piece.landed) continue;
                piece.display.discard();
                if (piece.sunk == 0.0f && level.getBlockState(piece.from).isAir()) {
                    level.setBlock(piece.from, ModBlocks.WAYGATE_FRAME.get().defaultBlockState(), Block.UPDATE_ALL);
                }
            }
            it.remove();
        }
    }

    // --- Running

    private static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || ACTIVE.isEmpty()) return;
        for (Iterator<WaygateAssembly> it = ACTIVE.iterator(); it.hasNext(); ) {
            WaygateAssembly assembly = it.next();
            if (assembly.level == level && assembly.tick()) it.remove();
        }
    }

    /** One tick; true once it's done (or given up because its land was unloaded). */
    private boolean tick() {
        age++;
        boolean waiting = false;
        for (Piece piece : pieces) {
            if (piece.landed) continue;
            if (piece.display.isRemoved()) {
                // Its land was unloaded under it: stop, and let the core start again when it's back.
                for (Piece other : pieces) other.display.discard();
                return true;
            }
            waiting = true;
            if (age < piece.launch) shake(piece);
            else fly(piece);
        }
        if (age < SHAKE && age % 3 == 0) rattle();
        if (waiting) return false;
        finish();
        return true;
    }

    /** A piece rattling where it lies, and a lost one working its way up out of the platform. */
    private void shake(Piece piece) {
        if ((age + piece.launch) % 2 != 0) return;
        float rise = piece.sunk * (1.0f - Math.min(1.0f, age / (float) SHAKE));
        float jolt = age < SHAKE ? 0.07f : 0.04f;
        Vector3f center = center(piece, rise).add((random.nextFloat() - 0.5f) * 2 * jolt, (random.nextFloat() - 0.5f) * jolt,
                (random.nextFloat() - 0.5f) * 2 * jolt);
        Quaternionf tilt = new Quaternionf().rotateXYZ((random.nextFloat() - 0.5f) * 0.25f, (random.nextFloat() - 0.5f) * 0.25f,
                (random.nextFloat() - 0.5f) * 0.25f);
        place(piece, center, tilt, true);
        if (random.nextInt(4) == 0) {
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ModBlocks.WAYGATE_FRAME.get().defaultBlockState()),
                    piece.from.getX() + 0.5, piece.from.getY() + 0.1, piece.from.getZ() + 0.5, 3, 0.3, 0.05, 0.3, 0.0);
        }
    }

    /** Rumbling: the pieces knocking against the platform, and dust shaken off the standing ring. */
    private void rattle() {
        Piece piece = pieces.get(random.nextInt(pieces.size()));
        SoundEvent knock = switch (random.nextInt(3)) {
            case 0 -> SoundEvents.DEEPSLATE_BRICKS_HIT;
            case 1 -> SoundEvents.POLISHED_DEEPSLATE_HIT;
            default -> SoundEvents.BASALT_HIT;
        };
        level.playSound(null, piece.from, knock, SoundSource.BLOCKS, 1.0f, 0.5f + random.nextFloat() * 0.4f);
        BlockPos middle = ring.center();
        level.sendParticles(new BlockParticleOption(ParticleTypes.FALLING_DUST, ModBlocks.WAYGATE_FRAME.get().defaultBlockState()),
                middle.getX() + 0.5, middle.getY() + 3.5, middle.getZ() + 0.5, 4, 3.0, 0.5, 0.3, 0.0);
    }

    /** A piece in the air: up in an arc from where it lay to its place, tumbling and then righting itself as it comes in. */
    private void fly(Piece piece) {
        int flown = age - piece.launch;
        if (flown == 0) {
            level.playSound(null, piece.from, SoundEvents.ENDER_EYE_LAUNCH, SoundSource.BLOCKS, 1.0f, 0.6f + random.nextFloat() * 0.3f);
            level.playSound(null, piece.from, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 0.8f, 1.2f + random.nextFloat() * 0.4f);
        }
        if (flown >= FLIGHT) {
            land(piece);
            return;
        }
        if (flown % 2 != 0) return;
        float t = (flown + 2) / (float) FLIGHT;
        float u = t * t * (3 - 2 * t);
        Vector3f start = center(piece, 0.0f), end = new Vector3f(piece.to.getX() + 0.5f, piece.to.getY() + 0.5f, piece.to.getZ() + 0.5f);
        Vector3f peak = new Vector3f(start).add(end).mul(0.5f).add(0, 2.5f + start.distance(end) * 0.15f, 0);
        Vector3f at = new Vector3f(start).mul((1 - u) * (1 - u)).add(new Vector3f(peak).mul(2 * u * (1 - u))).add(new Vector3f(end).mul(u * u));
        float settle = 1 - (1 - t) * (1 - t);
        place(piece, at, new Quaternionf().rotateAxis(piece.spin * (1 - settle), piece.spinAxis), true);
        if (flown % 4 == 0) level.sendParticles(ParticleTypes.REVERSE_PORTAL, at.x, at.y, at.z, 2, 0.15, 0.15, 0.15, 0.0);
    }

    private void land(Piece piece) {
        piece.landed = true;
        piece.display.discard();
        level.setBlock(piece.to, ModBlocks.WAYGATE_FRAME.get().defaultBlockState(), Block.UPDATE_ALL);
        level.playSound(null, piece.to, SoundEvents.AMETHYST_BLOCK_PLACE, SoundSource.BLOCKS, 1.2f, 0.8f + random.nextFloat() * 0.3f);
        level.playSound(null, piece.to, SoundEvents.DEEPSLATE_BRICKS_PLACE, SoundSource.BLOCKS, 1.0f, 0.7f);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, piece.to.getX() + 0.5, piece.to.getY() + 0.5, piece.to.getZ() + 0.5, 12, 0.35, 0.35, 0.35, 0.02);
    }

    /** The ring whole again: whatever's left is set right at once, and it rings like a struck bell. */
    private void finish() {
        for (Piece piece : pieces) {
            if (!piece.landed) {
                piece.display.discard();
                level.setBlock(piece.to, ModBlocks.WAYGATE_FRAME.get().defaultBlockState(), Block.UPDATE_ALL);
            }
        }
        ring.repair();
        Vec3 middle = Vec3.atCenterOf(ring.center());
        level.playSound(null, middle.x, middle.y, middle.z, SoundEvents.RESPAWN_ANCHOR_SET_SPAWN, SoundSource.BLOCKS, 2.0f, 0.9f);
        level.playSound(null, middle.x, middle.y, middle.z, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 2.0f, 0.6f);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, middle.x, middle.y, middle.z, 80, 2.5, 2.5, 0.4, 0.05);
        EternalBlade.LOGGER.info("The Waygate at {} has pulled itself back together", ring.origin().toShortString());
    }

    // --- The pieces

    private boolean startsAt(BlockPos pos) {
        for (Piece piece : pieces) {
            if (piece.from.equals(pos)) return true;
        }
        return false;
    }

    /** Where a piece's middle is when it lies at rest (sunk by so much). */
    private Vector3f center(Piece piece, float sunk) {
        return new Vector3f(piece.from.getX() + 0.5f, piece.from.getY() + 0.5f - sunk, piece.from.getZ() + 0.5f);
    }

    private void place(Piece piece, Vector3f middle, Quaternionf rotation, boolean glide) {
        place(piece.display, piece.from, middle, rotation, glide);
    }

    /** A display of a piece of the ring, standing at corner and marked with tag; it still has to be placed and added. */
    static Display.BlockDisplay display(ServerLevel level, BlockPos corner, String tag) {
        Display.BlockDisplay display = new Display.BlockDisplay(EntityType.BLOCK_DISPLAY, level);
        display.setPos(corner.getX(), corner.getY(), corner.getZ());
        ((BlockDisplayInvoker) display).eternalblade$setBlockState(ModBlocks.WAYGATE_FRAME.get().defaultBlockState());
        ((DisplayInvoker) display).eternalblade$setTransformationInterpolationDuration(2);
        display.addTag(tag);
        return display;
    }

    /** Draws a display standing at corner with its middle at a point in the world, turned by rotation round its middle. */
    static void place(Display.BlockDisplay drawn, BlockPos corner, Vector3f middle, Quaternionf rotation, boolean glide) {
        // The display draws its block from its own corner, turned and then moved: so move it by where the middle should
        // be, less where the turn puts the middle.
        Vector3f translation = new Vector3f(middle).sub(corner.getX(), corner.getY(), corner.getZ())
                .sub(rotation.transform(new Vector3f(HALF)));
        DisplayInvoker display = (DisplayInvoker) drawn;
        display.eternalblade$setTransformation(new Transformation(translation, rotation, null, null));
        if (glide) display.eternalblade$setTransformationInterpolationDelay(0);
    }

    // --- Never left behind

    private static void onServerStopping(ServerStoppingEvent event) {
        for (WaygateAssembly assembly : ACTIVE) assembly.finish();
        ACTIVE.clear();
    }

    private static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.loadedFromDisk() && event.getEntity().entityTags().contains(TAG)) event.setCanceled(true);
    }
}
