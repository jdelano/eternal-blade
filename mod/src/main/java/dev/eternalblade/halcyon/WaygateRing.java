package dev.eternalblade.halcyon;

import dev.eternalblade.block.WaygatePortalBlock;
import dev.eternalblade.block.WaygateSocketBlock;
import dev.eternalblade.registry.ModBlocks;
import dev.eternalblade.vault.Canvas;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * A Waygate: a round platform of Meridian stone with a ring standing on it, nine blocks across, and the socket its
 * core sits on beside it. Laid out on a {@link Canvas} whose origin is the middle of the platform's top and whose back
 * is the way through the ring: the ring stands at z 2, the socket at (-6, 1, 0), and travellers arrive at (0, 1, -4),
 * in front of the ring and looking away from it.
 *
 * <p>The one at home is a ruin until a Waygate Core is set on its socket: a third of its ring lies scattered over the
 * platform. Take the core off and it's a ruin again ({@link WaygateCollapse}). Halcyon's is whole but dark: it lets
 * people in and never out, and lights up only for a moment as someone arrives (see {@link Waygates}).
 */
public final class WaygateRing {
    private static final int RADIUS = 4, CENTER_Y = 4, PLANE_Z = 2, PLATFORM = 7;
    private static final int SOCKET_X = -6, SOCKET_Y = 1, SOCKET_Z = 0;

    private final Canvas c;

    private WaygateRing(Canvas c) {
        this.c = c;
    }

    /** The Waygate whose platform's middle is at origin. */
    public static WaygateRing at(ServerLevel level, BlockPos origin, Direction back) {
        return new WaygateRing(new Canvas(level, origin, back));
    }

    /** The Waygate beside a socket that faces back. */
    public static WaygateRing forSocket(ServerLevel level, BlockPos socket, Direction back) {
        return new WaygateRing(Canvas.at(level, socket, back, SOCKET_X, SOCKET_Y, SOCKET_Z));
    }

    private static double distance(int x, int y) {
        return Math.sqrt(x * x + (y - CENTER_Y) * (y - CENTER_Y));
    }

    private static boolean ring(int x, int y) {
        double d = distance(x, y);
        return d >= RADIUS - 0.5 && d < RADIUS + 0.5;
    }

    private static boolean inside(int x, int y) {
        return y >= 1 && distance(x, y) < RADIUS - 0.5;
    }

    public BlockPos arrival() {
        return c.pos(0, 1, -4);
    }

    /** The way someone arriving looks: out over the world, away from the ring. */
    public Direction facing() {
        return c.front;
    }

    public BlockPos origin() {
        return c.origin;
    }

    /** The way through the ring. */
    public Direction back() {
        return c.back;
    }

    /** The middle of the ring. */
    public BlockPos center() {
        return c.pos(0, CENTER_Y, PLANE_Z);
    }

    /** The ring's empty places, lowest first. */
    public List<BlockPos> gaps() {
        List<BlockPos> gaps = new ArrayList<>();
        for (int y = 0; y <= 2 * RADIUS; y++) {
            for (int x = -RADIUS; x <= RADIUS; x++) {
                if (ring(x, y) && !c.get(x, y, PLANE_Z).is(ModBlocks.WAYGATE_FRAME.get())) gaps.add(c.pos(x, y, PLANE_Z));
            }
        }
        return gaps;
    }

    /** The pieces of the ring that can come loose: those standing two blocks up and higher, as the ruin's missing ones were. */
    public List<BlockPos> loose() {
        List<BlockPos> loose = new ArrayList<>();
        for (int y = 2; y <= 2 * RADIUS; y++) {
            for (int x = -RADIUS; x <= RADIUS; x++) {
                if (ring(x, y) && c.get(x, y, PLANE_Z).is(ModBlocks.WAYGATE_FRAME.get())) loose.add(c.pos(x, y, PLANE_Z));
            }
        }
        return loose;
    }

    /** The pieces of the ring lying on the platform. */
    public List<BlockPos> fallen() {
        List<BlockPos> fallen = new ArrayList<>();
        for (int x = -PLATFORM - 1; x <= PLATFORM + 1; x++) {
            for (int z = -PLATFORM - 1; z <= PLATFORM + 1; z++) {
                for (int y = 1; y <= 2; y++) {
                    if (c.get(x, y, z).is(ModBlocks.WAYGATE_FRAME.get()) && !(z == PLANE_Z && ring(x, y))) fallen.add(c.pos(x, y, z));
                }
            }
        }
        return fallen;
    }

    /** A clear spot on the platform, off the ring's line, for a lost piece to rise out of. */
    public BlockPos rubbleSpot(RandomSource random) {
        for (int tries = 0; tries < 30; tries++) {
            int x = random.nextInt(2 * PLATFORM - 1) - PLATFORM + 1, z = random.nextInt(2 * PLATFORM - 1) - PLATFORM + 1;
            if (Math.abs(z - PLANE_Z) > 1 && x * x + z * z < (PLATFORM - 1) * (PLATFORM - 1) && c.get(x, 1, z).isAir()) return c.pos(x, 1, z);
        }
        return c.pos(0, 1, -3);
    }

