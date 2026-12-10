package dev.eternalblade.vault;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.storage.loot.LootTable;
import org.jspecify.annotations.Nullable;

/**
 * The parts every vault is built from, in a {@link Canvas}'s local coordinates.
 *
 * <p>The vault itself is the same everywhere: an unbreakable box (x 0 to 10, y 0 to 7, z 0 to 10) with its door in
 * the middle of the front wall at (5, 2, 0), lined inside with whatever suits the place it's hidden in. In front of it
 * (z below 0) is an antechamber, reached by a shaft or stairs from the host structure's floor.
 */
public final class Rooms {
    public static final BlockState AIR = Blocks.AIR.defaultBlockState();
    private static final String[] NUMERALS = {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX"};

    private Rooms() {}

    /** A block from another mod by id, or the fallback if that mod isn't loaded. */
    public static BlockState block(String id, BlockState fallback) {
        return BuiltInRegistries.BLOCK.getOptional(Identifier.parse(id)).map(Block::defaultBlockState).orElse(fallback);
    }

    public static BlockState block(String id, Block fallback) {
        return block(id, fallback.defaultBlockState());
    }

    /** Turns a block to face a direction, if it can. */
    public static BlockState facing(BlockState state, Direction direction) {
        if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING) && direction.getAxis().isHorizontal()) {
            return state.setValue(BlockStateProperties.HORIZONTAL_FACING, direction);
        }
        if (state.hasProperty(BlockStateProperties.FACING)) return state.setValue(BlockStateProperties.FACING, direction);
        return state;
    }

    /** Sets a number property by name (a pile's layers, say), if the block has it and the value fits. */
    public static BlockState with(BlockState state, String name, int value) {
        Property<?> property = state.getBlock().getStateDefinition().getProperty(name);
        if (property instanceof IntegerProperty number && number.getPossibleValues().contains(value)) return state.setValue(number, value);
        return state;
    }

    public static BlockState with(BlockState state, String name, boolean value) {
        Property<?> property = state.getBlock().getStateDefinition().getProperty(name);
        if (property instanceof BooleanProperty flag) return state.setValue(flag, value);
        return state;
    }

    public static ResourceKey<LootTable> loot(String path) {
        return ResourceKey.create(Registries.LOOT_TABLE, EternalBlade.id(path));
    }

    /**
     * The vault: its unbreakable shell, the lining, four pillars, four lights, the chest with the next journal against
     * the back wall, a plaque above it, and last the door. Returns where the door is.
     */
    public static BlockPos vault(Canvas c, VaultKind kind, Palette palette, RandomSource random) {
        BlockState bricks = ModBlocks.MERIDIAN_BRICKS.get().defaultBlockState();
        BlockState stone = ModBlocks.MERIDIAN_STONE.get().defaultBlockState();
        c.room(0, 0, 0, 10, 7, 10, bricks, stone, stone);
        c.room(1, 1, 1, 9, 6, 9, palette.wall(), palette.floor(), palette.ceiling());
        for (int x = 2; x <= 8; x += 6) {
            for (int z = 2; z <= 8; z += 6) {
                c.fill(x, 2, z, x, 5, z, palette.pillar());
            }
        }
        for (int x = 3; x <= 7; x += 4) {
            for (int z = 3; z <= 7; z += 4) {
                if (palette.hanging()) c.set(x, 5, z, with(palette.light(), "hanging", true));
                else c.set(x, 6, z, palette.light());
            }
        }
        c.set(5, 1, 5, palette.accent());
        c.air(5, 2, 1);
        c.air(5, 3, 1);
        container(c, 5, 2, 8, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, c.front), kind.loot(), random);
        plaque(c, 5, 4, 8, palette.sign(), kind);
        door(c, 5, 2, 0, ModBlocks.VAULT_DOORS.get(kind.relic()).get().defaultBlockState());
        return c.pos(5, 2, 0);
    }

    /**
     * The room in front of the vault: x 1 to 9, y 1 to 6, from z -1 out to the front wall at z = -depth - 1. Build it
     * before the vault, whose shell is its back wall.
     */
    public static void antechamber(Canvas c, int depth, BlockState wall, BlockState floor, BlockState ceiling) {
        c.room(1, 1, -depth - 1, 9, 6, 0, wall, floor, ceiling);
    }

    /**
     * A one-block shaft at (5, z) from the antechamber's ceiling up through the host's floor at y = top, walled below
     * the floor, with a ladder on its front side (z - 1, which must be the antechamber's front wall) if one is given,
     * all the way up. (A trapdoor over it should face the same way as the ladder: then, open, it climbs like one.)
     */
    public static void shaft(Canvas c, int z, int top, BlockState wall, @Nullable BlockState ladder) {
        for (int y = 6; y < top; y++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx != 0 || dz != 0) c.set(5 + dx, y, z + dz, wall);
                }
            }
        }
        for (int y = 2; y <= top; y++) c.air(5, y, z);
        if (ladder != null) {
            for (int y = 2; y <= top; y++) c.set(5, y, z, facing(ladder, c.back));
        }
    }

    /**
     * Stairs, three wide (x 4 to 6), from the host's floor at y = top down through the antechamber's front wall at
     * z = front: step i is at y 1 + i, z front - 1 - i, so the top step is level with the floor at z = front - top.
     * Below the floor they get walls and a ceiling; above it they open into the host.
     */
    public static void stairs(Canvas c, int front, int top, BlockState step, BlockState wall, BlockState ceiling) {
        c.fill(4, 2, front, 6, 4, front, AIR);
        for (int i = 0; i < top; i++) {
            int y = 1 + i;
            int z = front - 1 - i;
            for (int x = 3; x <= 7; x++) {
                if (x == 3 || x == 7) {
                    for (int wy = y - 1; wy <= Math.min(y + 4, top); wy++) c.set(x, wy, z, wall);
                    continue;
                }
                c.set(x, y - 1, z, wall);
                c.set(x, y, z, facing(step, c.front));
                for (int ay = y + 1; ay <= y + 3; ay++) c.air(x, ay, z);
                if (y + 4 <= top) c.set(x, y + 4, z, ceiling);
            }
        }
    }

    /** A chest or barrel that gives each player their own roll of the loot table (Lootr takes it over). */
    public static void container(Canvas c, int x, int y, int z, BlockState state, ResourceKey<LootTable> loot, RandomSource random) {
        c.set(x, y, z, state);
        if (c.level.getBlockEntity(c.pos(x, y, z)) instanceof RandomizableContainer container) {
            container.setLootTable(loot, random.nextLong());
        }
    }

    /** The vault's plaque: whose vault it is and which chapter's. Waxed, so nobody can write over it. */
    public static void plaque(Canvas c, int x, int y, int z, Block sign, VaultKind kind) {
        c.set(x, y, z, facing(sign.defaultBlockState(), c.front));
        if (c.level.getBlockEntity(c.pos(x, y, z)) instanceof SignBlockEntity entity) {
            SignText text = entity.getFrontText()
                    .setMessage(0, Component.translatable("vault.eternalblade.plaque"))
                    .setMessage(1, Component.translatable("vault.eternalblade.plaque." + kind.chapter()))
                    .setMessage(2, Component.literal("~ " + NUMERALS[kind.chapter()] + " ~"));
            entity.setText(text, true);
            entity.setWaxed(true);
        }
    }

    /** A door, both halves, opening toward the back. */
    public static void door(Canvas c, int x, int y, int z, BlockState door) {
        BlockState lower = door.setValue(DoorBlock.FACING, c.back).setValue(DoorBlock.HINGE, DoorHingeSide.LEFT)
                .setValue(DoorBlock.OPEN, false).setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER);
        c.set(x, y, z, lower);
        c.set(x, y + 1, z, lower.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
    }

    /** A mob that stays put: it guards the place, and doesn't despawn while nobody's near. */
    public static void guard(ServerLevel level, String id, BlockPos pos) {
        BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.parse(id)).ifPresent(type -> {
            Entity entity = type.spawn(level, pos, EntitySpawnReason.STRUCTURE);
            if (entity instanceof Mob mob) mob.setPersistenceRequired();
        });
    }
}
