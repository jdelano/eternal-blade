package dev.eternalblade.client.entropy;

import dev.eternalblade.entropy.Entropy;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * Entropy's body: a slow, heavy stride, the great arm swinging with it; the pieces of the broken arm drifting on
 * their beams; the stones circling it. The slam raises the great arm high, rearing back, and brings it down.
 */
public class EntropyModel extends EntityModel<EntropyRenderState> {
    /** Radians the great arm rises for the slam, and where it stops when it hits. */
    private static final float RAISED = -2.8F, STRUCK = -0.7F;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;
    private final ModelPart torso;
    private final ModelPart head;
    private final ModelPart leftArm;
    private final ModelPart rightUpper;
    private final ModelPart rightFore;
    private final ModelPart rightHand;
    private final ModelPart[] debris = new ModelPart[6];
    private final float[] debrisY = new float[6];
    private final float[] debrisRadius = new float[6];

    public EntropyModel(ModelPart root) {
        super(root);
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
        this.torso = root.getChild("torso");
        this.head = torso.getChild("head");
        this.leftArm = torso.getChild("left_arm");
        this.rightUpper = torso.getChild("right_upper");
        this.rightFore = torso.getChild("right_fore");
        this.rightHand = torso.getChild("right_hand");
        for (int i = 0; i < debris.length; i++) {
            debris[i] = root.getChild("debris" + i);
            debrisY[i] = debris[i].y;
            debrisRadius[i] = Mth.sqrt(debris[i].x * debris[i].x + debris[i].z * debris[i].z);
        }
    }

    @Override
    public void setupAnim(EntropyRenderState state) {
        super.setupAnim(state);
        float t = state.ageInTicks;
        float walk = state.walkAnimationPos * 0.5F, stride = Math.min(1.0F, state.walkAnimationSpeed);
        rightLeg.xRot = Mth.cos(walk) * 0.7F * stride;
        leftLeg.xRot = Mth.cos(walk + Mth.PI) * 0.7F * stride;
        torso.yRot += Mth.cos(walk) * 0.08F * stride;
        torso.xRot += Mth.sin(t * 0.05F) * 0.02F;
        head.yRot = Mth.clamp(state.yRot, -50.0F, 50.0F) * Mth.DEG_TO_RAD;
        head.xRot = state.xRot * Mth.DEG_TO_RAD * 0.6F;
        leftArm.xRot += Mth.cos(walk + Mth.PI) * 0.25F * stride;
        if (state.slam > 0.0F) {
            float arm = slamArm(state.slam);
            leftArm.xRot += arm;
            // Rears back as the arm rises, and throws its weight forward into the blow.
            torso.xRot += state.slam < Entropy.SLAM_WINDUP ? arm / RAISED * -0.25F : 0.12F * (1.0F - progress(state.slam, Entropy.SLAM_WINDUP, Entropy.SLAM_TIME));
        }
        rightUpper.y += Mth.sin(t * 0.08F) * 0.4F;
        rightFore.y += Mth.sin(t * 0.08F + 1.0F) * 0.6F;
        rightHand.y += Mth.sin(t * 0.08F + 2.0F) * 0.8F;
        rightHand.zRot += Mth.sin(t * 0.05F) * 0.1F;
        for (int i = 0; i < debris.length; i++) {
            float angle = t * 0.015F + i * Mth.PI / 3.0F;
            debris[i].x = Mth.cos(angle) * debrisRadius[i];
            debris[i].z = Mth.sin(angle) * debrisRadius[i];
            debris[i].y = debrisY[i] + Mth.sin(t * 0.07F + i) * 1.5F;
            debris[i].xRot = t * (i % 2 == 0 ? 0.03F : -0.03F);
            debris[i].yRot = t * 0.02F;
        }
    }

    /** The great arm's swing at {@code tick} ticks into the slam: up, a beat held, down hard, then back to rest. */
    private static float slamArm(float tick) {
        int windup = Entropy.SLAM_WINDUP;
        if (tick < windup - 4) {
            float k = tick / (windup - 4);
            return RAISED * k * k * (3.0F - 2.0F * k);
        }
        if (tick < windup - 3) return RAISED;
        if (tick < windup) return Mth.lerp(progress(tick, windup - 3, windup), RAISED, STRUCK);
        return Mth.lerp(progress(tick, windup, Entropy.SLAM_TIME), STRUCK, 0.0F);
    }

    private static float progress(float tick, float from, float to) {
        return Mth.clamp((tick - from) / (to - from), 0.0F, 1.0F);
    }
}
