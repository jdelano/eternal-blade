package dev.eternalblade.client.fold;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;

/**
 * Ada on the slim player model. Asleep, she's held still mid-breath: head bowed a little, arms a little out from her
 * sides, nothing swaying.
 */
public class AdaModel extends PlayerModel {
    public AdaModel(ModelPart root) {
        super(root, true);
    }

    @Override
    public void setupAnim(AvatarRenderState state) {
        super.setupAnim(state);
        if (!(state instanceof AdaRenderState ada) || !ada.asleep) return;
        head.xRot = 0.32F;
        head.yRot = 0.0F;
        head.zRot = 0.04F;
        body.xRot = 0.0F;
        rightArm.xRot = 0.08F;
        rightArm.yRot = 0.0F;
        rightArm.zRot = 0.2F;
        leftArm.xRot = -0.05F;
        leftArm.yRot = 0.0F;
        leftArm.zRot = -0.24F;
        rightLeg.xRot = 0.06F;
        rightLeg.zRot = 0.03F;
        leftLeg.xRot = -0.04F;
        leftLeg.zRot = -0.03F;
    }
}
