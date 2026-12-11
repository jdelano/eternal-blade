package dev.eternalblade.client.entropy;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.eternalblade.entropy.Entropy;
import dev.eternalblade.entropy.EntropyStone;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;

/** One of Entropy's thrown stones, tumbling: the same stone that circled it, at the same size. */
public class EntropyStoneRenderer extends EntityRenderer<EntropyStone, EntityRenderState> {
    private static final RenderType BASE = RenderTypes.entityCutout(EntropyModels.texture("entropy_stone"));
    private static final RenderType GLOW = RenderTypes.eyes(EntropyModels.glow("entropy_stone"));
    private final ModelPart stone;

    public EntropyStoneRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.stone = context.bakeLayer(EntropyModels.STONE);
    }

    @Override
    public void submit(EntityRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.translate(0.0F, state.boundingBoxHeight / 2, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(state.ageInTicks * 17.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(state.ageInTicks * 23.0F));
        poseStack.scale(Entropy.SCALE, Entropy.SCALE, Entropy.SCALE);
        submitNodeCollector.submitModelPart(stone, poseStack, BASE, state.lightCoords, OverlayTexture.NO_OVERLAY, null);
        submitNodeCollector.submitModelPart(stone, poseStack, GLOW, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, null);
        poseStack.popPose();
        super.submit(state, poseStack, submitNodeCollector, camera);
    }

    @Override
    public EntityRenderState createRenderState() {
        return new EntityRenderState();
    }
}
