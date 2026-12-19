package dev.eternalblade.vault;

import dev.eternalblade.block.MeridianHatchBlock;
import dev.eternalblade.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.Half;
import org.jspecify.annotations.Nullable;

/**
 * Ada Vane's bunker, chapter 8's vault, under her workshop on the Moon (John's idea; the workshop is
 * {@code breach.WorkshopBuilder}'s). A {@link MeridianHatchBlock} in the hall's floor beside the cage with her burnt-out
 * Stabilizer stays sealed until someone carrying the Fold Coordinates opens it, or the Breach's reading completes. Below
 * it a ladder in a shaft drops to her shelter: plated walls, her cot, a locker, a radio with its aerial and a note from
 * her; the vault at its end is plated to match her workshop. Everything below the floor is cased in Meridian stone, which
 * nothing breaks, and the floor round the hatch is a frame of Meridian bricks, so the hatch is the only way in. (The
 * hatch lies in the top of its block, so beside an ordinary floor a player could break the block next to it and crawl
 * in underneath.)
 */
final class WorkshopVault {
    private static final int DEPTH = 7;
    /** How far below the hall's floor the vault's floor is: deep enough to stay under the workshop's foundation. */
    private static final int TOP = 16;

    private WorkshopVault() {}

    static @Nullable BlockPos build(VaultKind.Host host) {
        ServerLevel level = host.level();
        RandomSource random = host.random();
        BlockPos spot = host.anchor();
        Direction back = host.facing() != null ? host.facing() : Spots.anyDirection(random);
        int top = Math.min(TOP, spot.getY() - level.getMinY() - 2);
        Canvas c = Canvas.at(level, spot, back, 5, top, -DEPTH);

        BlockState bricks = ModBlocks.MERIDIAN_BRICKS.get().defaultBlockState();
        BlockState stone = ModBlocks.MERIDIAN_STONE.get().defaultBlockState();
        BlockState plating = Rooms.block("stellaris:titanium_plating_block", Blocks.LIGHT_GRAY_CONCRETE);
        BlockState polished = Rooms.block("stellaris:polished_moon_stone", Blocks.POLISHED_ANDESITE);
        BlockState trim = Blocks.LIGHT_BLUE_CONCRETE.defaultBlockState();

        // The shelter: a Meridian shell, its walls plated inside, a runner in Ada's blue down the middle.
        Rooms.antechamber(c, DEPTH, bricks, stone, stone);
        for (int z = -DEPTH; z <= -1; z++) {
            c.fill(2, 2, z, 2, 5, z, plating);
            c.fill(8, 2, z, 8, 5, z, plating);
            if (z > -DEPTH) c.set(5, 2, z, Blocks.LIGHT_BLUE_CARPET.defaultBlockState());
        }
        for (int x = 3; x <= 7; x++) {
            if (x != 5) c.fill(x, 2, -DEPTH, x, 5, -DEPTH, plating);
        }
        BlockState lantern = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
        c.set(4, 5, -2, lantern);
        c.set(6, 5, -5, lantern);
        // Her cot on the left, a locker and a radio on the right, her note over the radio.
        BlockState foot = Blocks.LIGHT_BLUE_BED.defaultBlockState().setValue(BedBlock.FACING, c.front).setValue(BedBlock.PART, BedPart.FOOT);
        c.set(3, 2, -4, foot);
        c.set(3, 2, -5, foot.setValue(BedBlock.PART, BedPart.HEAD));
        c.set(3, 2, -2, Blocks.BARREL.defaultBlockState());
        Rooms.container(c, 7, 2, -6, Rooms.facing(Blocks.BARREL.defaultBlockState(), c.left), Rooms.loot("chests/ada_shelter"), random);
        Rooms.container(c, 7, 3, -6, Rooms.facing(Blocks.BARREL.defaultBlockState(), c.left), Rooms.loot("chests/ada_shelter"), random);
        c.set(7, 2, -3, Blocks.NOTE_BLOCK.defaultBlockState());
        c.set(7, 3, -3, Blocks.LIGHTNING_ROD.defaultBlockState());
        c.set(7, 2, -2, polished);
        note(c, 7, 4, -3);

        // The way down: a ladder in a Meridian shaft under the floor, and the hatch, sealed, flush with the floor.
        Rooms.shaft(c, -DEPTH, top, bricks, Blocks.LADDER.defaultBlockState());
        c.set(5, top, -DEPTH, ModBlocks.MERIDIAN_HATCH.get().defaultBlockState().setValue(TrapDoorBlock.FACING, c.back)
                .setValue(TrapDoorBlock.HALF, Half.TOP).setValue(TrapDoorBlock.OPEN, false).setValue(MeridianHatchBlock.SEALED, true));
        // Its frame, flush with the floor, so nobody can break the floor beside it and crawl in under it.
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx != 0 || dz != 0) c.set(5 + dx, top, -DEPTH + dz, bricks);
            }
        }

        Palette palette = new Palette(plating, polished, Rooms.block("stellaris:iron_plating_block", Blocks.IRON_BLOCK),
                Rooms.block("stellaris:moon_stone_pillar", Blocks.QUARTZ_PILLAR), Blocks.SEA_LANTERN.defaultBlockState(), false, trim,
                Blocks.SPRUCE_WALL_SIGN);
        return Rooms.vault(c, VaultKind.WORKSHOP, palette, random);
    }

    /** Ada's note, on the wall over her radio, facing into the room. Waxed, so nobody can write over it. */
    private static void note(Canvas c, int x, int y, int z) {
        c.set(x, y, z, Rooms.facing(Blocks.SPRUCE_WALL_SIGN.defaultBlockState(), c.left));
        if (c.level.getBlockEntity(c.pos(x, y, z)) instanceof SignBlockEntity sign) {
            SignText text = sign.getFrontText();
            for (int line = 0; line < 4; line++) text = text.setMessage(line, Component.translatable("sign.eternalblade.ada_bunker." + line));
            sign.setText(text, true);
            sign.setWaxed(true);
            c.level.sendBlockUpdated(sign.getBlockPos(), sign.getBlockState(), sign.getBlockState(), Block.UPDATE_CLIENTS);
        }
    }
}
