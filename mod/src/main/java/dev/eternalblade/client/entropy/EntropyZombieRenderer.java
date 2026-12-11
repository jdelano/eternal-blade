package dev.eternalblade.client.entropy;

import dev.eternalblade.entropy.EntropyZombie;
import net.minecraft.client.model.monster.zombie.ZombieModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.resources.Identifier;

/** Drawn with the zombie's own model and arms-out walk, on Entropy's stone-split body. */
public class EntropyZombieRenderer extends HumanoidMobRenderer<EntropyZombie, ZombieRenderState, ZombieModel<ZombieRenderState>> {
    private static final Identifier TEXTURE = EntropyModels.texture("entropy_zombie");

    public EntropyZombieRenderer(EntityRendererProvider.Context context) {
        super(context, new ZombieModel<>(context.bakeLayer(EntropyModels.ZOMBIE)), 0.5F);
        addLayer(new GlowLayer<>(this, EntropyModels.glow("entropy_zombie")));
    }

    @Override
    public ZombieRenderState createRenderState() {
        return new ZombieRenderState();
    }

    @Override
    public void extractRenderState(EntropyZombie entity, ZombieRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.isAggressive = entity.isAggressive();
    }

    @Override
    public Identifier getTextureLocation(ZombieRenderState state) {
        return TEXTURE;
    }
}
