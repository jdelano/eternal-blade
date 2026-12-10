package dev.eternalblade.halcyon;

import com.mojang.math.Transformation;
import dev.eternalblade.EternalBlade;
import dev.eternalblade.mixin.display.BlockDisplayInvoker;
import dev.eternalblade.mixin.display.DisplayInvoker;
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
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Brightness;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * The Maelstrom's heart torn out of its engine. With nothing left holding it up, the ring of hull that circled the heart
 * (see {@link MaelstromRing}) stops dead, shudders, and gives way a piece at a time, round from wherever it first broke:
 * each piece flung outward and on the way it was turning, tumbling down onto the crater. The plates hanging round the
 * hull go with it. Pieces burst where they hit; the biggest that come down on the crater's floor stay there among the
 * old wreckage. Lightning strikes the wreck as the heart comes out, and a few of the pieces as they land.
 *
 * <p>The falling pieces are block displays, drawn as the ring was (full bright, each as big as it was). They're never
 * saved: if the game stops or their land unloads partway, those still falling are simply gone.
 */
public final class MaelstromCollapse {
    /** Marks the falling pieces, so none is ever loaded back from disk. */
    private static final String TAG = "eternalblade_maelstrom_debris";
    /** How much faster a piece falls each tick, and how much of its speed the air leaves it each tick. */
    private static final float GRAVITY = 0.04f, DRAG = 0.98f;
    /** How long the ring hangs before the first piece goes, and how long it takes to give way all round. */
    private static final int HANG = 10, SPREAD = 36;
    /** The longest any piece falls; the hull blocks hanging round the hull are within REACH of its middle. */
    private static final int LIFETIME = 300, REACH = 12;
    /** Pieces at least this big that land on the crater's floor stay there. */
    private static final float STAYS = 0.8f;
    private static final List<MaelstromCollapse> ACTIVE = new ArrayList<>();

    private final ServerLevel level;
    /** The middle of the heart, which everything circled. */
    private final double cx, cy, cz;
    private final RandomSource random;
    private final List<Piece> pieces = new ArrayList<>();
    private int age;
    /** How many pieces have made a noise landing this tick, and how many lightning has struck. */
    private int noises, bolts;

    /** One falling piece: its display, where it is (its middle) and how fast it's going, and how it's turned and turning. */
    private static final class Piece {
        final Display.BlockDisplay display;
        final float size;
        final int delay;
        /** Where the display stands: the transformation draws the piece from there. */
        final double ox, oy, oz;
        double x, y, z;
        final Vector3f velocity;
        final Quaternionf rotation;
        final Quaternionf spin;
        boolean done;

        Piece(Display.BlockDisplay display, double x, double y, double z, float size, Quaternionf rotation, Vector3f velocity,
              int delay, RandomSource random) {
            this.display = display;
            this.ox = this.x = x;
            this.oy = this.y = y;
            this.oz = this.z = z;
            this.size = size;
            this.rotation = rotation;
            this.velocity = velocity;
            this.delay = delay;
            Vector3f axis = new Vector3f(random.nextFloat() - 0.5f, random.nextFloat() - 0.5f, random.nextFloat() - 0.5f);
            if (axis.lengthSquared() < 1.0e-4f) axis.set(1, 0, 0);
            this.spin = new Quaternionf().rotateAxis((0.08f + random.nextFloat() * 0.22f) / Math.max(size, 0.4f), axis.normalize());
        }
    }

    private MaelstromCollapse(ServerLevel level, BlockPos heart) {
        this.level = level;
        this.cx = heart.getX() + 0.5;
        this.cy = heart.getY() + 0.5;
        this.cz = heart.getZ() + 0.5;
        this.random = level.getRandom();
    }

    public static void register(IEventBus bus) {
        bus.addListener(MaelstromCollapse::onLevelTick);
        bus.addListener(MaelstromCollapse::onServerStopping);
        bus.addListener(MaelstromCollapse::onEntityJoin);
    }

    /** Brings down the ring round the heart that was at heart (it's gone already): the moment it's taken. */
    public static void start(ServerLevel level, BlockPos heart) {
        MaelstromCollapse collapse = new MaelstromCollapse(level, heart);
        collapse.breakRing(heart);
        ACTIVE.add(collapse);
    }

