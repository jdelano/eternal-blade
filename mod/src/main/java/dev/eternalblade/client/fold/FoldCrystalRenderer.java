package dev.eternalblade.client.fold;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.eternalblade.EternalBlade;
import dev.eternalblade.client.entropy.EntropyRenderer;
import dev.eternalblade.entropy.Entropy;
import dev.eternalblade.fold.FoldCrystal;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.crystal.EndCrystalModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EndCrystalRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EndCrystalRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * A crystal of the Fold, on the end crystal's model (glass in glass round a core, turning on two axes) with its own
 * textures: violet and glowing, a beam into Entropy's chest, while it's lit; dark grey and barely turning once it's out.
 */
public class FoldCrystalRenderer extends EntityRenderer<FoldCrystal, FoldCrystalRenderer.State> {
    private static final Identifier LIT = EternalBlade.id("textures/entity/fold/crystal.png");
    private static final Identifier DARK = EternalBlade.id("textures/entity/fold/crystal_dark.png");
    private static final float BEAM_WIDTH = 0.5F;
    private final EndCrystalModel model;

    public static class State extends EndCrystalRenderState {
        boolean lit;
        /** Where Entropy's chest is, from the crystal, while it beams into it. */
        @Nullable Vec3 beamTo;
        /** How far it rattles as its tower shakes, in blocks, and where in the rattle it is. */
        float rattle, rattling;
    }

    public FoldCrystalRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
        this.model = new EndCrystalModel(context.bakeLayer(ModelLayers.END_CRYSTAL));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(FoldCrystal entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        // The model turns and bobs by its age: a lit crystal's spin runs at full speed, a dark one's at a crawl.
        state.ageInTicks = Mth.lerp(partialTicks, entity.spinO, entity.spin);
        state.showsBottom = false;
        state.lit = entity.isLit();
        state.rattling = Math.max(0.0F, entity.shake - partialTicks);
        state.rattle = 0.4F * state.rattling / FoldCrystal.SHAKE_TIME;
        Entity target = entity.beamTarget();
        if (target instanceof Entropy entropy) {
            Vec3 chest = entropy.getPosition(partialTicks)
                    .add(Entropy.modelToOffset(Entropy.CHEST, Mth.rotLerp(partialTicks, entropy.yBodyRotO, entropy.yBodyRot)));
            state.beamTo = chest.subtract(entity.getPosition(partialTicks));
        } else {
            state.beamTo = null;
        }
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.translate(Mth.sin(state.rattling * 2.9F) * state.rattle, 0.0F, Mth.cos(state.rattling * 2.3F) * state.rattle);
        poseStack.scale(2.0F, 2.0F, 2.0F);
        poseStack.translate(0.0F, -0.5F, 0.0F);
        collector.submitModel(model, state, poseStack, state.lit ? LIT : DARK, state.lit ? LightCoordsUtil.FULL_BRIGHT : state.lightCoords,
                OverlayTexture.NO_OVERLAY, state.outlineColor, null);
        poseStack.popPose();
        if (state.beamTo != null) {
            // From the middle of the glass, which bobs as EndCrystalModel bobs it.
            Vec3 from = new Vec3(0.0, 2.0 + EndCrystalRenderer.getY(state.ageInTicks), 0.0);
            Vec3 eye = camera.pos.subtract(state.x, state.y, state.z);
            float width = BEAM_WIDTH * (1.0F + 0.15F * Mth.sin(state.ageInTicks * 0.6F));
            EntropyRenderer.ribbon(poseStack, collector, eye, from, state.beamTo, width, 200);
        }
        super.submit(state, poseStack, collector, camera);
    }

    /** Its beam reaches across the arena, so it's drawn while lit even with the crystal out of sight. */
    @Override
    public boolean shouldRender(FoldCrystal entity, Frustum culler, double camX, double camY, double camZ) {
        return super.shouldRender(entity, culler, camX, camY, camZ) || entity.isLit();
    }
}
