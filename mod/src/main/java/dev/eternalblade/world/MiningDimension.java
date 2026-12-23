package dev.eternalblade.world;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.block.MiningTeleporterBlock;
import dev.eternalblade.halcyon.Halcyon;
import dev.eternalblade.registry.ModAttachments;
import dev.eternalblade.registry.ModBlocks;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * The mining dimension: solid stone from bedrock to Y 200 under a sun that never moves. The world itself is data
 * (the mod's {@code dimension}, {@code dimension_type} and {@code worldgen/biome} files, written by
 * tools/gen/gen_data.py); this class is the Mining Teleporter's trip there and back.
 *
 * <p>Going in, a player lands on a teleporter at the same X and Z: one already near that spot, or a new one on the
 * surface. Coming back, they land on the teleporter they left by, or at world spawn if it's gone. It doesn't work from
 * Halcyon.
 */
public final class MiningDimension {
    public static final ResourceKey<Level> MINING = ResourceKey.create(Registries.DIMENSION, EternalBlade.id("mining"));
    /** How far from the arrival spot, across, to look for a teleporter that's already there. */
    private static final int SEARCH_RADIUS = 2;

    private MiningDimension() {}

    /** A player used the teleporter at {@code pos} in {@code level}. */
    public static void travel(ServerPlayer player, ServerLevel level, BlockPos pos) {
        if (player.isOnPortalCooldown()) return;
        if (level.dimension() == MINING) {
            goBack(player);
        } else if (Halcyon.is(level)) {
            // The Waygate goes one way, and this would be a way round it: /home works from the mining dimension.
            player.sendOverlayMessage(Component.translatable("message.eternalblade.mining_halcyon"));
        } else {
            ServerLevel mining = level.getServer().getLevel(MINING);
            if (mining == null) {
                player.sendOverlayMessage(Component.translatable("message.eternalblade.mining_missing"));
                return;
            }
            player.setData(ModAttachments.MINING_RETURN, GlobalPos.of(level.dimension(), pos));
            arrive(player, mining, arrivalPad(mining, pos.getX(), pos.getZ()));
        }
    }

    private static void goBack(ServerPlayer player) {
        var server = player.level().getServer();
        if (player.hasData(ModAttachments.MINING_RETURN)) {
            GlobalPos back = player.getData(ModAttachments.MINING_RETURN);
            ServerLevel level = server.getLevel(back.dimension());
            if (level != null && back.dimension() != MINING) {
                level.getChunk(back.pos());
                BlockPos pad = back.pos();
                if (level.getBlockState(pad).getBlock() instanceof MiningTeleporterBlock && roomAbove(level, pad)) {
                    arrive(player, level, pad);
                    return;
                }
                if (roomAbove(level, pad.below())) {
                    arrive(player, level, pad.below());
                    return;
                }
            }
        }
        TeleportTransition spawn = TeleportTransition.createDefault(player, TeleportTransition.DO_NOTHING);
        arrive(player, spawn.newLevel(), BlockPos.containing(spawn.position()).below());
    }

    /** A teleporter in the mining dimension near (x, z) with room to stand on it, or a new one on the surface there. */
    private static BlockPos arrivalPad(ServerLevel mining, int x, int z) {
        BlockPos found = null;
        int best = Integer.MAX_VALUE;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int dx = -SEARCH_RADIUS; dx <= SEARCH_RADIUS; dx++) {
            for (int dz = -SEARCH_RADIUS; dz <= SEARCH_RADIUS; dz++) {
                mining.getChunk(new BlockPos(x + dx, 0, z + dz));
                // From the heightmap's own level down: a pad is too thin to count for it, so the top can be the pad.
                int top = mining.getHeight(Heightmap.Types.MOTION_BLOCKING, x + dx, z + dz);
                for (int y = top; y >= mining.getMinY(); y--) {
                    p.set(x + dx, y, z + dz);
                    if (!(mining.getBlockState(p).getBlock() instanceof MiningTeleporterBlock) || !roomAbove(mining, p)) continue;
                    // Nearest across first, then highest.
                    int score = (dx * dx + dz * dz) * 1000 + (top - y);
                    if (score < best) {
                        best = score;
                        found = p.immutable();
                    }
                }
            }
        }
        if (found != null) return found;
        BlockPos pad = new BlockPos(x, mining.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z), z);
        if (pad.getY() > mining.getMaxY() - 2) pad = new BlockPos(x, mining.getMaxY() - 2, z);
        mining.setBlockAndUpdate(pad, ModBlocks.MINING_TELEPORTER.get().defaultBlockState().setValue(MiningTeleporterBlock.NATURAL, true));
        return pad;
    }

    /** Two blocks a player can stand in, above {@code pos}. */
    private static boolean roomAbove(ServerLevel level, BlockPos pos) {
        return free(level, pos.above()) && free(level, pos.above(2));
    }

    private static boolean free(ServerLevel level, BlockPos pos) {
        var state = level.getBlockState(pos);
        return state.getCollisionShape(level, pos).isEmpty() && state.getFluidState().isEmpty();
    }

    /** Puts the player on top of {@code pad}: on a teleporter's deck, or on top of any other block. */
    private static void arrive(ServerPlayer player, @Nullable ServerLevel level, BlockPos pad) {
        if (level == null) return;
        VoxelShape shape = level.getBlockState(pad).getCollisionShape(level, pad);
        double y = pad.getY() + (shape.isEmpty() ? 1 : shape.max(Direction.Axis.Y));
        player.setDeltaMovement(Vec3.ZERO);
        player.resetFallDistance();
        player.teleportTo(level, pad.getX() + 0.5, y, pad.getZ() + 0.5, Set.of(), player.getYRot(), player.getXRot(), false);
        player.setPortalCooldown(20);
        level.playSound(null, pad.above(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0f, 1.0f);
    }
}
