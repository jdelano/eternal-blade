package dev.eternalblade.client.entropy;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.eternalblade.client.fold.FinisherClient;
import dev.eternalblade.entropy.Entropy;
import dev.eternalblade.fold.Finisher;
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
import org.jspecify.annotations.Nullable;

/**
 * Entropy, four times over its model's size, and its light: the beam from its chest, the thin line showing where the
 * beam will sweep, and the beam its hand flies out on, each a glowing ribbon turned to face the camera. In the finishing
 * move (fold.Finisher) it staggers, topples backwards about its heels, and comes apart, fading.
 */
public class EntropyRenderer extends MobRenderer<Entropy, EntropyRenderState, EntropyModel> {
    private static final Identifier TEXTURE = EntropyModels.texture("entropy");
    private static final RenderType BEAM = RenderTypes.entityTranslucentEmissive(EntropyModels.texture("beam"), false);
    /** Blocks across: the beam, the line before it, and the hand's beam. */
    private static final float BEAM_WIDTH = 2.2F, SIGHT_WIDTH = 0.2F, TETHER_WIDTH = 0.4F;

    public EntropyRenderer(EntityRendererProvider.Context context) {
        super(context, new EntropyModel(context.bakeLayer(EntropyModels.ENTROPY)), 2.5F);
        // The light in its cracks goes out halfway through coming apart in the finishing move.
        addLayer(new GlowLayer<>(this, EntropyModels.glow("entropy"), state -> state.dissolve < 0.5F));
        addLayer(new ShieldLayer(this, context));
    }

    @Override
    public EntropyRenderState createRenderState() {
        return new EntropyRenderState();
    }

    @Override
    public void extractRenderState(Entropy entity, EntropyRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        // It punches a tower as it throws the hand at a player.
        state.attack = entity.getAttack() == Entropy.PUNCH ? Entropy.HAND : entity.getAttack();
        state.attackTick = state.attack == Entropy.NONE ? 0.0F : entity.getAttackTick() + partialTicks;
        state.time = entity.level().getGameTime() + (double) partialTicks;
        state.thrownStones = entity.getThrownStones();
        state.handOut = entity.isHandOut();
        state.handOffset = entity.getHandOffset(partialTicks);
        state.beamDirection = entity.getBeamDirection(partialTicks);
        state.beamLength = entity.getBeamLength();
        state.beamRun = entity.getBeamRun();
        state.shielded = entity.isShielded();
        state.finisher = FinisherClient.entropyTick(entity.getId(), partialTicks);
        if (state.finisher >= 0.0F) {
            // Falling to the finishing move: turned to the hero, not tinted red with dying, and coming apart at the end.
            state.bodyRot = FinisherClient.entropyYaw();
            state.yRot = 0.0F;
            state.xRot = 0.0F;
            state.deathTime = 0.0F;
            state.hasRedOverlay = false;
            state.walkAnimationSpeed = 0.0F;
            state.dissolve = Finisher.dissolve(state.finisher);
        } else {
            state.dissolve = 0.0F;
        }
    }

    /** In the finishing move, it topples backwards about its heels (Finisher.fallDegrees), shaking as it staggers. */
    @Override
    protected void setupRotations(EntropyRenderState state, PoseStack poseStack, float bodyRot, float scale) {
        super.setupRotations(state, poseStack, bodyRot, scale);
        float t = state.finisher;
        if (t < 0.0F) return;
        if (t < Finisher.STRIKE) poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.sin(t * 1.7F) * 1.5F));
        // Here, ahead of it is -z: it goes over backwards towards +z, about a pivot behind its feet.
        float pivot = (float) Finisher.PIVOT_BACK;
        poseStack.translate(0.0F, 0.0F, pivot);
        poseStack.mulPose(Axis.XP.rotationDegrees(Finisher.fallDegrees(t)));
        poseStack.translate(0.0F, 0.0F, -pivot);
    }

    /** Fading as it comes apart: drawn translucent once it starts to. */
    @Override
    protected @Nullable RenderType getRenderType(EntropyRenderState state, boolean isBodyVisible, boolean forceTransparent, boolean appearGlowing) {
        if (state.dissolve > 0.0F && isBodyVisible) return RenderTypes.entityTranslucent(TEXTURE);
        return super.getRenderType(state, isBodyVisible, forceTransparent, appearGlowing);
    }

    @Override
    protected int getModelTint(EntropyRenderState state) {
        if (state.dissolve <= 0.0F) return -1;
        float fade = Finisher.smooth(Finisher.progress(state.dissolve, 0.25F, 1.0F));
        return ARGB.color(Math.round(255 * (1.0F - fade)), 255, 255, 255);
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
                beam(state, poseStack, submitNodeCollector, eye, chest, end, SIGHT_WIDTH, alpha);
            } else {
                float swell = Math.min(1.0F, (beam - Entropy.BEAM_WINDUP) / 4.0F);
                float width = BEAM_WIDTH * swell * (1.0F + 0.08F * Mth.sin(state.ageInTicks * 1.3F));
                beam(state, poseStack, submitNodeCollector, eye, chest, end, width, 255);
            }
        }
        if (state.handOut) {
            Vec3 forearm = Entropy.modelToOffset(Entropy.FOREARM, state.bodyRot);
            ribbon(poseStack, submitNodeCollector, eye, forearm, state.handOffset, TETHER_WIDTH, 220);
        }
    }

    /** The beam, or the line before it: from its chest to where a block stops it, and on along the floor if it's that. */
    private static void beam(EntropyRenderState state, PoseStack poseStack, SubmitNodeCollector collector, Vec3 eye, Vec3 chest, Vec3 end,
                             float width, int alpha) {
        ribbon(poseStack, collector, eye, chest, end, width, alpha);
        Vec3 on = state.beamDirection.multiply(1.0, 0.0, 1.0);
        if (state.beamRun <= 0.0F || on.lengthSqr() < 1.0E-6) return;
        Vec3 from = end.add(0.0, Entropy.BEAM_RUN_HEIGHT, 0.0);
        ribbon(poseStack, collector, eye, from, from.add(on.normalize().scale(state.beamRun)), width, alpha);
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
        if (FinisherClient.entropyTick(entity.getId(), 0.0F) >= 0.0F) return box.inflate(10.0); // lying full length on the floor
        return entity.getAttack() == Entropy.BEAM || entity.isHandOut() ? box.inflate(Entropy.BEAM_RANGE) : box.inflate(5.0);
    }

    @Override
    public Identifier getTextureLocation(EntropyRenderState state) {
        return TEXTURE;
    }
}