    /** Puts the ring back together and clears its fallen pieces off the platform. */
    public void repair() {
        BlockState frame = ModBlocks.WAYGATE_FRAME.get().defaultBlockState();
        for (int x = -PLATFORM - 1; x <= PLATFORM + 1; x++) {
            for (int z = -PLATFORM - 1; z <= PLATFORM + 1; z++) {
                for (int y = 1; y <= 2; y++) {
                    if (c.get(x, y, z).is(ModBlocks.WAYGATE_FRAME.get()) && !(z == PLANE_Z && ring(x, y))) c.air(x, y, z);
                }
            }
        }
        for (int x = -RADIUS; x <= RADIUS; x++) {
            for (int y = 0; y <= 2 * RADIUS; y++) {
                if (ring(x, y)) c.set(x, y, PLANE_Z, frame);
                // Moss and whatever else has grown in the ring, so its light fills it.
                else if (inside(x, y) && !c.get(x, y, PLANE_Z).isAir() && !c.get(x, y, PLANE_Z).is(ModBlocks.WAYGATE_PORTAL.get())) c.air(x, y, PLANE_Z);
            }
        }
    }

    /** Fills the ring with light. */
    public void open() {
        BlockState portal = ModBlocks.WAYGATE_PORTAL.get().defaultBlockState().setValue(WaygatePortalBlock.AXIS, c.right.getAxis());
        for (int x = -RADIUS; x <= RADIUS; x++) {
            for (int y = 1; y < 2 * RADIUS; y++) {
                if (!inside(x, y)) continue;
                BlockState here = c.get(x, y, PLANE_Z);
                if (here.isAir() || here.canBeReplaced() || here.is(ModBlocks.WAYGATE_PORTAL.get())) c.set(x, y, PLANE_Z, portal);
            }
        }
    }

    /** Whether the ring is full of light. */
    public boolean lit() {
        return c.get(0, CENTER_Y, PLANE_Z).is(ModBlocks.WAYGATE_PORTAL.get());
    }

    public void close() {
        for (int x = -RADIUS; x <= RADIUS; x++) {
            for (int y = 1; y < 2 * RADIUS; y++) {
                if (inside(x, y) && c.get(x, y, PLANE_Z).is(ModBlocks.WAYGATE_PORTAL.get())) c.air(x, y, PLANE_Z);
            }
        }
    }

    /** Builds the Waygate on the ground at the canvas's origin: ruined, or whole and dark. */
    public void build(boolean ruined, RandomSource random) {
        BlockState stone = ModBlocks.MERIDIAN_STONE.get().defaultBlockState();
        BlockState bricks = ModBlocks.MERIDIAN_BRICKS.get().defaultBlockState();
        BlockState support = Blocks.STONE_BRICKS.defaultBlockState();
        BlockState frame = ModBlocks.WAYGATE_FRAME.get().defaultBlockState();
        for (int x = -PLATFORM - 1; x <= PLATFORM + 1; x++) {
            for (int z = -PLATFORM - 1; z <= PLATFORM + 1; z++) {
                double d = Math.sqrt(x * x + z * z);
                if (d > PLATFORM + 1.5) continue;
                for (int y = 1; y <= 14; y++) {
                    if (!c.get(x, y, z).isAir()) c.air(x, y, z);
                }
                if (d <= PLATFORM + 0.5) {
                    // Rings of brick in the stone: round the middle and two-thirds of the way out.
                    c.set(x, 0, z, d < 2.5 || (d >= 4.5 && d < 5.5) ? bricks : stone);
                    for (int y = -1; y >= -12 && supportable(c.get(x, y, z)); y--) c.set(x, y, z, support);
                } else if (supportable(c.get(x, 0, z)) && !supportable(c.get(x, -1, z))) {
                    // A step down off the platform's edge, where there's ground to stand it on.
                    c.set(x, 0, z, Blocks.STONE_BRICK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM));
                }
            }
        }
        // The ring, and buttresses either side to hold it up.
        for (int x = -RADIUS; x <= RADIUS; x++) {
            for (int y = 0; y <= 2 * RADIUS; y++) {
                if (!ring(x, y)) continue;
                if (ruined && y >= 2 && random.nextInt(5) < 2) {
                    if (random.nextBoolean()) {
                        int rx = random.nextInt(11) - 5, rz = random.nextInt(9) - 4;
                        if (rz != PLANE_Z && c.get(rx, 1, rz).isAir()) c.set(rx, 1, rz, frame);
                    }
                    continue;
                }
                c.set(x, y, PLANE_Z, frame);
            }
        }
        for (int side = -1; side <= 1; side += 2) {
            for (int y = 1; y <= 3; y++) c.set(side * (RADIUS + 1), y, PLANE_Z, bricks);
            c.set(side * (RADIUS + 2), 1, PLANE_Z, bricks);
            // Lamp posts either side of the way in; the ruin's have long gone dark and broken off.
            c.set(side * 3, 1, -6, bricks);
            if (!ruined) {
                c.set(side * 3, 2, -6, bricks);
                c.set(side * 3, 3, -6, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, false));
            }
        }
        c.set(SOCKET_X, SOCKET_Y, SOCKET_Z, ModBlocks.WAYGATE_SOCKET.get().defaultBlockState().setValue(WaygateSocketBlock.FACING, c.back));
        if (ruined) {
            for (int i = 0; i < 24; i++) {
                int x = random.nextInt(2 * PLATFORM + 1) - PLATFORM, z = random.nextInt(2 * PLATFORM + 1) - PLATFORM;
                if (x * x + z * z <= PLATFORM * PLATFORM && c.get(x, 1, z).isAir()) c.set(x, 1, z, Blocks.MOSS_CARPET.defaultBlockState());
            }
        }
    }

    private static boolean supportable(BlockState state) {
        return state.isAir() || state.canBeReplaced() || !state.getFluidState().isEmpty();
    }
}
