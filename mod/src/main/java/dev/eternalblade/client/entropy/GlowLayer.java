package dev.eternalblade.client.entropy;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.Predicate;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

/** The violet light in a creature's cracks, drawn again over its model at full brightness, as a spider's eyes are. */
final class GlowLayer<S extends EntityRenderState, M extends EntityModel<S>> extends EyesLayer<S, M> {
    private final RenderType renderType;
    /** Whether the light shows: always, unless a creature says otherwise (Entropy's goes out as it comes apart). */
    private final Predicate<S> lit;

    GlowLayer(RenderLayerParent<S, M> parent, Identifier texture) {
        this(parent, texture, state -> true);
    }

    GlowLayer(RenderLayerParent<S, M> parent, Identifier texture, Predicate<S> lit) {
        super(parent);
        this.renderType = RenderTypes.eyes(texture);
        this.lit = lit;
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, S state, float yRot, float xRot) {
        if (lit.test(state)) super.submit(poseStack, collector, lightCoords, state, yRot, xRot);
    }

    @Override
    public RenderType renderType() {
        return renderType;
    }
}
