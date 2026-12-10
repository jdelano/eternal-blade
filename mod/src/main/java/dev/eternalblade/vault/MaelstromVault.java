package dev.eternalblade.vault;

import dev.eternalblade.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CopperBulbBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * Ilse Marrow's vault, under the wreck of the engine at the Maelstrom's eye (see
 * {@link dev.eternalblade.halcyon.Maelstrom}): stairs down from the crater's floor into a hall of tuff and weathered
 * copper, the weather-watcher's materials, lit by copper bulbs, and the vault at its end. In the middle of the hall
 * stands the pedestal for the engine's heart: the vault's door stays shut until the heart is on it.
 */
public final class MaelstromVault {
    private static final int DEPTH = 7;
    private static final int FRONT = -DEPTH - 1;
    private static final int TOP = 14;

    private MaelstromVault() {}

    static @Nullable BlockPos build(VaultKind.Host host) {
        ServerLevel level = host.level();
        RandomSource random = host.random();
        BlockPos spot = host.anchor();
        Direction back = host.facing() != null ? host.facing() : Spots.anyDirection(random);
        int top = Math.min(TOP, spot.getY() - level.getMinY() - 2);
        Canvas c = Canvas.at(level, spot, back, 5, top, FRONT - top + 1);

        BlockState bricks = Blocks.TUFF_BRICKS.defaultBlockState();
        BlockState polished = Blocks.POLISHED_TUFF.defaultBlockState();
        BlockState copper = Blocks.WAXED_WEATHERED_CUT_COPPER.defaultBlockState();
        BlockState oxidized = Blocks.WAXED_OXIDIZED_CUT_COPPER.defaultBlockState();
        BlockState bulb = Blocks.WAXED_COPPER_BULB.defaultBlockState().setValue(CopperBulbBlock.LIT, true);

        // The hall: copper columns down both walls, a lightning rod on each, bulbs between them.
        Rooms.antechamber(c, DEPTH, bricks, polished, bricks);
        for (int z = FRONT + 2; z <= -2; z += 2) {
            for (int x = 1; x <= 9; x += 8) {
                if ((z - FRONT) % 4 == 2) {
                    c.fill(x, 2, z, x, 4, z, copper);
                    c.set(x, 5, z, Blocks.CHISELED_TUFF_BRICKS.defaultBlockState());
                } else {
                    c.set(x, 4, z, bulb);
                }
            }
        }
        for (int z = FRONT + 1; z <= -1; z++) {
            if (random.nextInt(3) == 0) c.set(random.nextBoolean() ? 2 : 8, 2, z, Blocks.WAXED_OXIDIZED_COPPER_GRATE.defaultBlockState());
        }
        c.set(5, 6, -4, Blocks.IRON_CHAIN.defaultBlockState());
        c.set(5, 5, -4, Rooms.with(Blocks.LANTERN.defaultBlockState(), "hanging", true));
        Rooms.stairs(c, FRONT, top, Blocks.TUFF_BRICK_STAIRS.defaultBlockState(), bricks, polished);

        Palette palette = new Palette(copper, polished, oxidized, Blocks.WAXED_OXIDIZED_COPPER.defaultBlockState(), bulb, false,
                Blocks.WAXED_CHISELED_COPPER.defaultBlockState(), Blocks.DARK_OAK_WALL_SIGN);
        BlockPos door = Rooms.vault(c, VaultKind.MAELSTROM, palette, random);
        heart(c);
        return door;
    }

    /**
     * Adds the heart's pedestal and its sign to a vault built before it had them (whose door, its lower half, is at
     * door), unless the hall has something else where the pedestal goes.
     */
    public static void addHeart(ServerLevel level, BlockPos door) {
        BlockState state = level.getBlockState(door);
        if (!state.hasProperty(DoorBlock.FACING)) return;
        Canvas c = Canvas.at(level, door, state.getValue(DoorBlock.FACING), 5, 2, 0);
        if (c.get(5, 2, -4).isAir()) heart(c);
    }

    /**
     * The pedestal the engine's heart goes on, in the middle of the hall under its lantern (the door stays shut until
     * the heart is on it), and a note from Ilse beside the door saying so.
     */
    private static void heart(Canvas c) {
        c.set(5, 2, -4, ModBlocks.HEART_PEDESTAL.get().defaultBlockState());
        c.set(3, 3, -1, Rooms.facing(Blocks.DARK_OAK_WALL_SIGN.defaultBlockState(), c.front));
        if (c.level.getBlockEntity(c.pos(3, 3, -1)) instanceof SignBlockEntity sign) {
            SignText text = sign.getFrontText();
            for (int line = 0; line < 4; line++) text = text.setMessage(line, Component.translatable("sign.eternalblade.heart_pedestal." + line));
            sign.setText(text, true);
            sign.setWaxed(true);
        }
    }
}
