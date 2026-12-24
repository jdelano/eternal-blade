package dev.eternalblade.fold;

import dev.eternalblade.EternalBlade;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * What the server tells players' games about the Fold's fight: the crystals and the window, for the bar over the
 * hotbar (client.fold.FoldHud), Entropy's weapon clouds (client.fold.WeaponClouds) and the dangers of its great attacks
 * (client.fold.HazardClient), when to play the ending (client.fold.EndingScreen), and the finishing move (client.fold.FinisherClient). Clients handle them; servers only send them.
 */
public final class FoldNet {
    private FoldNet() {}

    /**
     * The crystals, a bit each, lit or not; the window: ticks left and how long it was, both 0 while there's none;
     * whether Entropy still stands, to be fought; and whether the fight is in its second half, the crystals having lit
     * again at half Entropy's body.
     */
    public record State(int lit, int remaining, int length, boolean stands, boolean secondHalf) implements CustomPacketPayload {
        public static final Type<State> TYPE = new Type<>(EternalBlade.id("fold_state"));
        public static final StreamCodec<ByteBuf, State> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, State::lit, ByteBufCodecs.VAR_INT, State::remaining, ByteBufCodecs.VAR_INT, State::length,
                ByteBufCodecs.BOOL, State::stands, ByteBufCodecs.BOOL, State::secondHalf, State::new);

        @Override
        public Type<State> type() {
            return TYPE;
        }
    }

    /** One of Entropy's weapons hanging over the fight as a cloud, for {@code ticks}: its ordinal in EntropyWeapon. */
    public record Cloud(int weapon, int ticks) implements CustomPacketPayload {
        public static final Type<Cloud> TYPE = new Type<>(EternalBlade.id("weapon_cloud"));
        public static final StreamCodec<ByteBuf, Cloud> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Cloud::weapon, ByteBufCodecs.VAR_INT, Cloud::ticks, Cloud::new);

        @Override
        public Type<Cloud> type() {
            return TYPE;
        }
    }

    /**
     * One of Entropy's great attacks has struck, for players' games to draw the danger they can dodge (entropy.Hazards):
     * the weapon's ordinal in EntropyWeapon, Entropy's entity id, the middle it spreads from, the seed and the game time it
     * struck. {@link #OVER} ends it.
     */
    public record Hazard(int weapon, int entropy, Vec3 middle, int seed, long start) implements CustomPacketPayload {
        public static final Hazard OVER = new Hazard(-1, 0, Vec3.ZERO, 0, 0L);
        public static final Type<Hazard> TYPE = new Type<>(EternalBlade.id("hazard"));
        public static final StreamCodec<ByteBuf, Hazard> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Hazard::weapon, ByteBufCodecs.VAR_INT, Hazard::entropy, Vec3.STREAM_CODEC, Hazard::middle,
                ByteBufCodecs.VAR_INT, Hazard::seed, ByteBufCodecs.VAR_LONG, Hazard::start, Hazard::new);

        @Override
        public Type<Hazard> type() {
            return TYPE;
        }
    }

    /** A circle on the ground in the great attack under way: shown from {@code start}, live from {@code from} to {@code until}, in game time. */
    public record HazardCircle(Vec3 at, float radius, long start, long from, long until) implements CustomPacketPayload {
        public static final Type<HazardCircle> TYPE = new Type<>(EternalBlade.id("hazard_circle"));
        public static final StreamCodec<ByteBuf, HazardCircle> STREAM_CODEC = StreamCodec.composite(
                Vec3.STREAM_CODEC, HazardCircle::at, ByteBufCodecs.FLOAT, HazardCircle::radius, ByteBufCodecs.VAR_LONG, HazardCircle::start,
                ByteBufCodecs.VAR_LONG, HazardCircle::from, ByteBufCodecs.VAR_LONG, HazardCircle::until, HazardCircle::new);

        @Override
        public Type<HazardCircle> type() {
            return TYPE;
        }
    }

    /** The ending: Ada is out of the Fold, and so is this player. Its text is lang entries, on the client. */
    public record Ending() implements CustomPacketPayload {
        public static final Ending INSTANCE = new Ending();
        public static final Type<Ending> TYPE = new Type<>(EternalBlade.id("ending"));
        public static final StreamCodec<ByteBuf, Ending> STREAM_CODEC = StreamCodec.unit(INSTANCE);

        @Override
        public Type<Ending> type() {
            return TYPE;
        }
    }

    /**
     * Entropy has fallen to the Blade: play the finishing move ({@link Finisher}). Entropy and the hero by entity id;
     * where the hero started, where Entropy stands and the way it faces; and the game time of the blow.
     */
    public record FinishingMove(int entropy, int hero, Vec3 start, Vec3 at, float yaw, long time) implements CustomPacketPayload {
        public static final Type<FinishingMove> TYPE = new Type<>(EternalBlade.id("finishing_move"));
        public static final StreamCodec<ByteBuf, FinishingMove> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, FinishingMove::entropy, ByteBufCodecs.VAR_INT, FinishingMove::hero,
                Vec3.STREAM_CODEC, FinishingMove::start, Vec3.STREAM_CODEC, FinishingMove::at,
                ByteBufCodecs.FLOAT, FinishingMove::yaw, ByteBufCodecs.VAR_LONG, FinishingMove::time, FinishingMove::new);

        @Override
        public Type<FinishingMove> type() {
            return TYPE;
        }
    }

    public static void register(IEventBus modBus) {
        modBus.addListener(FoldNet::onRegisterPayloads);
    }

    private static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(State.TYPE, State.STREAM_CODEC);
        registrar.playToClient(Cloud.TYPE, Cloud.STREAM_CODEC);
        registrar.playToClient(Hazard.TYPE, Hazard.STREAM_CODEC);
        registrar.playToClient(HazardCircle.TYPE, HazardCircle.STREAM_CODEC);
        registrar.playToClient(Ending.TYPE, Ending.STREAM_CODEC);
        registrar.playToClient(FinishingMove.TYPE, FinishingMove.STREAM_CODEC);
    }
}
