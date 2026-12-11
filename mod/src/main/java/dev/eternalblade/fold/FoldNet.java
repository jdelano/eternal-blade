package dev.eternalblade.fold;

import dev.eternalblade.EternalBlade;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * What the server tells players' games about the Fold's fight: the crystals and the window, for the bar over the
 * hotbar (client.fold.FoldHud), and Entropy's weapon clouds (client.fold.WeaponClouds). Clients handle them; servers
 * only send them.
 */
public final class FoldNet {
    private FoldNet() {}

    /**
     * The crystals, a bit each, lit or not; and the window: ticks left and how long it was, both 0 while there's none.
     */
    public record State(int lit, int remaining, int length) implements CustomPacketPayload {
        public static final Type<State> TYPE = new Type<>(EternalBlade.id("fold_state"));
        public static final StreamCodec<ByteBuf, State> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, State::lit, ByteBufCodecs.VAR_INT, State::remaining, ByteBufCodecs.VAR_INT, State::length, State::new);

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

    public static void register(IEventBus modBus) {
        modBus.addListener(FoldNet::onRegisterPayloads);
    }

    private static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(State.TYPE, State.STREAM_CODEC);
        registrar.playToClient(Cloud.TYPE, Cloud.STREAM_CODEC);
    }
}
