package dev.eternalblade.client.fold;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.fold.Ada;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;

/** Ada Vane: her own skin on the slim player model, her eyes closed until she wakes. */
public class AdaRenderer extends HumanoidMobRenderer<Ada, AvatarRenderState, AdaModel> {
    private static final Identifier AWAKE = EternalBlade.id("textures/entity/ada/ada.png");
    private static final Identifier EYES_CLOSED = EternalBlade.id("textures/entity/ada/ada_asleep.png");

    public AdaRenderer(EntityRendererProvider.Context context) {
        super(context, new AdaModel(context.bakeLayer(ModelLayers.PLAYER_SLIM)), 0.5F);
    }

    @Override
    public AvatarRenderState createRenderState() {
        return new AdaRenderState();
    }

    @Override
    public void extractRenderState(Ada entity, AvatarRenderState avatar, float partialTicks) {
        super.extractRenderState(entity, avatar, partialTicks);
        if (!(avatar instanceof AdaRenderState state)) return;
        state.asleep = entity.phase() == Ada.ASLEEP;
        state.eyesClosed = entity.eyesClosed();
        if (state.asleep) {
            // Time stands still in the cell: no breath, no sway.
            state.ageInTicks = 0.0F;
            state.walkAnimationPos = 0.0F;
            state.walkAnimationSpeed = 0.0F;
        }
    }

    @Override
    public Identifier getTextureLocation(AvatarRenderState state) {
        return state instanceof AdaRenderState ada && ada.eyesClosed ? EYES_CLOSED : AWAKE;
    }
}
