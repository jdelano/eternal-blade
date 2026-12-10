package dev.eternalblade.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.eternalblade.block.entity.MaelstromHeartBlockEntity;
import dev.eternalblade.registry.ModBlocks;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Draws the shattered ring of hull circling the Maelstrom's heart: two tilted rings of tumbling hull fragments, the
 * inner one turning one way and the outer the other, gaps where pieces have broken away. They glow like the hull's
 * cracks, so they show through the storm and the dusk.
 */
public class MaelstromHeartRenderer implements BlockEntityRenderer<MaelstromHeartBlockEntity, MaelstromHeartRenderer.State> {
    private static final BlockDisplayContext DISPLAY = BlockDisplayContext.create();
    /** The clock the rings turn by, in ticks; each ring makes a whole number of turns in it, so it never jumps. */
    private static final long PERIOD = 72_000L;

    /** One ring: its radius, how many pieces it has room for, its tilt, its speed (degrees a tick) and its pieces' size. */
    private record Ring(float radius, int pieces, float tilt, float speed, float size) {}

    private static final Ring[] RINGS = {new Ring(13.0f, 56, 18.0f, 0.06f, 1.0f), new Ring(18.5f, 44, -11.0f, -0.035f, 0.7f)};

    public static class State extends BlockEntityRenderState {
        final BlockModelRenderState piece = new BlockModelRenderState();
        float time;
    }

    private final BlockModelResolver models;

    public MaelstromHeartRenderer(BlockEntityRendererProvider.Context context) {
        this.models = context.blockModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(MaelstromHeartBlockEntity heart, State state, float partialTicks, Vec3 cameraPosition,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(heart, state, partialTicks, cameraPosition, breakProgress);
        state.time = (heart.getLevel() == null ? 0 : heart.getLevel().getGameTime() % PERIOD) + partialTicks;
        models.update(state.piece, ModBlocks.MAELSTROM_HULL.get().defaultBlockState(), DISPLAY);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        for (int r = 0; r < RINGS.length; r++) {
            Ring ring = RINGS[r];
            for (int i = 0; i < ring.pieces(); i++) {
                int hash = (i * 73_856_093) ^ (r * 19_349_663);
                if (Math.floorMod(hash, 7) == 0 || Math.floorMod(hash >> 3, 11) == 0) continue; // broken away
                float size = ring.size() * (0.55f + 0.45f * Math.floorMod(hash >> 5, 100) / 100.0f);
                pose.pushPose();
                pose.translate(0.5f, 0.5f, 0.5f);
                pose.mulPose(Axis.ZP.rotationDegrees(ring.tilt()));
                pose.mulPose(Axis.YP.rotationDegrees(state.time * ring.speed() + i * 360.0f / ring.pieces()));
                pose.translate(ring.radius(), 0.25f * (Math.floorMod(hash >> 9, 9) - 4), 0.0f);
                pose.mulPose(Axis.XP.rotationDegrees(state.time * 2.0f + i * 37.0f));
                pose.mulPose(Axis.ZP.rotationDegrees(i * 53.0f));
                pose.scale(size, size, size);
                pose.translate(-0.5f, -0.5f, -0.5f);
                state.piece.submit(pose, collector, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
                pose.popPose();
            }
        }
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 320;
    }

    @Override
    public AABB getRenderBoundingBox(MaelstromHeartBlockEntity heart) {
        return new AABB(heart.getBlockPos()).inflate(24.0);
    }
}
