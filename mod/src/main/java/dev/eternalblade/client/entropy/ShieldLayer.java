package dev.eternalblade.client.entropy;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EnergySwirlLayer;
import net.minecraft.resources.Identifier;

/**
 * Entropy's shield in the Fold, while its crystals are lit: arcs of violet light crawling over a shell just outside its
 * body, as over a charged creeper. The shell is its own model grown a little ({@link EntropyModels#SHIELD}), posed
 * the same way each frame.
 */
final class ShieldLayer extends EnergySwirlLayer<EntropyRenderState, EntropyModel> {
    private static final Identifier TEXTURE = EntropyModels.texture("shield");
    private final EntropyModel model;

    ShieldLayer(RenderLayerParent<EntropyRenderState, EntropyModel> parent, EntityRendererProvider.Context context) {
        super(parent);
        this.model = new EntropyModel(context.bakeLayer(EntropyModels.SHIELD));
    }

    @Override
    protected boolean isPowered(EntropyRenderState state) {
        return state.shielded;
    }

    @Override
    protected float xOffset(float t) {
        return t * 0.01F;
    }

    @Override
    protected Identifier getTextureLocation() {
        return TEXTURE;
    }

    @Override
    protected EntropyModel model() {
        return model;
    }
}
