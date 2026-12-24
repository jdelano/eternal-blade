package dev.eternalblade.block;

import com.mojang.serialization.MapCodec;
import dev.eternalblade.block.entity.MaelstromHeartBlockEntity;
import dev.eternalblade.halcyon.Maelstrom;
import dev.eternalblade.halcyon.MaelstromCollapse;
import dev.eternalblade.registry.ModItems;
import dev.eternalblade.relic.Relic;
import dev.eternalblade.relic.Relics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The heart of the engine that became Entropy, still turning inside its broken hull over the Maelstrom's eye, with the
 * shattered ring of the engine's hull circling it (drawn by the client's MaelstromHeartRenderer).
 *
 * <p>A player wearing the Stormeye Anchor can tear it out bare-handed: it comes away as the Heart of the Engine, which
 * opens Ilse Marrow's vault below, the ring comes down (see {@link MaelstromCollapse}) and Halcyon's storms die (see
 * {@link Maelstrom#heartTaken}). Anyone else is thrown back.
 */
public class MaelstromHeartBlock extends BaseEntityBlock {
    public static final MapCodec<MaelstromHeartBlock> CODEC = simpleCodec(MaelstromHeartBlock::new);

    public MaelstromHeartBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MaelstromHeartBlockEntity(pos, state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
        if (!Relics.isWearing(player, Relic.STORMEYE_ANCHOR)) {
            // Its storm throws the player back, though not out of the hull.
            Vec3 middle = Vec3.atCenterOf(pos);
            Vec3 away = player.position().subtract(middle).multiply(1, 0, 1);
            away = away.lengthSqr() < 1.0e-4 ? new Vec3(1, 0, 0) : away.normalize();
            player.push(away.x * 0.9, 0.35, away.z * 0.9);
            player.hurtMarked = true;
            server.playSound(null, middle.x, middle.y, middle.z, SoundEvents.WIND_CHARGE_BURST, SoundSource.BLOCKS, 1.5f, 0.6f);
            server.sendParticles(ParticleTypes.GUST, middle.x, middle.y, middle.z, 1, 0.0, 0.0, 0.0, 0.0);
            server.sendParticles(ParticleTypes.ELECTRIC_SPARK, middle.x, middle.y, middle.z, 30, 0.5, 0.5, 0.5, 0.3);
            player.sendOverlayMessage(Component.translatable("message.eternalblade.maelstrom_heart_repels",
                    Component.translatable(Relic.STORMEYE_ANCHOR.item().getDescriptionId())));
            return InteractionResult.SUCCESS;
        }
        server.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        ItemStack heart = new ItemStack(ModItems.ENGINE_HEART.get());
        if (!player.getInventory().add(heart)) player.drop(heart, false);
        player.sendOverlayMessage(Component.translatable("message.eternalblade.maelstrom_heart_taken"));
        MaelstromCollapse.start(server, pos);
        Maelstrom.heartTaken(server);
        if (player instanceof ServerPlayer taker) Maelstrom.hasHeart(taker);
        return InteractionResult.SUCCESS;
    }
}
