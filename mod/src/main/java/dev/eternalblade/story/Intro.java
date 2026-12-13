package dev.eternalblade.story;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.registry.ModAttachments;
import dev.eternalblade.registry.ModItems;
import io.netty.buffer.ByteBuf;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.commands.Commands;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * A new player's first moments: the first time they join, they're given The Legend of the Meridian and shown its
 * telling, the title cards of client.IntroScreen, once (ModAttachments.INTRO_SEEN, kept through death). Anyone can
 * see it again with {@code /eternalblade legend}, or by sneaking and using the book.
 * <p>
 * In single player the telling pauses the game. On a server the world goes on, so until the player's game says the
 * telling is over ({@link Done}), or four minutes have passed (it runs as long as the theme, a little over three),
 * nothing hurts them: they're standing at spawn, unable to see. Damage that ignores invulnerability (/kill, the void)
 * still applies.
 */
public final class Intro {
    private Intro() {}

    /** Longest a player is kept from harm while the telling plays, in ticks. */
    private static final long GUARD = 20 * 240;
    /** Players watching the telling, and the game time their guard runs out. */
    private static final Map<UUID, Long> WATCHING = new ConcurrentHashMap<>();

    /** To the player's game: show the telling, once the world has loaded in. */
    public record Play() implements CustomPacketPayload {
        public static final Play INSTANCE = new Play();
        public static final Type<Play> TYPE = new Type<>(EternalBlade.id("intro_play"));
        public static final StreamCodec<ByteBuf, Play> STREAM_CODEC = StreamCodec.unit(INSTANCE);

        @Override
        public Type<Play> type() {
            return TYPE;
        }
    }

    /** To the player's game: show the telling again ({@code /eternalblade legend}). */
    public record Replay() implements CustomPacketPayload {
        public static final Replay INSTANCE = new Replay();
        public static final Type<Replay> TYPE = new Type<>(EternalBlade.id("intro_replay"));
        public static final StreamCodec<ByteBuf, Replay> STREAM_CODEC = StreamCodec.unit(INSTANCE);

        @Override
        public Type<Replay> type() {
            return TYPE;
        }
    }

    /** From the player's game: the telling is over (watched or skipped). */
    public record Done() implements CustomPacketPayload {
        public static final Done INSTANCE = new Done();
        public static final Type<Done> TYPE = new Type<>(EternalBlade.id("intro_done"));
        public static final StreamCodec<ByteBuf, Done> STREAM_CODEC = StreamCodec.unit(INSTANCE);

        @Override
        public Type<Done> type() {
            return TYPE;
        }
    }

    public static void register(IEventBus modBus, IEventBus gameBus) {
        modBus.addListener(Intro::onRegisterPayloads);
        gameBus.addListener(Intro::onLoggedIn);
        gameBus.addListener(Intro::onLoggedOut);
        gameBus.addListener(Intro::onIncomingDamage);
        gameBus.addListener(Intro::onRegisterCommands);
    }

    /**
     * {@code /eternalblade legend}: the telling again, for anyone (the mod's other subcommands are for game masters).
     */
    private static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal(EternalBlade.MODID)
                .then(Commands.literal("legend").executes(context -> {
                    PacketDistributor.sendToPlayer(context.getSource().getPlayerOrException(), Replay.INSTANCE);
                    return 1;
                })));
    }

    private static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(Play.TYPE, Play.STREAM_CODEC);
        registrar.playToClient(Replay.TYPE, Replay.STREAM_CODEC);
        registrar.playToServer(Done.TYPE, Done.STREAM_CODEC, (done, context) -> WATCHING.remove(context.player().getUUID()));
    }

    private static void onLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.getData(ModAttachments.INTRO_SEEN)) return;
        player.setData(ModAttachments.INTRO_SEEN, true);
        ItemStack legend = new ItemStack(ModItems.LEGEND.get());
        if (!player.getInventory().add(legend)) player.drop(legend, false);
        WATCHING.put(player.getUUID(), player.level().getGameTime() + GUARD);
        PacketDistributor.sendToPlayer(player, Play.INSTANCE);
    }

    private static void onLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        WATCHING.remove(event.getEntity().getUUID());
    }

    private static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        Long until = WATCHING.get(player.getUUID());
        if (until == null || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        if (player.level().getGameTime() >= until) {
            WATCHING.remove(player.getUUID());
            return;
        }
        event.setCanceled(true);
    }
}
