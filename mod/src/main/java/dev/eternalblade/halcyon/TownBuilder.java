package dev.eternalblade.halcyon;

import dev.eternalblade.registry.ModBlocks;
import dev.eternalblade.vault.Canvas;
import dev.eternalblade.vault.Rooms;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Builds one of Halcyon's ruined Meridian towns: timber houses round a plaza, a hundred years of storms after anyone
 * last lived in them. Walls have fallen to jagged stumps, roofs have holes torn in them, and vines and moss have got
 * in. Each house stands on its own patch of ground, on a stone footing where the ground falls away.
 *
 * <p>An ordinary town has a well in its plaza, its name on a signpost, and beside the well the hatch of its storm
 * cellar: a Meridian-built room that no storm can touch, where Ilse left a copy of her Schematic for whoever came. The
 * capital is built round Halcyon's Waygate instead, with signposts on the gate's platform pointing to the nearest
 * towns.
 */
final class TownBuilder {
    private static final int PLAZA = 5;
    private static final ResourceKey<LootTable> CELLAR_LOOT = Rooms.loot("chests/storm_cellar");
    private static final ResourceKey<LootTable> HOUSE_LOOT = Rooms.loot("chests/halcyon_house");

    private final ServerLevel level;
    /** The town's middle, on the ground: the plaza's level. */
    private final BlockPos center;
    private final RandomSource random;
    private final TownPalette palette;
    /** What's been placed so far, as circles (x, z, radius) that nothing else may overlap. */
    private final List<int[]> taken = new ArrayList<>();
    /** The houses, as circles (x, z, radius) just round their walls, which paths keep out of. */
    private final List<int[]> footprints = new ArrayList<>();
    private final boolean overgrown;

    TownBuilder(ServerLevel level, BlockPos center, RandomSource random) {
        this.level = level;
        this.center = center;
        this.random = random;
        this.palette = TownPalette.of(level.getBiome(center));
        this.overgrown = palette == TownPalette.JUNGLE || palette == TownPalette.SWAMP;
    }

    /** An ordinary town: the plaza, its well and signpost, the storm cellar, and five to eight houses round them. */
    void buildTown(String name) {
        Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        plaza();
        well();
        cellar(center.relative(side, 3), side);
        BlockPos post = center.relative(side.getOpposite(), PLAZA - 1);
        signpost(post, angleTo(center, post), Component.literal("~ " + name + " ~"), Component.translatable("sign.eternalblade.town"),
                Component.empty(), Component.empty());
        taken.add(new int[] {center.getX(), center.getZ(), PLAZA + 3});
        houses(5 + random.nextInt(4), 11, 30);
    }

    /**
     * The capital, round Halcyon's Waygate: a signpost in front of the gate with the town's name, one at the platform's
     * edge pointing to each of the nearest towns, and ten to thirteen houses.
     */
    void buildCapital(String name, WaygateRing ring, List<Towns.Town> nearest) {
        BlockPos front = ring.arrival().relative(ring.facing(), 3).below();
        signpost(front, angleTo(center, front), Component.literal("~ " + name + " ~"), Component.translatable("sign.eternalblade.capital.1"),
                Component.translatable("sign.eternalblade.capital.2"), Component.empty());
        pointTo(ring, nearest);
        taken.add(new int[] {center.getX(), center.getZ(), 11});
        houses(10 + random.nextInt(4), 17, 42);
    }

