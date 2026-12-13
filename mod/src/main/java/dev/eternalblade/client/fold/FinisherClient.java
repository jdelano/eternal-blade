package dev.eternalblade.client.fold;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.fold.Finisher;
import dev.eternalblade.fold.Fold;
import dev.eternalblade.fold.FoldArena;
import dev.eternalblade.fold.FoldNet;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.renderstate.AvatarRenderStateModifier;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import org.jspecify.annotations.Nullable;

/**
 * The finishing move on players' games (fold.Finisher holds the timing and the hero's path, the same on the server):
 * a camera of its own sweeps round the scene while the HUD makes way for letterbox bars and the controls do nothing;
 * the hero is drawn along their leap with both hands on the Blade (FinisherPoses), wherever the server has them that
 * tick; Entropy's renderer asks {@link #entropyTick} how far it is through its fall.
 *
 * <p>The camera: a wide shot from the side as the hero leaps; looking up at them over Entropy's head; close in on its
 * chest as the Blade goes in, shaking with the blow; wide as it topples and hits the floor; then circling slowly round
 * it as it comes apart, to end behind the hero. It keeps to whichever side of Entropy has more of the arena.
 */
@EventBusSubscriber(modid = EternalBlade.MODID, value = Dist.CLIENT)
public final class FinisherClient {
    /** How far through the move the hero is, for their grip (FinisherPoses). */
    public static final ContextKey<Float> TICK = new ContextKey<>(EternalBlade.id("finisher_tick"));
    /** Ticks the letterbox bars take to slide in, and out at the end. */
    private static final int BARS_IN = 8;
    /** Ticks of blending from one shot to the next. */
    private static final float BLEND = 6.0F;

    private static @Nullable Scene scene;

    private record Scene(FoldNet.FinishingMove move, Vec3 forward, Vec3 side, ResourceKey<Level> dimension, Entity camera) {}

    private FinisherClient() {}

