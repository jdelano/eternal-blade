package dev.eternalblade.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.eternalblade.EternalBlade;
import dev.eternalblade.breach.BreachRift;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;

/**
 * The Breach's crack: a jagged tear of violet light, three wide and four tall, always turned to whoever looks at it, and
 * through it the Fold: Ada asleep in her stasis cell, still whole and lit (textures/entity/breach/rift.png, drawn in
 * fold_art.py). It breathes a little, and it's lit by its own light.
 */
public class BreachRiftRenderer extends EntityRenderer<BreachRift, EntityRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(EternalBlade.id("breach_rift"), "main");
    private static final Identifier TEXTURE = EternalBlade.id("textures/entity/breach/rift.png");
    private static final RenderType TYPE = RenderTypes.entityTranslucentEmissive(TEXTURE);
    private final ModelPart plane;

    public BreachRiftRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.plane = context.bakeLayer(LAYER);
    }

    /** One flat box, 48 by 64 pixels (three blocks by four), no depth: its front face at u 0, its back at u 48. */
    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("plane", CubeListBuilder.create().texOffs(0, 0).addBox(-24.0F, -64.0F, 0.0F, 48.0F, 64.0F, 0.0F),
                PartPose.ZERO);
        return LayerDefinition.create(mesh, 96, 64);
    }

    @Override
    public void submit(EntityRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        poseStack.pushPose();
        float breathe = 1.0F + 0.03F * Mth.sin(state.ageInTicks * 0.15F);
        float grow = Math.min(1.0F, state.ageInTicks / 15.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - camera.yRot));
        // The model's y runs down: turned over, its foot is at the entity's feet.
        poseStack.scale(-breathe * grow, -breathe * grow, breathe);
        submitNodeCollector.submitModelPart(plane, poseStack, TYPE, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, null);
        poseStack.popPose();
        super.submit(state, poseStack, submitNodeCollector, camera);
    }

    @Override
    public EntityRenderState createRenderState() {
        return new EntityRenderState();
    }
}