    /**
     * Signposts at the edge of the capital's platform, one toward each of the nearest towns: its name, a row of arrows
     * and how far it is. Each sign stands edge-on to its town, so the arrows point the way, on both faces; the face whose
     * arrows say {@code >>>} or {@code <<<} is the one turned toward the gate's arrival point. A signpost already there
     * toward a town is turned and rewritten in place, which is how {@code /eternalblade town signs} fixes capitals built
     * before the arrows.
     */
    void pointTo(WaygateRing ring, List<Towns.Town> towns) {
        List<BlockPos> used = new ArrayList<>();
        used.add(ring.arrival().relative(ring.facing(), 3).below());
        for (Towns.Town town : towns) {
            double angle = angleTo(center, town.center());
            int distance = (int) Math.round(Math.sqrt(town.center().distSqr(center.atY(town.center().getY()))));
            BlockPos post = null;
            // An old signpost toward this town first, then a clear spot for a new one.
            for (int pass = 0; pass < 2 && post == null; pass++) {
                for (int radius = 7; radius >= 6 && post == null; radius--) {
                    BlockPos spot = center.offset((int) Math.round(Math.cos(angle) * radius), 0, (int) Math.round(Math.sin(angle) * radius));
                    if (used.contains(spot)) continue;
                    boolean old = level.getBlockState(spot.above(2)).getBlock() instanceof StandingSignBlock;
                    boolean clear = level.getBlockState(spot.above()).isAir() && level.getBlockState(spot.above(2)).isAir();
                    if (pass == 0 ? old : clear) post = spot;
                }
            }
            if (post == null) continue;
            used.add(post);
            arrowSign(post, angle, ring.arrival(), Component.literal(town.name()),
                    Component.translatable("sign.eternalblade.blocks_away", distance));
        }
    }

    /**
     * A signpost on the ground at pos whose arrows point along angle (radians, from +x toward +z): the sign stands
     * edge-on to that way, its front toward whichever side is nearer the viewer's spot.
     */
    private void arrowSign(BlockPos ground, double angle, BlockPos viewer, Component name, Component distance) {
        // Someone looking along angle - 90 degrees has the way on their right; along angle + 90, on their left.
        double right = angle - Math.PI / 2, left = angle + Math.PI / 2;
        double fromRight = viewer.distToCenterSqr(ground.getX() + 0.5 - Math.cos(right), viewer.getY(), ground.getZ() + 0.5 - Math.sin(right));
        double fromLeft = viewer.distToCenterSqr(ground.getX() + 0.5 - Math.cos(left), viewer.getY(), ground.getZ() + 0.5 - Math.sin(left));
        boolean pointsRight = fromRight <= fromLeft;
        signpost(ground, pointsRight ? right : left, name, arrows(pointsRight), distance, Component.empty());
        // Seen from behind, the way is on the other hand.
        write(ground.above(2), false, name, arrows(!pointsRight), distance, Component.empty());
    }

    private static Component arrows(boolean right) {
        return Component.literal((right ? ">" : "<").repeat(11)).withStyle(ChatFormatting.BOLD);
    }

    // --- The plaza

    /** Levels the plaza: a disc of worn paving at the town's middle, where the ground's near enough level. */
    private void plaza() {
        int y0 = center.getY();
        for (int dx = -PLAZA; dx <= PLAZA; dx++) {
            for (int dz = -PLAZA; dz <= PLAZA; dz++) {
                if (dx * dx + dz * dz > PLAZA * PLAZA + 2) continue;
                BlockPos ground = Halcyon.groundAt(level, center.getX() + dx, center.getZ() + dz);
                if (Math.abs(ground.getY() - y0) > 3 || !level.getFluidState(ground).isEmpty()) continue;
                BlockPos top = center.offset(dx, 0, dz);
                for (int y = 1; y <= 6; y++) clear(top.above(y));
                int roll = random.nextInt(20);
                set(top, roll < 12 ? palette.base() : roll < 17 ? palette.baseAlt() : palette.road());
                foundation(top.below(), palette.base());
            }
        }
    }

