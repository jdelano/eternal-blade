package dev.eternalblade.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.eternalblade.forge.ForgeStructure;
import dev.eternalblade.forge.RelicMountBlockEntity;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Draws a mounted Relic on its mount's face, filling the recess, the way an item frame shows its item. On a whole Forge
 * the Relics glow; otherwise they take the light in front of the mount.
 */
public class RelicMountRenderer implements BlockEntityRenderer<RelicMountBlockEntity, RelicMountRenderer.State> {
    public static class State extends BlockEntityRenderState {
        final ItemStackRenderState relic = new ItemStackRenderState();
        Direction facing = Direction.NORTH;
        boolean glow;
        int frontLight;
    }

    private final ItemModelResolver items;

    public RelicMountRenderer(BlockEntityRendererProvider.Context context) {
        this.items = context.itemModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(RelicMountBlockEntity mount, State state, float partialTicks, Vec3 cameraPosition,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(mount, state, partialTicks, cameraPosition, breakProgress);
        BlockState block = mount.getBlockState();
        state.facing = block.getValue(ForgeStructure.FACING);
        state.glow = block.getValue(ForgeStructure.FORMED);
        items.updateForTopItem(state.relic, mount.relic(), ItemDisplayContext.FIXED, mount.getLevel(), null,
                (int) mount.getBlockPos().asLong());
        state.frontLight = mount.getLevel() == null ? state.lightCoords
                : LevelRenderer.getLightCoords(mount.getLevel(), mount.getBlockPos().relative(state.facing));
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.relic.isEmpty()) return;
        Direction facing = state.facing;
        pose.pushPose();
        pose.translate(0.5f + facing.getStepX() * 0.53125f, 0.5f, 0.5f + facing.getStepZ() * 0.53125f);
        pose.mulPose(Axis.YP.rotationDegrees(180.0f - facing.toYRot()));
        pose.scale(0.5f, 0.5f, 0.5f);
        state.relic.submit(pose, collector, state.glow ? LightCoordsUtil.FULL_BRIGHT : state.frontLight, OverlayTexture.NO_OVERLAY, 0);
        pose.popPose();
    }
}
