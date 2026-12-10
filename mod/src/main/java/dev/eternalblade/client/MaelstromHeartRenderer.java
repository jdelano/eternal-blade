package dev.eternalblade.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.eternalblade.block.entity.MaelstromHeartBlockEntity;
import dev.eternalblade.halcyon.MaelstromRing;
import dev.eternalblade.registry.ModBlocks;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

/**
 * Draws the shattered ring of hull circling the Maelstrom's heart, where {@link MaelstromRing} puts its pieces. They glow
 * like the hull's cracks, so they show through the storm and the dusk.
 */
public class MaelstromHeartRenderer implements BlockEntityRenderer<MaelstromHeartBlockEntity, MaelstromHeartRenderer.State> {
    private static final BlockDisplayContext DISPLAY = BlockDisplayContext.create();

    public static class State extends BlockEntityRenderState {
        final BlockModelRenderState piece = new BlockModelRenderState();
        float time;
    }

    private final BlockModelResolver models;

    public MaelstromHeartRenderer(BlockEntityRendererProvider.Context context) {
        this.models = context.blockModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(MaelstromHeartBlockEntity heart, State state, float partialTicks, Vec3 cameraPosition,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(heart, state, partialTicks, cameraPosition, breakProgress);
        state.time = MaelstromRing.time(heart.getLevel() == null ? 0 : heart.getLevel().getGameTime(), partialTicks);
        models.update(state.piece, ModBlocks.MAELSTROM_HULL.get().defaultBlockState(), DISPLAY);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        for (int r = 0; r < MaelstromRing.RINGS.size(); r++) {
            for (int i = 0; i < MaelstromRing.RINGS.get(r).pieces(); i++) {
                if (MaelstromRing.broken(r, i)) continue;
                float size = MaelstromRing.size(r, i);
                Vector3f offset = MaelstromRing.offset(r, i, state.time);
                pose.pushPose();
                pose.translate(0.5f + offset.x, 0.5f + offset.y, 0.5f + offset.z);
                pose.mulPose(MaelstromRing.rotation(r, i, state.time));
                pose.scale(size, size, size);
                pose.translate(-0.5f, -0.5f, -0.5f);
                state.piece.submit(pose, collector, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
                pose.popPose();
            }
        }
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 320;
    }

    @Override
    public AABB getRenderBoundingBox(MaelstromHeartBlockEntity heart) {
        return new AABB(heart.getBlockPos()).inflate(24.0);
    }
}
