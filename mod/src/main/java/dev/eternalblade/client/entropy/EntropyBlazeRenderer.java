package dev.eternalblade.client.entropy;

import dev.eternalblade.entropy.EntropyBlaze;
import net.minecraft.client.model.monster.blaze.BlazeModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

/** Drawn with the blaze's own model, so its stone rods circle as a blaze's do. */
public class EntropyBlazeRenderer extends MobRenderer<EntropyBlaze, LivingEntityRenderState, BlazeModel> {
    private static final Identifier TEXTURE = EntropyModels.texture("entropy_blaze");

    public EntropyBlazeRenderer(EntityRendererProvider.Context context) {
        super(context, new BlazeModel(context.bakeLayer(EntropyModels.BLAZE)), 0.5F);
        addLayer(new GlowLayer<>(this, EntropyModels.glow("entropy_blaze")));
    }

    @Override
    public LivingEntityRenderState createRenderState() {
        return new LivingEntityRenderState();
    }

    @Override
    public Identifier getTextureLocation(LivingEntityRenderState state) {
        return TEXTURE;
    }
}
