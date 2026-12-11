package dev.eternalblade.client.entropy;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.eternalblade.entropy.Entropy;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;

public class EntropyRenderer extends MobRenderer<Entropy, EntropyRenderState, EntropyModel> {
    private static final Identifier TEXTURE = EntropyModels.texture("entropy");
    /** Its model is drawn four times over: about eight blocks tall. */
    private static final float SCALE = 4.0F;

    public EntropyRenderer(EntityRendererProvider.Context context) {
        super(context, new EntropyModel(context.bakeLayer(EntropyModels.ENTROPY)), 2.5F);
        addLayer(new GlowLayer<>(this, EntropyModels.glow("entropy")));
    }

    @Override
    public EntropyRenderState createRenderState() {
        return new EntropyRenderState();
    }

    @Override
    public void extractRenderState(Entropy entity, EntropyRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        int slam = entity.getSlam();
        state.slam = slam > 0 ? slam + partialTicks : 0.0F;
    }

    @Override
    protected void scale(EntropyRenderState state, PoseStack poseStack) {
        poseStack.scale(SCALE, SCALE, SCALE);
    }

    /** It doesn't tip over when it dies: it comes apart standing (Entropy.tickDeath). */
    @Override
    protected float getFlipDegrees() {
        return 0.0F;
    }

    /** Its arms and the stones circling it reach well past its hitbox. */
    @Override
    protected AABB getBoundingBoxForCulling(Entropy entity) {
        return super.getBoundingBoxForCulling(entity).inflate(5.0);
    }

    @Override
    public Identifier getTextureLocation(EntropyRenderState state) {
        return TEXTURE;
    }
}