    /** A well in the middle of the plaza: a rim round a column of water, four posts and a little roof, one post fallen. */
    private void well() {
        int fallen = random.nextInt(4);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                for (int y = -4; y <= 0; y++) {
                    set(center.offset(dx, y, dz), dx == 0 && dz == 0 && y > -4 ? Blocks.WATER.defaultBlockState() : stone());
                }
                if (dx == 0 && dz == 0) continue;
                set(center.offset(dx, 1, dz), stone());
                if (dx != 0 && dz != 0) {
                    int corner = (dx > 0 ? 1 : 0) + (dz > 0 ? 2 : 0);
                    if (corner == fallen) continue;
                    set(center.offset(dx, 2, dz), palette.fence());
                    set(center.offset(dx, 3, dz), palette.fence());
                }
            }
        }
        BlockState cap = palette.flatRoof() != null ? palette.flatRoof() : palette.roofFill();
        set(center.above(4), palette.roofFill());
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (random.nextInt(4) != 0) set(center.above(4).relative(direction), cap);
        }
    }

    /**
     * A storm cellar, its hatch at the given spot in the plaza and its room running toward side: Meridian brick, so
     * nothing can break in but by the ladder. In it, a chest with a copy of Ilse's Schematic (Lootr gives each player
     * their own), barrels of supplies, two lanterns, and her note on the wall.
     */
    private void cellar(BlockPos hatch, Direction side) {
        Canvas c = new Canvas(level, hatch, side);
        BlockState bricks = ModBlocks.MERIDIAN_BRICKS.get().defaultBlockState();
        BlockState stone = ModBlocks.MERIDIAN_STONE.get().defaultBlockState();
        for (int x = -3; x <= 3; x++) {
            for (int y = -6; y <= -2; y++) {
                for (int z = -1; z <= 5; z++) {
                    boolean shell = Math.abs(x) == 3 || y == -6 || y == -2 || z == -1 || z == 5;
                    if (!shell) c.air(x, y, z);
                    else c.set(x, y, z, y == -6 ? stone : bricks);
                }
            }
        }
        c.set(1, -1, 0, bricks);
        c.set(-1, -1, 0, bricks);
        c.set(0, -1, -1, bricks);
        c.set(0, -1, 1, bricks);
        for (int y = -5; y <= -1; y++) c.set(0, y, 0, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, c.back));
        c.set(0, 0, 0, palette.hatch().setValue(TrapDoorBlock.FACING, c.back).setValue(TrapDoorBlock.HALF, Half.TOP)
                .setValue(TrapDoorBlock.OPEN, false));
        Rooms.container(c, 0, -5, 4, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, c.front), CELLAR_LOOT, random);
        for (int x = -2; x <= 2; x += 4) {
            Rooms.container(c, x, -5, 4, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP), HOUSE_LOOT, random);
            c.set(x, -5, 1, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, false));
            if (random.nextBoolean()) c.set(x, -3, 4, Blocks.COBWEB.defaultBlockState());
        }
        c.set(0, -4, 4, palette.wallSign().defaultBlockState().setValue(WallSignBlock.FACING, c.front));
        write(c.pos(0, -4, 4), Component.translatable("sign.eternalblade.cellar.0"), Component.translatable("sign.eternalblade.cellar.1"),
                Component.translatable("sign.eternalblade.cellar.2"), Component.translatable("sign.eternalblade.cellar.3"));
    }

    /**
     * A fence post on the ground at pos with a sign on top, and its four lines. The sign's text faces someone looking at
     * it along angle (radians, from +x toward +z).
     */
    private void signpost(BlockPos ground, double angle, Component... lines) {
        set(ground.above(), palette.fence());
        // A sign faces whoever placed it, and someone looking along angle has this yaw.
        float yaw = (float) Math.toDegrees(Math.atan2(-Math.cos(angle), Math.sin(angle)));
        set(ground.above(2), palette.sign().defaultBlockState().setValue(StandingSignBlock.ROTATION, RotationSegment.convertToSegment(yaw + 180.0f)));
        write(ground.above(2), lines);
    }

    /** The angle (radians, from +x toward +z) from a toward b. */
    private static double angleTo(BlockPos a, BlockPos b) {
        return Math.atan2(b.getZ() - a.getZ(), b.getX() - a.getX());
    }

    private void write(BlockPos pos, Component... lines) {
        write(pos, true, lines);
    }

    /** A sign's front or back text, and waxes it. */
    private void write(BlockPos pos, boolean front, Component... lines) {
        if (!(level.getBlockEntity(pos) instanceof SignBlockEntity sign)) return;
        SignText text = sign.getText(front);
        for (int i = 0; i < lines.length && i < 4; i++) text = text.setMessage(i, lines[i]);
        sign.setText(text, front);
        sign.setWaxed(true);
    }

    // --- Houses

    /** Up to count houses at near to far blocks from the middle, each facing it, joined to the plaza by paths. */
    private void houses(int count, int near, int far) {
        List<BlockPos> doors = new ArrayList<>();
        for (int tries = 0; tries < count * 10 && doors.size() < count; tries++) {
            double angle = random.nextDouble() * 2 * Math.PI;
            int distance = near + random.nextInt(far - near + 1);
            int x = center.getX() + (int) Math.round(Math.cos(angle) * distance);
            int z = center.getZ() + (int) Math.round(Math.sin(angle) * distance);
            int halfWidth = 2 + random.nextInt(3), halfDepth = 2 + random.nextInt(3);
            int radius = Math.max(halfWidth, halfDepth) + 2;
            if (!free(x, z, radius)) continue;
            BlockPos ground = Halcyon.groundAt(level, x, z);
            if (!dry(ground) || Math.abs(ground.getY() - center.getY()) > 14) continue;
            int low = ground.getY(), high = ground.getY(), reach = Math.max(halfWidth, halfDepth) + 1;
            boolean ok = true;
            for (int sx = -1; sx <= 1 && ok; sx += 2) {
                for (int sz = -1; sz <= 1 && ok; sz += 2) {
                    BlockPos corner = Halcyon.groundAt(level, x + sx * reach, z + sz * reach);
                    ok = dry(corner);
                    low = Math.min(low, corner.getY());
                    high = Math.max(high, corner.getY());
                }
            }
            if (!ok || high - low > 4) continue;
            taken.add(new int[] {x, z, radius});
            footprints.add(new int[] {x, z, Math.max(halfWidth, halfDepth) + 1});
            Direction back = Direction.getApproximateNearest(x - center.getX(), 0, z - center.getZ());
            doors.add(house(new Canvas(level, ground, back), halfWidth, halfDepth));
        }
        for (BlockPos door : doors) path(door);
    }

    private boolean free(int x, int z, int radius) {
        for (int[] circle : taken) {
            long dx = x - circle[0], dz = z - circle[1], r = radius + circle[2];
            if (dx * dx + dz * dz < r * r) return false;
        }
        return true;
    }

    private boolean dry(BlockPos ground) {
        return level.getFluidState(ground).isEmpty() && level.getFluidState(ground.above()).isEmpty();
    }

    /**
     * A ruined house on the canvas's origin, its door in the front wall: halfWidth either side of the middle and
     * halfDepth front to back. Returns the spot just outside the door.
     */
    private BlockPos house(Canvas c, int halfWidth, int halfDepth) {
        int height = 3 + random.nextInt(2);
        // Clear the site and lay the floor on a footing.
        for (int x = -halfWidth - 1; x <= halfWidth + 1; x++) {
            for (int z = -halfDepth - 1; z <= halfDepth + 1; z++) {
                for (int y = 1; y <= height + halfWidth + 4; y++) clear(c.pos(x, y, z));
                if (Math.abs(x) > halfWidth || Math.abs(z) > halfDepth) continue;
                boolean edge = Math.abs(x) == halfWidth || Math.abs(z) == halfDepth;
                c.set(x, 0, z, edge ? palette.base() : floor());
                foundation(c.pos(x, -1, z), palette.base());
            }
        }
        // The walls: each column of the wall stands to its own height, lower where a corner has come down.
        int fallX = random.nextBoolean() ? -halfWidth : halfWidth, fallZ = random.nextBoolean() ? -halfDepth : halfDepth;
        boolean collapsed = random.nextInt(3) == 0;
        int[][] standing = new int[2 * halfWidth + 1][2 * halfDepth + 1];
        for (int x = -halfWidth; x <= halfWidth; x++) {
            for (int z = -halfDepth; z <= halfDepth; z++) {
                if (Math.abs(x) != halfWidth && Math.abs(z) != halfDepth) continue;
                boolean corner = Math.abs(x) == halfWidth && Math.abs(z) == halfDepth;
                boolean near = collapsed && Math.abs(x - fallX) + Math.abs(z - fallZ) <= 3;
                int top = 0;
                for (int y = 1; y <= height; y++) {
                    double odds = 0.03 + 0.12 * (y - 1) + (near ? 0.4 : 0);
                    if (corner) odds *= 0.5;
                    if (random.nextDouble() < odds) break;
                    top = y;
                }
                standing[x + halfWidth][z + halfDepth] = top;
                for (int y = 1; y <= top; y++) {
                    c.set(x, y, z, corner ? palette.log() : y == 1 ? (random.nextInt(4) == 0 ? palette.baseAlt() : palette.base()) : palette.wall());
                }
            }
        }
        // Windows in the side and back walls, some still glazed; the doorway, some with a door still in it.
        window(c, -halfWidth, 0, standing[0][halfDepth], c.back);
        window(c, halfWidth, 0, standing[2 * halfWidth][halfDepth], c.back);
        window(c, 0, halfDepth, standing[halfWidth][2 * halfDepth], c.right);
        c.air(0, 1, -halfDepth);
        c.air(0, 2, -halfDepth);
        if (random.nextInt(5) < 2) Rooms.door(c, 0, 1, -halfDepth, palette.door());
        // The roof, if any of it's left.
        boolean full = !collapsed && minimum(standing) >= height;
        if (palette.flatRoof() != null) flatRoof(c, halfWidth, halfDepth, height, standing, full);
        else if (random.nextInt(10) < 7) pitchedRoof(c, halfWidth, halfDepth, height, standing, full);
        furnish(c, halfWidth, halfDepth, height, collapsed ? fallX : 0, collapsed ? fallZ : 0);
        vines(c, halfWidth, halfDepth, standing);
        return c.pos(0, 1, -halfDepth - 1);
    }

    private static int minimum(int[][] standing) {
        int min = Integer.MAX_VALUE;
        for (int[] row : standing) {
            for (int top : row) {
                if (top > 0) min = Math.min(min, top);
            }
        }
        return min;
    }

    private void window(Canvas c, int x, int z, int top, Direction along) {
        if (top < 3) return;
        if (random.nextBoolean()) {
            c.air(x, 2, z);
        } else {
            BlockState pane = Rooms.with(Rooms.with(Blocks.GLASS_PANE.defaultBlockState(), along.getSerializedName(), true),
                    along.getOpposite().getSerializedName(), true);
            c.set(x, 2, z, pane);
        }
    }

    /**
     * A pitched roof of stairs over the walls, its ridge along the house's longer side, with gable ends; holes torn
     * in it, and over a house whose walls have partly fallen, only scraps.
     */
    private void pitchedRoof(Canvas c, int halfWidth, int halfDepth, int height, int[][] standing, boolean full) {
        boolean alongDepth = halfDepth >= halfWidth;
        int across = alongDepth ? halfWidth : halfDepth, along = alongDepth ? halfDepth : halfWidth;
        Direction up = alongDepth ? c.right : c.back;
        int hole = random.nextInt(2 * along + 1) - along, holeSide = random.nextBoolean() ? 1 : -1;
        double keep = full ? 0.85 : 0.3;
        for (int v = -along - 1; v <= along + 1; v++) {
            for (int u = -across - 1; u <= across + 1; u++) {
                // From the eaves, level with the wall's top just outside it, up a block a step to the ridge.
                int y = height + (u == 0 ? across : across + 1 - Math.abs(u));
                if (Integer.signum(u) == holeSide && Math.abs(v - hole) <= 1) continue;
                if (random.nextDouble() > keep) continue;
                int x = alongDepth ? u : v, z = alongDepth ? v : u;
                BlockState state = u == 0 ? palette.roofFill()
                        : palette.roof().setValue(StairBlock.FACING, u < 0 ? up : up.getOpposite()).setValue(StairBlock.HALF, Half.BOTTOM);
                c.set(x, y, z, state);
            }
            // The gable ends, over whole walls.
            if (Math.abs(v) != along) continue;
            for (int u = -across; u <= across; u++) {
                int x = alongDepth ? u : v, z = alongDepth ? v : u;
                if (standing[x + halfWidth][z + halfDepth] < height) continue;
                int peak = height + across - Math.abs(u) - (u == 0 ? 1 : 0);
                for (int y = height + 1; y <= peak; y++) c.set(x, y, z, palette.roofFill());
            }
        }
    }

    /** A flat roof of slabs over the walls, for the dry lands; holed like the pitched ones. */
    private void flatRoof(Canvas c, int halfWidth, int halfDepth, int height, int[][] standing, boolean full) {
        int holeX = random.nextInt(2 * halfWidth + 1) - halfWidth, holeZ = random.nextInt(2 * halfDepth + 1) - halfDepth;
        double keep = full ? 0.85 : 0.25;
        BlockState slab = palette.flatRoof().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
        for (int x = -halfWidth; x <= halfWidth; x++) {
            for (int z = -halfDepth; z <= halfDepth; z++) {
                if (Math.abs(x - holeX) <= 1 && Math.abs(z - holeZ) <= 1) continue;
                if (random.nextDouble() > keep) continue;
                boolean edge = Math.abs(x) == halfWidth || Math.abs(z) == halfDepth;
                if (edge && standing[x + halfWidth][z + halfDepth] < height) continue;
                c.set(x, height + 1, z, slab);
            }
        }
    }

    /** What's left inside: a barrel of someone's things, a workbench or furnace, moss, cobwebs, fallen stones. */
    private void furnish(Canvas c, int halfWidth, int halfDepth, int height, int fallX, int fallZ) {
        int innerX = halfWidth - 1, innerZ = halfDepth - 1;
        if (random.nextInt(5) < 3) {
            Rooms.container(c, innerX, 1, innerZ, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP), HOUSE_LOOT, random);
        }
        Block[] fixtures = {Blocks.CRAFTING_TABLE, Blocks.FURNACE, Blocks.CAULDRON, Blocks.COMPOSTER};
        if (random.nextBoolean()) c.set(-innerX, 1, innerZ, Rooms.facing(fixtures[random.nextInt(fixtures.length)].defaultBlockState(), c.front));
        for (int x = -innerX; x <= innerX; x++) {
            for (int z = -innerZ; z <= innerZ; z++) {
                if (!c.get(x, 1, z).isAir()) continue;
                if (fallX != 0 && Math.abs(x - fallX) + Math.abs(z - fallZ) <= 3 && random.nextInt(3) == 0) {
                    c.set(x, 1, z, random.nextBoolean() ? palette.baseAlt() : palette.wall());
                } else if (random.nextInt(overgrown ? 4 : 9) == 0) {
                    c.set(x, 1, z, Blocks.MOSS_CARPET.defaultBlockState());
                }
            }
        }
        for (int sx = -1; sx <= 1; sx += 2) {
            for (int sz = -1; sz <= 1; sz += 2) {
                if (random.nextInt(3) == 0 && c.get(sx * innerX, height, sz * innerZ).isAir()) {
                    c.set(sx * innerX, height, sz * innerZ, Blocks.COBWEB.defaultBlockState());
                }
            }
        }
    }

    /** Vines up the outside of the walls: thick in jungles and swamps, a few elsewhere. */
    private void vines(Canvas c, int halfWidth, int halfDepth, int[][] standing) {
        int odds = overgrown ? 3 : 10;
        for (int x = -halfWidth; x <= halfWidth; x++) {
            for (int z = -halfDepth; z <= halfDepth; z++) {
                int top = standing[x + halfWidth][z + halfDepth];
                if (top == 0 || random.nextInt(odds) != 0) continue;
                // Outward from this stretch of wall: away from the middle along whichever side it's on.
                int ox = Math.abs(x) == halfWidth ? Integer.signum(x) : 0, oz = ox == 0 ? Integer.signum(z) : 0;
                if (ox == 0 && oz == 0) continue;
                Direction inward = ox != 0 ? (ox > 0 ? c.left : c.right) : (oz > 0 ? c.front : c.back);
                BlockState vine = Blocks.VINE.defaultBlockState().setValue(VineBlock.getPropertyForFace(inward), true);
                for (int y = top; y >= 1; y--) {
                    if (!c.get(x + ox, y, z + oz).isAir()) break;
                    c.set(x + ox, y, z + oz, vine);
                }
            }
        }
    }

    /** A worn path from the plaza's edge to a door, along the top of the ground. */
    private void path(BlockPos door) {
        double dx = door.getX() - center.getX(), dz = door.getZ() - center.getZ();
        double length = Math.sqrt(dx * dx + dz * dz);
        double start = taken.isEmpty() ? PLAZA : taken.get(0)[2] - 2;
        for (double t = start; t <= length; t += 0.7) {
            int x = (int) Math.round(center.getX() + dx * t / length), z = (int) Math.round(center.getZ() + dz * t / length);
            if (random.nextInt(8) == 0 || inHouse(x, z)) continue;
            BlockPos ground = Halcyon.groundAt(level, x, z);
            BlockState state = level.getBlockState(ground);
            if (!level.getFluidState(ground).isEmpty() || Math.abs(ground.getY() - door.getY()) > 8) continue;
            BlockState road;
            if (state.is(BlockTags.DIRT)) road = Blocks.DIRT_PATH.defaultBlockState();
            else if (state.is(BlockTags.SAND) || state.is(BlockTags.BASE_STONE_OVERWORLD) || state.is(BlockTags.TERRACOTTA)
                    || state.is(Blocks.SNOW_BLOCK) || state.is(Blocks.GRAVEL) || state.is(Blocks.MUD)) road = palette.road();
            else continue;
            set(ground, road);
            clear(ground.above());
        }
    }

    private boolean inHouse(int x, int z) {
        for (int[] house : footprints) {
            long dx = x - house[0], dz = z - house[1];
            if (dx * dx + dz * dz < (long) house[2] * house[2]) return true;
        }
        return false;
    }

    // --- Blocks

    private BlockState stone() {
        return random.nextInt(4) == 0 ? palette.baseAlt() : palette.base();
    }

    private BlockState floor() {
        int roll = random.nextInt(10);
        return roll < 7 ? palette.floor() : roll < 9 ? Blocks.COARSE_DIRT.defaultBlockState() : palette.baseAlt();
    }

    /** Fills whatever isn't ground under pos (air, water, plants) with fill, down to the ground or ten blocks. */
    private void foundation(BlockPos pos, BlockState fill) {
        for (int i = 0; i < 10 && pos.getY() > level.getMinY(); i++, pos = pos.below()) {
            BlockState state = level.getBlockState(pos);
            if (!Halcyon.open(state) && state.getFluidState().isEmpty()) return;
            set(pos, fill);
        }
    }

    /** Clears a block that's in the way: anything but air. */
    private void clear(BlockPos pos) {
        if (!level.getBlockState(pos).isAir()) set(pos, Blocks.AIR.defaultBlockState());
    }

    private void set(BlockPos pos, BlockState state) {
        level.setBlock(pos, state, Canvas.FLAGS);
    }
}
