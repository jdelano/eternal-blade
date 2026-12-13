package dev.eternalblade.story;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.registry.ModSounds;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * The pack's stings: a vault unsealed (block.VaultDoorBlock), and a Meridian journal found. Each plays for one player at
 * a time, on the Music slider, and never over another: one that comes due while another is still playing waits for it
 * to end, so a journal picked up just inside a vault's door is heard after the vault's sting, not on top of it.
 * <p>
 * A journal is found when it first reaches the player's inventory, which is when it earns its hidden Codex advancement
 * (codex/root for the first journal, codex/square_1 to 8 for the rest, codex/square_9 for the Forge's plans), so each
 * plays once per player.
 */
@EventBusSubscriber(modid = EternalBlade.MODID)
public final class Stings {
    /** How long each sting runs, in ticks, with a moment's room after. */
    public static final int VAULT_TICKS = 140, JOURNAL_TICKS = 150;

    private record Waiting(Holder<SoundEvent> sound, int at) {}

    /** When each player's current sting ends, in server ticks. */
    private static final Map<UUID, Integer> BUSY_UNTIL = new HashMap<>();
    private static final Map<UUID, Deque<Waiting>> WAITING = new HashMap<>();

    private Stings() {}

    /** Plays a sting for this player now, or once the one they're hearing has ended. */
    public static void play(ServerPlayer player, Holder<SoundEvent> sound, int ticks) {
        int now = player.level().getServer().getTickCount();
        UUID id = player.getUUID();
        int free = BUSY_UNTIL.getOrDefault(id, 0);
        if (now < free) {
            WAITING.computeIfAbsent(id, key -> new ArrayDeque<>()).add(new Waiting(sound, free));
            BUSY_UNTIL.put(id, free + ticks);
            return;
        }
        send(player, sound);
        BUSY_UNTIL.put(id, now + ticks);
    }

    private static void send(ServerPlayer player, Holder<SoundEvent> sound) {
        // The stings are stereo, so they play as music does, not from a place.
        player.connection.send(new ClientboundSoundPacket(sound, SoundSource.MUSIC, player.getX(), player.getY(), player.getZ(),
                1.0F, 1.0F, player.getRandom().nextLong()));
    }

    @SubscribeEvent
    static void onAdvancement(AdvancementEvent.AdvancementEarnEvent event) {
        Identifier id = event.getAdvancement().id();
        if (id.getNamespace().equals(EternalBlade.MODID) && id.getPath().startsWith("codex/")
                && event.getEntity() instanceof ServerPlayer player) {
            play(player, ModSounds.JOURNAL_FOUND, JOURNAL_TICKS);
        }
    }

    @SubscribeEvent
    static void onServerTick(ServerTickEvent.Post event) {
        if (WAITING.isEmpty()) return;
        int now = event.getServer().getTickCount();
        WAITING.entrySet().removeIf(entry -> {
            Deque<Waiting> queue = entry.getValue();
            if (now >= queue.peek().at()) {
                ServerPlayer player = event.getServer().getPlayerList().getPlayer(entry.getKey());
                if (player != null) send(player, queue.poll().sound());
                else queue.clear();
            }
            return queue.isEmpty();
        });
    }

    @SubscribeEvent
    static void onServerStopped(ServerStoppedEvent event) {
        BUSY_UNTIL.clear();
        WAITING.clear();
    }
}