    /** The server says Entropy has fallen to the Blade: the scene starts. */
    static void start(FoldNet.FinishingMove move) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        stop(mc);
        Entity camera = EntityType.MARKER.create(mc.level, EntitySpawnReason.LOAD);
        if (camera == null) return;
        Vec3 forward = Finisher.forward(move.yaw());
        Vec3 right = new Vec3(-forward.z, 0.0, forward.x);
        Vec3 side = right;
        if (mc.level.dimension() == Fold.FOLD) {
            Vec3 at = move.at();
            if (FoldArena.roomAt(at.add(right.scale(-16.0))) > FoldArena.roomAt(at.add(right.scale(16.0)))) side = right.scale(-1.0);
        }
        Scene s = new Scene(move, forward, side, mc.level.dimension(), camera);
        scene = s;
        place(s, mc.level.getGameTime() - move.time());
        mc.setCameraEntity(camera);
    }

    /** Ends the scene: the camera goes back to the player. */
    private static void stop(Minecraft mc) {
        Scene s = scene;
        scene = null;
        if (s != null && mc.getCameraEntity() == s.camera() && mc.player != null) mc.setCameraEntity(mc.player);
    }

    /** Ticks into the finishing move, partial ticks included, for Entropy entity {@code id}; -1 if it isn't falling to one. */
    public static float entropyTick(int id, float partialTick) {
        Scene s = scene;
        Minecraft mc = Minecraft.getInstance();
        if (s == null || s.move().entropy() != id || mc.level == null) return -1.0F;
        return mc.level.getGameTime() - s.move().time() + partialTick;
    }

    /** The way Entropy faces as it falls, while it is ({@link #entropyTick}). */
    public static float entropyYaw() {
        Scene s = scene;
        return s == null ? 0.0F : s.move().yaw();
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        Scene s = scene;
        if (s == null) return;
        if (mc.level == null || mc.player == null || mc.level.dimension() != s.dimension()) {
            stop(mc);
            return;
        }
        long t = mc.level.getGameTime() - s.move().time();
        if (t >= Finisher.END) {
            stop(mc);
            return;
        }
        place(s, t);
        if (mc.getCameraEntity() != s.camera()) mc.setCameraEntity(s.camera());
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        scene = null;
    }

    // --- The camera

    /** Puts the camera where it is at {@code t} and will be a tick later, for the game to draw it smoothly between. */
    private static void place(Scene s, float t) {
        Entity camera = s.camera();
        Vec3[] now = view(s, t), next = view(s, t + 1.0F);
        camera.xo = camera.xOld = now[0].x;
        camera.yo = camera.yOld = now[0].y;
        camera.zo = camera.zOld = now[0].z;
        camera.setPos(next[0]);
        float yawNow = yaw(now[1].subtract(now[0])), yawNext = yaw(next[1].subtract(next[0]));
        camera.yRotO = yawNow;
        camera.setYRot(yawNow + Mth.wrapDegrees(yawNext - yawNow));
        camera.xRotO = pitch(now[1].subtract(now[0]));
        camera.setXRot(pitch(next[1].subtract(next[0])));
    }

    /** Where the camera is and what it looks at, {@code t} ticks into the move. */
    private static Vec3[] view(Scene s, float t) {
        int shot = shotAt(t);
        Vec3[] view = shot(s, t, shot);
        float since = t - SHOT_START[shot];
        // Each shot but the blow itself blends in from the one before.
        if (shot > 0 && shot != 2 && since < BLEND) {
            Vec3[] before = shot(s, t, shot - 1);
            float k = Finisher.smooth(since / BLEND);
            view = new Vec3[] {before[0].lerp(view[0], k), before[1].lerp(view[1], k)};
        }
        Vec3 pos = view[0].add(shake(t));
        if (s.dimension() == Fold.FOLD) pos = FoldArena.insideArena(pos);
        return new Vec3[] {pos, view[1]};
    }

    private static final float[] SHOT_START = {0.0F, Finisher.LEAP, Finisher.HANG + 3, 40.0F, 62.0F};

    private static int shotAt(float t) {
        int shot = 0;
        for (int i = 0; i < SHOT_START.length; i++) if (t >= SHOT_START[i]) shot = i;
        return shot;
    }

    private static Vec3[] shot(Scene s, float t, int shot) {
        FoldNet.FinishingMove m = s.move();
        Vec3 at = m.at(), f = s.forward(), side = s.side();
        Vec3 hero = Finisher.heroAt(m.start(), at, m.yaw(), t);
        return switch (shot) {
            // Wide, low, from the side, as the hero leaps.
            case 0 -> new Vec3[] {at.add(side.scale(12.0)).add(f.scale(6.0)).add(0.0, 3.0, 0.0), hero.add(0.0, 1.0, 0.0).lerp(at.add(0.0, 7.0, 0.0), 0.5)};
            // Up beside them over its head, its head below, pushing in.
            case 1 -> {
                float k = Finisher.progress(t, Finisher.LEAP, Finisher.HANG + 3);
                Vec3 from = at.add(side.scale(7.0)).add(f.scale(7.0)).add(0.0, 9.0, 0.0);
                Vec3 to = at.add(side.scale(5.5)).add(f.scale(6.0)).add(0.0, 9.5, 0.0);
                yield new Vec3[] {from.lerp(to, k), hero.add(0.0, 1.0, 0.0).lerp(at.add(0.0, 7.5, 0.0), 0.3)};
            }
            // From the side, close enough to see the Blade go into its chest, and the hero driving it.
            case 2 -> new Vec3[] {at.add(side.scale(10.0)).add(f.scale(5.5)).add(0.0, 6.5, 0.0), Finisher.chest(at, m.yaw(), t).lerp(hero.add(0.0, 1.0, 0.0), 0.5)};
            // Wide as it topples and hits the floor.
            case 3 -> new Vec3[] {at.add(side.scale(15.0)).add(f.scale(9.0)).add(0.0, 7.0, 0.0), at.subtract(f.scale(2.5)).add(0.0, 2.0, 0.0)};
            // Side on to it lying there, circling slowly round as it comes apart, to end over the hero's shoulder.
            default -> {
                float k = Finisher.smooth(Finisher.progress(t, 62.0F, Finisher.END));
                double a = Math.toRadians(Mth.lerp(k, 85.0F, 35.0F));
                Vec3 body = at.subtract(f.scale(3.5)).add(0.0, 1.0, 0.0);
                Vec3 round = f.scale(Math.cos(a)).add(side.scale(Math.sin(a)));
                yield new Vec3[] {body.add(round.scale(13.0)).add(0.0, Mth.lerp(k, 6.0F, 3.5F), 0.0), body.add(0.0, 0.5, 0.0)};
            }
        };
    }

    /** The blow and the fall shake the camera, dying away. */
    private static Vec3 shake(float t) {
        float strength = 0.0F;
        if (t >= Finisher.STRIKE && t < Finisher.STRIKE + 8) strength = 0.35F * (1.0F - (t - Finisher.STRIKE) / 8.0F);
        if (t >= Finisher.FALL_END && t < Finisher.FALL_END + 10) strength = 0.55F * (1.0F - (t - Finisher.FALL_END) / 10.0F);
        if (strength <= 0.0F) return Vec3.ZERO;
        return new Vec3(Mth.sin(t * 13.7F), Mth.sin(t * 17.3F + 1.0F), Mth.sin(t * 11.1F + 2.0F)).scale(strength);
    }

    private static float yaw(Vec3 d) {
        return (float) Math.toDegrees(Math.atan2(-d.x, d.z));
    }

    private static float pitch(Vec3 d) {
        return (float) -Math.toDegrees(Math.atan2(d.y, Math.sqrt(d.x * d.x + d.z * d.z)));
    }

    // --- The hero

    @SubscribeEvent
    public static void onRegisterRenderStateModifiers(RegisterRenderStateModifiersEvent event) {
        event.registerAvatarEntityModifier(new AvatarRenderStateModifier() {
            @Override
            public <T extends Avatar & ClientAvatarEntity> void accept(T avatar, AvatarRenderState state) {
                pose(avatar.getId(), state);
            }
        });
    }

    /** Draws the hero along their leap, wherever the server has them this tick, turned to Entropy, the Blade in both hands. */
    private static void pose(int id, AvatarRenderState state) {
        Scene s = scene;
        Minecraft mc = Minecraft.getInstance();
        if (s == null || id != s.move().hero() || mc.level == null) return;
        FoldNet.FinishingMove m = s.move();
        float t = mc.level.getGameTime() - m.time() + state.partialTick;
        Vec3 at = Finisher.heroAt(m.start(), m.at(), m.yaw(), t);
        state.x = at.x;
        state.y = at.y;
        state.z = at.z;
        state.bodyRot = m.yaw() + 180.0F;
        state.yRot = 0.0F;
        state.xRot = Finisher.heroPitch(t);
        state.walkAnimationSpeed = 0.0F;
        state.attackTime = 0.0F;
        state.isCrouching = false;
        // Leaning forward onto the hilt as they ride it over, as a swimmer leans (marked as using an item, so the arms
        // keep their grip rather than swimming).
        float lean = Finisher.heroLean(t);
        if (lean > 0.0F) {
            state.swimAmount = lean;
            state.isVisuallySwimming = false;
            state.isInWater = false;
            state.isUsingItem = true;
        }
        if (t >= Finisher.LEAP - 4 && t < Finisher.DISMOUNT) {
            HumanoidModel.ArmPose grip = FinisherPoses.grip();
            if (state.mainArm == HumanoidArm.RIGHT) state.rightArmPose = grip;
            else state.leftArmPose = grip;
            state.setRenderData(TICK, t);
        }
    }

    // --- The controls and the HUD

    /** The controls do nothing while it plays: no walking off, and no swinging. */
    @SubscribeEvent
    public static void onClientTickPre(ClientTickEvent.Pre event) {
        if (scene == null) return;
        var options = Minecraft.getInstance().options;
        for (KeyMapping key : new KeyMapping[] {options.keyUp, options.keyDown, options.keyLeft, options.keyRight, options.keyJump,
                options.keyShift, options.keySprint}) {
            key.setDown(false);
        }
    }

    @SubscribeEvent
    public static void onInteraction(InputEvent.InteractionKeyMappingTriggered event) {
        if (scene == null) return;
        event.setCanceled(true);
        event.setSwingHand(false);
    }

    /** No hand or Blade drawn in front of the camera: it isn't the player's eyes. */
    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        if (scene != null) event.setCanceled(true);
    }

    /** The HUD makes way for the letterbox bars. */
    @SubscribeEvent
    public static void onRenderGuiLayer(RenderGuiLayerEvent.Pre event) {
        if (scene != null) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Scene s = scene;
        Minecraft mc = Minecraft.getInstance();
        if (s == null || mc.level == null) return;
        float t = mc.level.getGameTime() - s.move().time() + event.getPartialTick().getGameTimeDeltaPartialTick(false);
        float k = Math.min(Finisher.progress(t, 0.0F, BARS_IN), 1.0F - Finisher.progress(t, Finisher.END - BARS_IN, Finisher.END));
        GuiGraphicsExtractor graphics = event.getGuiGraphics();
        int bar = Math.round(graphics.guiHeight() / 8.0F * Finisher.smooth(k));
        if (bar <= 0) return;
        graphics.fill(0, 0, graphics.guiWidth(), bar, 0xFF000000);
        graphics.fill(0, graphics.guiHeight() - bar, graphics.guiWidth(), graphics.guiHeight(), 0xFF000000);
    }
}
