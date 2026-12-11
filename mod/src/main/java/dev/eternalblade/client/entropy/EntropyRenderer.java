package dev.eternalblade.client.entropy;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.eternalblade.entropy.Entropy;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Entropy, four times over its model's size, and its light: the beam from its chest, the thin line showing where the
 * beam will sweep, and the beam its hand flies out on, each a glowing ribbon turned to face the camera.
 */
public class EntropyRenderer extends MobRenderer<Entropy, EntropyRenderState, EntropyModel> {
    private static final Identifier TEXTURE = EntropyModels.texture("entropy");
    private static final RenderType BEAM = RenderTypes.entityTranslucentEmissive(EntropyModels.texture("beam"), false);
    /** Blocks across: the beam, the line before it, and the hand's beam. */
    private static final float BEAM_WIDTH = 2.2F, SIGHT_WIDTH = 0.2F, TETHER_WIDTH = 0.4F;

    public EntropyRenderer(EntityRendererProvider.Context context) {
        super(context, new EntropyModel(context.bakeLayer(EntropyModels.ENTROPY)), 2.5F);
        addLayer(new GlowLayer<>(this, EntropyModels.glow("entropy")));
        addLayer(new ShieldLayer(this, context));
    }

    @Override
    public EntropyRenderState createRenderState() {
        return new EntropyRenderState();
    }

    @Override
    public void extractRenderState(Entropy entity, EntropyRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.attack = entity.getAttack();
        state.attackTick = state.attack == Entropy.NONE ? 0.0F : entity.getAttackTick() + partialTicks;
        state.time = entity.level().getGameTime() + (double) partialTicks;
        state.thrownStones = entity.getThrownStones();
        state.handOut = entity.isHandOut();
        state.handOffset = entity.getHandOffset(partialTicks);
        state.beamDirection = entity.getBeamDirection(partialTicks);
        state.beamLength = entity.getBeamLength();
        state.shielded = entity.isShielded();
    }

    @Override
    public void submit(EntropyRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        super.submit(state, poseStack, submitNodeCollector, camera);
        Vec3 eye = camera.pos.subtract(state.x, state.y, state.z);
        float beam = state.tickOf(Entropy.BEAM);
        if (beam >= 0.0F && state.beamLength > 0.0F) {
            Vec3 chest = Entropy.modelToOffset(Entropy.CHEST, state.bodyRot);
            Vec3 end = chest.add(state.beamDirection.scale(state.beamLength));
            if (beam < Entropy.BEAM_WINDUP) {
                // The line before it flickers.
                int alpha = 120 + (int) (100 * Math.abs(Mth.sin(state.ageInTicks * 0.9F)));
                ribbon(poseStack, submitNodeCollector, eye, chest, end, SIGHT_WIDTH, alpha);
            } else {
                float swell = Math.min(1.0F, (beam - Entropy.BEAM_WINDUP) / 4.0F);
                float width = BEAM_WIDTH * swell * (1.0F + 0.08F * Mth.sin(state.ageInTicks * 1.3F));
                ribbon(poseStack, submitNodeCollector, eye, chest, end, width, 255);
            }
        }
        if (state.handOut) {
            Vec3 forearm = Entropy.modelToOffset(Entropy.FOREARM, state.bodyRot);
            ribbon(poseStack, submitNodeCollector, eye, forearm, state.handOffset, TETHER_WIDTH, 220);
        }
    }

    /**
     * A flat strip of Entropy's light from {@code a} to {@code b} (from where {@code poseStack} stands), turned to face
     * {@code eye}. The Fold's crystals beam with it too.
     */
    public static void ribbon(PoseStack poseStack, SubmitNodeCollector collector, Vec3 eye, Vec3 a, Vec3 b, float width, int alpha) {
        Vec3 along = b.subtract(a);
        Vec3 side = along.cross(a.add(b).scale(0.5).subtract(eye));
        if (side.lengthSqr() < 1.0E-6) return;
        Vec3 half = side.normalize().scale(width / 2.0F);
        Vec3 normal = half.cross(along).normalize();
        int color = ARGB.color(alpha, 255, 255, 255);
        float length = (float) along.length() / 4.0F;
        collector.submitCustomGeometry(poseStack, BEAM, (pose, buffer) -> {
            vertex(buffer, pose, a.subtract(half), normal, color, 0.0F, 0.0F);
            vertex(buffer, pose, a.add(half), normal, color, 1.0F, 0.0F);
            vertex(buffer, pose, b.add(half), normal, color, 1.0F, length);
            vertex(buffer, pose, b.subtract(half), normal, color, 0.0F, length);
        });
    }

    private static void vertex(VertexConsumer buffer, PoseStack.Pose pose, Vec3 at, Vec3 normal, int color, float u, float v) {
        buffer.addVertex(pose, (float) at.x, (float) at.y, (float) at.z)
            .setColor(color)
            .setUv(u, v)
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(LightCoordsUtil.FULL_BRIGHT)
            .setNormal(pose, (float) normal.x, (float) normal.y, (float) normal.z);
    }

    @Override
    protected void scale(EntropyRenderState state, PoseStack poseStack) {
        poseStack.scale(Entropy.SCALE, Entropy.SCALE, Entropy.SCALE);
    }

    /** It doesn't tip over when it dies: it comes apart standing (Entropy.tickDeath). */
    @Override
    protected float getFlipDegrees() {
        return 0.0F;
    }

    /** Its arms and the stones circling it reach well past its hitbox, and its beam and hand much further. */
    @Override
    protected AABB getBoundingBoxForCulling(Entropy entity) {
        AABB box = super.getBoundingBoxForCulling(entity);
        return entity.getAttack() == Entropy.BEAM || entity.isHandOut() ? box.inflate(Entropy.BEAM_RANGE) : box.inflate(5.0);
    }

    @Override
    public Identifier getTextureLocation(EntropyRenderState state) {
        return TEXTURE;
    }
}
