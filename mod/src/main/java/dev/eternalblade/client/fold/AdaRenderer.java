package dev.eternalblade.client.fold;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.fold.Ada;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.Identifier;

/** Ada Vane: her own model and texture ({@link AdaModel}), her eyes closed until she wakes. */
public class AdaRenderer extends HumanoidMobRenderer<Ada, AdaRenderState, AdaModel> {
    private static final Identifier AWAKE = EternalBlade.id("textures/entity/ada/ada.png");
    private static final Identifier EYES_CLOSED = EternalBlade.id("textures/entity/ada/ada_asleep.png");

    public AdaRenderer(EntityRendererProvider.Context context) {
        super(context, new AdaModel(context.bakeLayer(AdaModel.LAYER)), 0.5F);
    }

    @Override
    public AdaRenderState createRenderState() {
        return new AdaRenderState();
    }

    @Override
    public void extractRenderState(Ada entity, AdaRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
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
    public Identifier getTextureLocation(AdaRenderState state) {
        return state.eyesClosed ? EYES_CLOSED : AWAKE;
    }
}
