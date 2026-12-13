package dev.eternalblade.client.fold;

import dev.eternalblade.fold.Finisher;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;
import net.neoforged.neoforge.client.IArmPoseTransformer;

/**
 * The hero's grip in the finishing move, an arm pose of its own (added to HumanoidModel.ArmPose through
 * META-INF/enumextensions.json): both hands on the Blade's hilt, raised high over the head at the top of the leap, swung
 * down hard as they drop, held low in front, driving it into Entropy's chest, and leaned on as they ride it down.
 */
public final class FinisherPoses {
    /** Two-handed, and it poses the other arm too. */
    public static final EnumProxy<HumanoidModel.ArmPose> GRIP = new EnumProxy<>(HumanoidModel.ArmPose.class, true, true,
            (IArmPoseTransformer) FinisherPoses::grip);

    /**
     * Arms raised over the head, driving the Blade in, and leaning on it as they ride Entropy over (the body leans too,
     * so the Blade points down into its chest): radians forward from hanging at the sides.
     */
    private static final float RAISED = -2.9F, DRIVEN = -0.45F, PINNED = -0.17F, DOWN = -0.3F;
    /** How far each arm turns in, so the hands meet on the hilt. */
    private static final float INWARD = 0.32F;

    private FinisherPoses() {}

    private static void grip(HumanoidModel<?> model, HumanoidRenderState state, HumanoidArm arm) {
        Float tick = state.getRenderData(FinisherClient.TICK);
        float t = tick == null ? Finisher.STRIKE : tick;
        float raise;
        if (t < Finisher.HANG) {
            raise = Mth.lerp(Finisher.smooth(Finisher.progress(t, Finisher.LEAP - 4, Finisher.LEAP + 2)), DOWN, RAISED);
        } else if (t < Finisher.STRIKE) {
            float k = Finisher.progress(t, Finisher.HANG, Finisher.STRIKE);
            raise = Mth.lerp(k * k, RAISED, DRIVEN);
        } else {
            raise = Mth.lerp(Finisher.smooth(Finisher.progress(t, Finisher.FALL_START, Finisher.FALL_END)), DRIVEN, PINNED);
        }
        model.rightArm.xRot = raise;
        model.rightArm.yRot = -INWARD;
        model.rightArm.zRot = 0.0F;
        model.leftArm.xRot = raise;
        model.leftArm.yRot = INWARD;
        model.leftArm.zRot = 0.0F;
    }

    /** The pose, once the game has added it to the enum. */
    public static HumanoidModel.ArmPose grip() {
        return GRIP.getValue();
    }
}
