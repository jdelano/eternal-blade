package dev.eternalblade.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.eternalblade.EternalBlade;
import dev.eternalblade.entity.ArcBlade;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

/**
 * Draws an {@link ArcBlade}: its crescent (textures/entity/arc_blade.png, drawn in eternium_art.py) facing the
 * camera, glowing at full brightness and spinning, with two fainter copies trailing the spin.
 */
public class ArcBladeRenderer extends EntityRenderer<ArcBlade, EntityRenderState> {
    private static final Identifier TEXTURE = EternalBlade.id("textures/entity/arc_blade.png");
    private static final RenderType RENDER_TYPE = RenderTypes.entityTranslucentEmissive(TEXTURE);
    /** Blocks across. */
    private static final float SIZE = 1.5F;
    /** Degrees a tick. */
    private static final float SPIN = 45.0F;
    /** The blade, then each trailing copy: how far behind in the spin, and how opaque. */
    private static final float[] LAG = {0.0F, 28.0F, 56.0F};
    private static final int[] ALPHA = {255, 110, 45};

    public ArcBladeRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected int getBlockLightLevel(ArcBlade entity, BlockPos blockPos) {
        return 15;
    }

    @Override
    public void submit(EntityRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.translate(0.0F, state.boundingBoxHeight / 2, 0.0F);
        poseStack.mulPose(camera.orientation);
        float spin = state.ageInTicks * SPIN;
        for (int i = LAG.length - 1; i >= 0; i--) {
            int color = ARGB.color(ALPHA[i], 255, 255, 255);
            poseStack.pushPose();
            poseStack.translate(0.0F, 0.0F, i * 0.01F);
            poseStack.mulPose(Axis.ZP.rotationDegrees(LAG[i] - spin));
            poseStack.scale(SIZE, SIZE, SIZE);
            submitNodeCollector.submitCustomGeometry(poseStack, RENDER_TYPE, (pose, buffer) -> {
                vertex(buffer, pose, state.lightCoords, color, -0.5F, -0.5F, 0, 1);
                vertex(buffer, pose, state.lightCoords, color, 0.5F, -0.5F, 1, 1);
                vertex(buffer, pose, state.lightCoords, color, 0.5F, 0.5F, 1, 0);
                vertex(buffer, pose, state.lightCoords, color, -0.5F, 0.5F, 0, 0);
            });
            poseStack.popPose();
        }
        poseStack.popPose();
        super.submit(state, poseStack, submitNodeCollector, camera);
    }

    private static void vertex(VertexConsumer buffer, PoseStack.Pose pose, int light, int color, float x, float y, int u, int v) {
        buffer.addVertex(pose, x, y, 0.0F)
            .setColor(color)
            .setUv(u, v)
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(light)
            .setNormal(pose, 0.0F, 1.0F, 0.0F);
    }

    @Override
    public EntityRenderState createRenderState() {
        return new EntityRenderState();
    }
}
