package dev.eternalblade.vault;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * Sefa Lind's vault, on an island floating high over a dragon's roost, reached only through the air the dragon rules.
 * The island is scorched, frozen or crackled to match the roost's dragon, with bones jutting from it and its hoard
 * spilled over the grass; the vault is cased in the same stone, and inside, the hoard is piled around the chest.
 */
final class RoostVault {
    /** How high over the roost the island floats. */
    private static final int HEIGHT = 45;
    private static final int RADIUS = 11;

    /** The blocks of one kind of dragon's land. */
    private record Element(BlockState grass, BlockState dirt, BlockState path, BlockState stone, BlockState cobble,
                           BlockState pile, BlockState light, Block sign) {
        static Element of(String kind) {
            String grass = kind.equals("ice") ? "frozen" : kind.equals("lightning") ? "crackled" : "chared";
            BlockState light = switch (kind) {
                case "ice" -> Blocks.SEA_LANTERN.defaultBlockState();
                case "lightning" -> Blocks.PEARLESCENT_FROGLIGHT.defaultBlockState();
                default -> Blocks.SHROOMLIGHT.defaultBlockState();
            };
            String pile = switch (kind) {
                case "ice" -> "silver_pile";
                case "lightning" -> "copper_pile";
                default -> "gold_pile";
            };
            Block sign = switch (kind) {
                case "ice" -> Blocks.SPRUCE_WALL_SIGN;
                case "lightning" -> Blocks.WARPED_WALL_SIGN;
                default -> Blocks.CRIMSON_WALL_SIGN;
            };
            return new Element(Rooms.block("iceandfire:" + grass + "_grass", Blocks.GRASS_BLOCK),
                    Rooms.block("iceandfire:" + grass + "_dirt", Blocks.DIRT),
                    Rooms.block("iceandfire:" + grass + "_dirt_path", Blocks.DIRT_PATH),
                    Rooms.block("iceandfire:" + grass + "_stone", Blocks.STONE),
                    Rooms.block("iceandfire:" + grass + "_cobblestone", Blocks.COBBLESTONE),
                    Rooms.block("iceandfire:" + pile, Blocks.AIR), light, sign);
        }
    }

    private RoostVault() {}

    static @Nullable BlockPos build(VaultKind.Host host) {
        ServerLevel level = host.level();
        RandomSource random = host.random();
        BlockPos center = host.anchor();
        int top;
        String kind;
        if (host.start() != null) {
            center = host.start().getBoundingBox().getCenter();
            top = Math.min(center.getY() + HEIGHT, level.getMaxY() - 15);
            String path = host.structure() == null ? "" : host.structure().getPath();
            kind = path.startsWith("ice") ? "ice" : path.startsWith("lightning") ? "lightning" : "fire";
        } else {
            top = Math.min(center.getY() + 12, level.getMaxY() - 15);
            kind = new String[]{"fire", "ice", "lightning"}[random.nextInt(3)];
        }
        Element element = Element.of(kind);
        int cx = center.getX();
        int cz = center.getZ();

        // The island: a disc of grass over a cone of stone, its edge and underside ragged.
        float phase1 = random.nextFloat() * Mth.TWO_PI;
        float phase2 = random.nextFloat() * Mth.TWO_PI;
        for (int dx = -RADIUS - 2; dx <= RADIUS + 2; dx++) {
            for (int dz = -RADIUS - 2; dz <= RADIUS + 2; dz++) {
                double angle = Math.atan2(dz, dx);
                double edge = RADIUS + 0.9 * Math.sin(3 * angle + phase1) + 0.7 * Math.sin(5 * angle + phase2);
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d > edge) continue;
                int depth = 2 + (int) Math.round((edge - d) / edge * 14) + random.nextInt(2);
                for (int k = 0; k <= depth; k++) {
                    BlockState state = k == 0 ? element.grass() : k <= 2 ? element.dirt()
                            : random.nextInt(4) == 0 ? element.cobble() : element.stone();
                    Canvas.place(level, new BlockPos(cx + dx, top - k, cz + dz), state, false);
                }
                // The hoard spilled over the grass, away from the vault's footprint.
                if (d > 9 && !element.pile().isAir() && random.nextInt(5) == 0) {
                    Canvas.place(level, new BlockPos(cx + dx, top + 1, cz + dz), Rooms.with(element.pile(), "layers", 1 + random.nextInt(3)), false);
                }
            }
        }

        // The vault, sunk a block into the island, cased in its stone; a path to its door; a bone at each corner.
        Direction back = host.facing() != null ? host.facing() : Spots.anyDirection(random);
        Canvas c = Canvas.at(level, new BlockPos(cx, top - 1, cz), back, 5, 0, 5);
        for (int x = -1; x <= 11; x++) {
            for (int y = 1; y <= 8; y++) {
                for (int z = -1; z <= 11; z++) {
                    if (x > -1 && x < 11 && y < 8 && z > -1 && z < 11) continue;
                    c.set(x, y, z, random.nextInt(6) == 0 ? element.cobble() : element.stone());
                }
            }
        }
        c.fill(5, 2, -1, 5, 3, -1, Rooms.AIR);
        c.fill(4, 1, -4, 6, 1, -1, element.path());
        BlockState bone = Rooms.block("iceandfire:dragon_bone_block", Blocks.BONE_BLOCK);
        BlockState boneWall = Rooms.block("iceandfire:dragon_bone_wall", Blocks.BONE_BLOCK);
        for (int x = -1; x <= 11; x += 12) {
            for (int z = -1; z <= 11; z += 12) {
                c.set(x, 9, z, bone);
                c.set(x, 10, z, boneWall);
            }
        }
        for (int x = 2; x <= 8; x += 6) {
            c.fill(x, 2, -3, x, 3, -3, boneWall);
            c.set(x, 4, -3, element.light());
        }
        if (!element.pile().isAir()) {
            for (int i = 0; i < 6; i++) {
                c.set(random.nextInt(11), 9, random.nextInt(11), Rooms.with(element.pile(), "layers", 1 + random.nextInt(2)));
            }
        }

        Palette palette = new Palette(element.stone(), element.cobble(), element.stone(), bone, element.light(), false,
                element.light(), element.sign());
        BlockPos door = Rooms.vault(c, VaultKind.ROOST, palette, random);
        // The hoard, piled around the chest and along the walls, leaving a way from the door to the chest.
        if (!element.pile().isAir()) {
            for (int x = 2; x <= 8; x++) {
                for (int z = 2; z <= 8; z++) {
                    if (x == 5 || ((x == 2 || x == 8) && (z == 2 || z == 8))) continue;
                    int layers = 1 + Math.max(0, (z - 2) / 2) + random.nextInt(2);
                    if (random.nextInt(3) != 0) c.set(x, 2, z, Rooms.with(element.pile(), "layers", Math.min(layers, 5)));
                }
            }
        }
        return door;
    }
}