    private void breakRing(BlockPos heart) {
        float time = MaelstromRing.time(level.getGameTime(), 0.0f);
        double first = random.nextDouble() * Math.PI * 2;
        // The ring's pieces, just where the client was drawing them.
        for (int r = 0; r < MaelstromRing.RINGS.size(); r++) {
            MaelstromRing.Ring ring = MaelstromRing.RINGS.get(r);
            float way = Math.signum(ring.speed());
            for (int i = 0; i < ring.pieces(); i++) {
                if (MaelstromRing.broken(r, i)) continue;
                Vector3f offset = MaelstromRing.offset(r, i, time);
                Vector3f out = new Vector3f(offset.x, 0, offset.z).normalize();
                Vector3f velocity = new Vector3f(out).mul(0.12f + random.nextFloat() * 0.16f)
                        .add(out.z * way * (0.04f + random.nextFloat() * 0.06f), 0.02f + random.nextFloat() * 0.12f,
                                -out.x * way * (0.04f + random.nextFloat() * 0.06f));
                int delay = delay(offset, first) + r * 4;
                add(cx + offset.x, cy + offset.y, cz + offset.z, MaelstromRing.size(r, i), MaelstromRing.rotation(r, i, time), velocity, delay);
            }
        }
        // The plates hanging in the air round the hull.
        BlockState hull = ModBlocks.MAELSTROM_HULL.get().defaultBlockState();
        for (BlockPos at : BlockPos.betweenClosed(heart.offset(-REACH, -REACH, -REACH), heart.offset(REACH, REACH, REACH))) {
            BlockPos pos = at.immutable();
            int dx = pos.getX() - heart.getX(), dy = pos.getY() - heart.getY(), dz = pos.getZ() - heart.getZ();
            int far = Math.max(Math.abs(dx), Math.max(Math.abs(dy), Math.abs(dz)));
            if (far <= MaelstromBuilder.HALF || !level.getBlockState(pos).is(hull.getBlock())) continue;
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            Vector3f out = new Vector3f(dx, dy, dz).normalize();
            Vector3f velocity = out.mul(0.06f + random.nextFloat() * 0.08f).add(0, 0.04f + random.nextFloat() * 0.08f, 0);
            add(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 1.0f, new Quaternionf(), velocity,
                    delay(new Vector3f(dx, dy, dz), first) + 2);
        }

        level.playSound(null, cx, cy, cz, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 6.0f, 0.5f);
        level.playSound(null, cx, cy, cz, SoundEvents.RESPAWN_ANCHOR_DEPLETE, SoundSource.BLOCKS, 6.0f, 0.6f);
        level.playSound(null, cx, cy, cz, SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 4.0f, 0.5f);
        level.playSound(null, cx, cy, cz, SoundEvents.TRIDENT_THUNDER, SoundSource.WEATHER, 6.0f, 0.8f);
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, true, true, cx, cy, cz, 1, 0.0, 0.0, 0.0, 0.0);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, true, true, cx, cy, cz, 200, 3.0, 3.0, 3.0, 0.1);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, true, true, cx, cy, cz, 120, 4.0, 4.0, 4.0, 0.3);
        strike(cx, cy + MaelstromBuilder.HALF + 1, cz);
        for (int k = 0; k < 3 && !pieces.isEmpty(); k++) {
            Piece piece = pieces.get(random.nextInt(pieces.size()));
            strike(piece.x, piece.y, piece.z);
        }
        EternalBlade.LOGGER.info("The Maelstrom's heart was taken; its ring is coming down ({} pieces)", pieces.size());
    }

    /** How long a piece hangs: the ring gives way round from the angle first, both ways at once. */
    private int delay(Vector3f offset, double first) {
        double off = Math.abs(Mth.wrapDegrees(Math.toDegrees(Math.atan2(offset.z, offset.x) - first))) / 180.0;
        return HANG + (int) Math.round(off * SPREAD) + random.nextInt(4);
    }

    private void add(double x, double y, double z, float size, Quaternionf rotation, Vector3f velocity, int delay) {
        Display.BlockDisplay display = new Display.BlockDisplay(EntityType.BLOCK_DISPLAY, level);
        display.setPos(x, y, z);
        ((BlockDisplayInvoker) display).eternalblade$setBlockState(ModBlocks.MAELSTROM_HULL.get().defaultBlockState());
        DisplayInvoker invoker = (DisplayInvoker) display;
        invoker.eternalblade$setTransformationInterpolationDuration(2);
        invoker.eternalblade$setBrightnessOverride(Brightness.FULL_BRIGHT);
        // Seen from the crater's floor, a long way below where it started.
        invoker.eternalblade$setViewRange(4.0f);
        display.addTag(TAG);
        Piece piece = new Piece(display, x, y, z, size, rotation, velocity, delay, random);
        place(piece, piece.rotation, false);
        level.addFreshEntity(display);
        pieces.add(piece);
    }

    // --- Running

    private static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || ACTIVE.isEmpty()) return;
        for (Iterator<MaelstromCollapse> it = ACTIVE.iterator(); it.hasNext(); ) {
            MaelstromCollapse collapse = it.next();
            if (collapse.level == level && collapse.tick()) it.remove();
        }
    }

    /** One tick; true once every piece is down. */
    private boolean tick() {
        age++;
        noises = 0;
        boolean falling = false;
        for (Piece piece : pieces) {
            if (piece.done) continue;
            if (piece.display.isRemoved() || age > LIFETIME) {
                gone(piece);
                continue;
            }
            falling = true;
            if (age < piece.delay) shudder(piece);
            else fall(piece);
        }
        if (!falling) EternalBlade.LOGGER.info("The Maelstrom's ring is down");
        return !falling;
    }

    /** A piece hanging where the ring stopped, shaking, until it gives. */
    private void shudder(Piece piece) {
        if (age == piece.delay - 1) {
            if (random.nextInt(3) == 0) {
                level.playSound(null, piece.x, piece.y, piece.z, SoundEvents.NETHERITE_BLOCK_BREAK, SoundSource.BLOCKS, 3.0f,
                        0.5f + random.nextFloat() * 0.3f);
            }
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ModBlocks.MAELSTROM_HULL.get().defaultBlockState()), true, false,
                    piece.x, piece.y, piece.z, 4, 0.2, 0.2, 0.2, 0.0);
        }
        if (age % 2 != 0) return;
        if (random.nextInt(12) == 0) {
            level.playSound(null, piece.x, piece.y, piece.z, SoundEvents.NETHERITE_BLOCK_HIT, SoundSource.BLOCKS, 2.0f, 0.5f);
        }
        float jolt = 0.04f + 0.08f * age / Math.max(piece.delay, 1);
        Quaternionf wobble = new Quaternionf().rotateXYZ((random.nextFloat() - 0.5f) * jolt * 2, (random.nextFloat() - 0.5f) * jolt * 2,
                (random.nextFloat() - 0.5f) * jolt * 2).mul(piece.rotation);
        place(piece, wobble, true, (random.nextFloat() - 0.5f) * jolt, (random.nextFloat() - 0.5f) * jolt, (random.nextFloat() - 0.5f) * jolt);
    }

    /** A piece falling: it keeps going until something solid (or water) is in its way, looking in half-block steps. */
    private void fall(Piece piece) {
        Vector3f v = piece.velocity;
        v.y -= GRAVITY;
        v.mul(DRAG);
        int steps = Math.max(1, Mth.ceil(v.length() / 0.5f));
        for (int s = 1; s <= steps; s++) {
            double x = piece.x + v.x * s / steps, y = piece.y + v.y * s / steps, z = piece.z + v.z * s / steps;
            BlockPos pos = BlockPos.containing(x, y, z);
            if (y < level.getMinY() || !level.isLoaded(pos)) {
                gone(piece);
                return;
            }
            BlockState state = level.getBlockState(pos);
            boolean water = !level.getFluidState(pos).isEmpty();
            if (water || !state.getCollisionShape(level, pos).isEmpty()) {
                piece.x = x;
                piece.y = y;
                piece.z = z;
                land(piece, pos, state, water);
                return;
            }
        }
        piece.x += v.x;
        piece.y += v.y;
        piece.z += v.z;
        piece.spin.mul(piece.rotation, piece.rotation);
        if (age % 2 == 0) place(piece, piece.rotation, true);
    }

    /** A piece hitting the ground: it bursts, and if it's big and came down on the crater's floor, it stays. */
    private void land(Piece piece, BlockPos hit, BlockState ground, boolean water) {
        gone(piece);
        BlockState hull = ModBlocks.MAELSTROM_HULL.get().defaultBlockState();
        int count = 8 + (int) (piece.size * 16);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, hull), true, false, piece.x, piece.y, piece.z, count, 0.4, 0.3, 0.4, 0.0);
        if (water) {
            level.sendParticles(ParticleTypes.SPLASH, true, false, piece.x, piece.y + 0.5, piece.z, 30, 0.6, 0.2, 0.6, 0.2);
            if (noises++ < 4) level.playSound(null, piece.x, piece.y, piece.z, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 2.0f, 0.6f);
            return;
        }
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), true, false, piece.x, piece.y, piece.z, count, 0.5, 0.3, 0.5, 0.0);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, true, false, piece.x, piece.y + 0.5, piece.z, 3, 0.3, 0.2, 0.3, 0.02);
        if (noises++ < 4) {
            level.playSound(null, piece.x, piece.y, piece.z, SoundEvents.NETHERITE_BLOCK_BREAK, SoundSource.BLOCKS, 3.0f, 0.5f + random.nextFloat() * 0.3f);
            if (piece.size >= STAYS) level.playSound(null, piece.x, piece.y, piece.z, SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 1.5f, 0.8f);
        }
        if (bolts < 6 && random.nextInt(8) == 0) strike(piece.x, hit.getY() + 1.0, piece.z);
        BlockPos rest = hit.above();
        double dx = rest.getX() + 0.5 - cx, dz = rest.getZ() + 0.5 - cz;
        double distance = Math.sqrt(dx * dx + dz * dz);
        if (piece.size >= STAYS && distance >= 7 && distance <= MaelstromBuilder.CRATER + 3 && floor(ground) && level.getBlockState(rest).isAir()
                && level.getEntitiesOfClass(LivingEntity.class, new AABB(rest)).isEmpty()) {
            level.setBlock(rest, hull, Block.UPDATE_ALL);
        }
    }

    /** What the crater's floor is made of, scorched or not: nowhere else gets a plate dropped on it. */
    private static boolean floor(BlockState state) {
        return state.is(BlockTags.DIRT) || state.is(BlockTags.BASE_STONE_OVERWORLD) || state.is(BlockTags.SAND)
                || state.is(Blocks.COARSE_DIRT) || state.is(Blocks.GRAVEL) || state.is(Blocks.TUFF) || state.is(Blocks.BLACKSTONE)
                || state.is(Blocks.BASALT) || state.is(Blocks.CRYING_OBSIDIAN) || state.is(ModBlocks.MAELSTROM_HULL.get());
    }

    private void strike(double x, double y, double z) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
        if (bolt == null) return;
        bolt.snapTo(x, y, z);
        bolt.setVisualOnly(true);
        level.addFreshEntity(bolt);
        bolts++;
    }

    private void gone(Piece piece) {
        piece.done = true;
        piece.display.discard();
    }

    private void place(Piece piece, Quaternionf rotation, boolean glide) {
        place(piece, rotation, glide, 0, 0, 0);
    }

    /** Draws a piece with its middle where it is (nudged by so much), turned round its middle. */
    private void place(Piece piece, Quaternionf rotation, boolean glide, float nx, float ny, float nz) {
        // The display draws its block from its own corner, scaled, turned and then moved: so move it by where the middle
        // should be, less where the turn puts the middle.
        Vector3f translation = new Vector3f((float) (piece.x - piece.ox) + nx, (float) (piece.y - piece.oy) + ny, (float) (piece.z - piece.oz) + nz)
                .sub(rotation.transform(new Vector3f(0.5f * piece.size)));
        DisplayInvoker display = (DisplayInvoker) piece.display;
        display.eternalblade$setTransformation(new Transformation(translation, new Quaternionf(rotation), new Vector3f(piece.size), null));
        if (glide) display.eternalblade$setTransformationInterpolationDelay(0);
    }

    // --- Never left behind

    private static void onServerStopping(ServerStoppingEvent event) {
        for (MaelstromCollapse collapse : ACTIVE) {
            for (Piece piece : collapse.pieces) piece.display.discard();
        }
        ACTIVE.clear();
    }

    private static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.loadedFromDisk() && event.getEntity().entityTags().contains(TAG)) event.setCanceled(true);
    }
}
