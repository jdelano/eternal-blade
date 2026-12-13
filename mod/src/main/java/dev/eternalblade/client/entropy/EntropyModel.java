package dev.eternalblade.client.entropy;

import dev.eternalblade.entropy.Entropy;
import dev.eternalblade.fold.Finisher;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * Entropy's body: a slow, heavy stride, the great arm swinging with it; the pieces of the broken arm drifting on
 * their beams; the stones circling it. Each attack has its pose:
 * <ul>
 * <li>the slam raises the great arm high, rearing back, and brings it down;</li>
 * <li>the barrage spreads its arms as the stones spin, and lurches as each one flies;</li>
 * <li>the hand twists back to throw, then the hand flies on its beam (EntropyRenderer draws the beam), fingers
 *     first;</li>
 * <li>the beam rears back as the light gathers, then stands square, arms wide, as it pours out;</li>
 * <li>the call throws its head and the great arm up;</li>
 * <li>the shrug hunches in, then flings its arms and head out with the burst;</li>
 * <li>a weapon (one of the nine, each 100,000 of its body) lifts its arms and head through the warning, rising,
 *     then lunges forward as it strikes.</li>
 * </ul>
 * In the finishing move (fold.Finisher), it looks up at the hero, falls with its arms thrown out, and comes apart.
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
    private final ModelPart[] stones = new ModelPart[Entropy.STONES];

    public EntropyModel(ModelPart root) {
        super(root);
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
        this.torso = root.getChild("torso");
        this.head = torso.getChild("head");
        this.leftArm = torso.getChild("left_arm");
        this.rightUpper = torso.getChild("right_upper");
        this.rightFore = torso.getChild("right_fore");
        this.rightHand = root.getChild("right_hand");
        for (int i = 0; i < stones.length; i++) stones[i] = root.getChild("debris" + i);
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
        rightUpper.y += Mth.sin(t * 0.08F) * 0.4F;
        rightFore.y += Mth.sin(t * 0.08F + 1.0F) * 0.6F;
        slam(state.tickOf(Entropy.SLAM));
        barrage(state.tickOf(Entropy.BARRAGE), t);
        reach(state, state.tickOf(Entropy.HAND), t);
        beam(state.tickOf(Entropy.BEAM));
        call(state.tickOf(Entropy.CALL));
        shrug(state.tickOf(Entropy.SHRUG));
        major(state.tickOf(Entropy.MAJOR), t);
        finisher(state);
        float spin = state.tickOf(Entropy.BARRAGE) >= 0.0F ? 4.0F : 1.0F;
        for (int i = 0; i < stones.length; i++) {
            Vec3 at = Entropy.stoneOnModel(i, state.time);
            // In the finishing move the stones shatter as the Blade goes in (Entropy sends the dust).
            stones[i].visible = (state.thrownStones & 1 << i) == 0 && (state.finisher < 0.0F || state.finisher < Finisher.STRIKE);
            stones[i].x = (float) at.x;
            stones[i].y = (float) at.y;
            stones[i].z = (float) at.z;
            stones[i].xRot = t * spin * (i % 2 == 0 ? 0.03F : -0.03F);
            stones[i].yRot = t * spin * 0.02F;
        }
    }

    private void slam(float tick) {
        if (tick < 0.0F) return;
        float arm = slamArm(tick);
        leftArm.xRot += arm;
        // Rears back as the arm rises, and throws its weight forward into the blow.
        torso.xRot += tick < Entropy.SLAM_WINDUP ? arm / RAISED * -0.25F : 0.12F * (1.0F - progress(tick, Entropy.SLAM_WINDUP, Entropy.SLAM_TIME));
    }

    /** The great arm's swing at {@code tick} ticks into the slam: up, a beat held, down hard, then back to rest. */
    private static float slamArm(float tick) {
        int windup = Entropy.SLAM_WINDUP;
        if (tick < windup - 4) return RAISED * smooth(tick / (windup - 4));
        if (tick < windup - 3) return RAISED;
        if (tick < windup) return Mth.lerp(progress(tick, windup - 3, windup), RAISED, STRUCK);
        return Mth.lerp(progress(tick, windup, Entropy.SLAM_TIME), STRUCK, 0.0F);
    }

    private void barrage(float tick, float t) {
        if (tick < 0.0F) return;
        float k = smooth(progress(tick, 0.0F, Entropy.BARRAGE_WINDUP)) * (1.0F - progress(tick, Entropy.BARRAGE_TIME - 6, Entropy.BARRAGE_TIME));
        leftArm.zRot -= 0.5F * k;
        leftArm.xRot -= 0.4F * k;
        rightUpper.zRot += 0.4F * k;
        rightFore.zRot += 0.5F * k;
        torso.xRot -= 0.15F * k;
        head.xRot -= 0.2F * k;
        // A lurch as each stone flies.
        float since = tick - Entropy.BARRAGE_WINDUP;
        if (since >= 0.0F && since < Entropy.STONES * Entropy.BARRAGE_GAP) {
            float beat = (since % Entropy.BARRAGE_GAP) / Entropy.BARRAGE_GAP;
            torso.xRot += 0.08F * (1.0F - beat);
        }
    }

    private void reach(EntropyRenderState state, float tick, float t) {
        if (state.handOut) {
            // Out on its beam, fingers first, its middle where the server holds it.
            Vec3 at = Entropy.offsetToModel(state.handOffset, state.bodyRot);
            Vec3 from = Entropy.FOREARM;
            Vec3 d = at.subtract(from);
            d = d.lengthSqr() < 1.0E-4 ? new Vec3(0.0, 1.0, 0.0) : d.normalize();
            rightHand.xRot = (float) Math.acos(Mth.clamp(d.y, -1.0, 1.0));
            rightHand.yRot = (float) Mth.atan2(d.x, d.z);
            Vec3 pivot = at.subtract(d.scale(Entropy.HAND_MIDDLE.y));
            rightHand.x = (float) pivot.x;
            rightHand.y = (float) pivot.y;
            rightHand.z = (float) pivot.z;
        } else {
            rightHand.y += Mth.sin(t * 0.08F + 2.0F) * 0.8F;
            rightHand.zRot += Mth.sin(t * 0.05F) * 0.1F;
        }
        if (tick < 0.0F) return;
        // Twists back to throw, the hand shaking on its beam, then turns into the throw.
        float k = smooth(progress(tick, 0.0F, Entropy.HAND_WINDUP));
        if (tick < Entropy.HAND_WINDUP) {
            torso.yRot += 0.3F * k;
            if (!state.handOut) rightHand.x += Mth.sin(t * 3.0F) * 0.4F * k;
        } else {
            float out = smooth(progress(tick, Entropy.HAND_WINDUP, Entropy.HAND_WINDUP + 6));
            torso.yRot += Mth.lerp(out, 0.3F, -0.15F);
            rightUpper.xRot -= 0.6F * out;
            rightFore.xRot -= 0.9F * out;
        }
    }

    private void beam(float tick) {
        if (tick < 0.0F) return;
        int gather = Entropy.BEAM_WINDUP - Entropy.BEAM_SIGHT;
        if (tick < Entropy.BEAM_WINDUP) {
            // Rears back as the light gathers, then stands square to aim: the beam leaves its chest where it rests.
            float k = smooth(progress(tick, 0.0F, gather)) * (1.0F - smooth(progress(tick, gather, Entropy.BEAM_WINDUP)));
            torso.xRot -= 0.3F * k;
            head.xRot -= 0.4F * k;
            leftArm.zRot -= 0.3F * k;
            return;
        }
        float k = 1.0F - progress(tick, Entropy.BEAM_TIME - 6, Entropy.BEAM_TIME);
        torso.resetPose();
        leftArm.zRot -= 0.6F * k;
        rightUpper.zRot += 0.5F * k;
        rightFore.zRot += 0.6F * k;
        head.xRot -= 0.25F * k;
    }

    private void call(float tick) {
        if (tick < 0.0F) return;
        float k = smooth(progress(tick, 0.0F, Entropy.CALL_WINDUP)) * (1.0F - smooth(progress(tick, Entropy.CALL_WINDUP + 8, Entropy.CALL_TIME)));
        leftArm.xRot += RAISED * 0.75F * k;
        leftArm.zRot -= 0.3F * k;
        rightUpper.xRot -= 1.2F * k;
        rightFore.xRot -= 1.6F * k;
        torso.xRot -= 0.35F * k;
        head.xRot -= 0.7F * k;
    }

    private void shrug(float tick) {
        if (tick < 0.0F) return;
        if (tick < Entropy.SHRUG_WINDUP) {
            float k = smooth(progress(tick, 0.0F, Entropy.SHRUG_WINDUP));
            torso.xRot += 0.3F * k;
            head.xRot += 0.3F * k;
            leftArm.zRot += 0.3F * k;
            rightUpper.zRot -= 0.3F * k;
            return;
        }
        float k = 1.0F - smooth(progress(tick, Entropy.SHRUG_WINDUP + 4, Entropy.SHRUG_TIME));
        torso.xRot -= 0.2F * k;
        head.xRot -= 0.5F * k;
        leftArm.zRot -= 0.9F * k;
        rightUpper.zRot += 0.8F * k;
        rightFore.zRot += 0.6F * k;
    }

    private void major(float tick, float t) {
        if (tick < 0.0F) return;
        if (tick < Entropy.MAJOR_WARNING) {
            // Rises through the warning, shaking with what's coming.
            float k = smooth(progress(tick, 0.0F, Entropy.MAJOR_WARNING * 0.6F));
            float shake = Mth.sin(t * 2.5F) * 0.03F * progress(tick, 0.0F, Entropy.MAJOR_WARNING);
            leftArm.xRot += RAISED * 0.6F * k;
            leftArm.zRot -= 0.5F * k + shake;
            rightUpper.xRot -= 1.4F * k;
            rightUpper.zRot += 0.4F * k;
            rightFore.xRot -= 1.2F * k;
            torso.xRot -= 0.3F * k + shake;
            head.xRot -= 0.8F * k;
            return;
        }
        // Lunges forward as it strikes, and settles.
        float k = 1.0F - smooth(progress(tick, Entropy.MAJOR_WARNING + 4, Entropy.MAJOR_TIME));
        leftArm.xRot += STRUCK * k;
        rightUpper.xRot -= 0.8F * k;
        torso.xRot += 0.2F * k;
        head.xRot += 0.15F * k;
    }

    /**
     * The finishing move (fold.Finisher; EntropyRenderer topples the whole body): it looks up at the hero over its head
     * and raises its arms against them; jolts back as the Blade goes in; throws its arms out as it goes over, and lies
     * with them spread flat on the floor; then comes apart, each piece drifting up off it, turning and shrinking.
     */
    private void finisher(EntropyRenderState state) {
        float t = state.finisher;
        if (t < 0.0F) return;
        float up = smooth(progress(t, 0.0F, Finisher.LEAP));
        // Its arms go out to the sides, not forward, so its chest stays open to the Blade and the camera.
        if (t < Finisher.STRIKE) {
            head.xRot -= 0.7F * up;
            torso.xRot -= 0.15F * up;
            leftArm.zRot -= 0.7F * up;
            leftArm.xRot -= 0.2F * up;
            rightUpper.zRot += 0.6F * up;
            rightFore.zRot += 0.7F * up;
        } else {
            // Flung out by the blow, the arms trail up as it goes over backwards (forward, on its back, is up), then
            // slam down flat to the sides as it lands, and lie spread on the floor.
            float jolt = 1.0F - smooth(progress(t, Finisher.STRIKE, Finisher.STRIKE + 8));
            float spread = smooth(progress(t, Finisher.STRIKE, Finisher.FALL_END));
            float trail = smooth(progress(t, Finisher.FALL_START, Finisher.FALL_START + 8)) * (1.0F - smooth(progress(t, Finisher.FALL_END - 2, Finisher.FALL_END + 3)));
            head.xRot -= 0.7F * (1.0F - spread) + 0.5F * jolt;
            torso.xRot -= 0.15F * (1.0F - spread) + 0.3F * jolt;
            leftArm.zRot -= Mth.lerp(spread, 0.7F, 1.35F);
            leftArm.xRot -= 0.2F * (1.0F - spread) + 0.7F * trail;
            rightUpper.zRot += Mth.lerp(spread, 0.6F, 1.2F);
            rightFore.zRot += Mth.lerp(spread, 0.7F, 1.3F);
            rightUpper.xRot -= 0.6F * trail;
        }
        float d = state.dissolve;
        if (d <= 0.0F) return;
        // Lying on its back, its front (-z on the model) faces up: the pieces drift that way, and apart, turning.
        float k = d * d;
        ModelPart[] pieces = {torso, head, leftArm, rightUpper, rightFore, rightLeg, leftLeg, rightHand};
        for (int i = 0; i < pieces.length; i++) {
            ModelPart piece = pieces[i];
            float seed = (i + 1) * 0.37F;
            piece.x += Mth.sin(seed * 5.1F) * 5.0F * k;
            piece.y += Mth.cos(seed * 2.3F) * 3.0F * k;
            piece.z -= (5.0F + i % 3 * 3.0F) * k;
            piece.xRot += Mth.sin(seed * 7.0F) * 1.2F * k;
            piece.zRot += Mth.cos(seed * 4.0F) * 1.2F * k;
            // Crumbling smaller as it goes, and fading (EntropyRenderer).
            float size = 1.0F - 0.85F * smooth(progress(d, 0.3F, 1.0F));
            piece.xScale *= size;
            piece.yScale *= size;
            piece.zScale *= size;
        }
    }

    private static float progress(float tick, float from, float to) {
        return Mth.clamp((tick - from) / (to - from), 0.0F, 1.0F);
    }

    private static float smooth(float k) {
        return k * k * (3.0F - 2.0F * k);
    }
}
