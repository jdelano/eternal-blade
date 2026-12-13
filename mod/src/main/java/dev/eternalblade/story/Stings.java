package dev.eternalblade.story;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.registry.ModSounds;
import dev.eternalblade.relic.Relic;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * The pack's stings: a vault unsealed (block.VaultDoorBlock), a Meridian journal found, a Relic made, and the Eternal
 * Blade forged (forge.EternalForgeBlockEntity). Each plays for one player at a time, on the Music slider, and never over
 * another: one that comes due while another is still playing waits for it to end, so a journal picked up just inside a
 * vault's door is heard after the vault's sting, not on top of it. The same sting twice in a row (a stack of Relics
 * shift-clicked out of the grid) plays once.
 * <p>
 * A journal is found when it first reaches the player's inventory, which is when it earns its hidden Codex advancement
 * (codex/root for the first journal, codex/square_1 to 8 for the rest, codex/square_9 for the Forge's plans), so each
 * plays once per player. A Relic's plays whenever one is crafted.
 */
@EventBusSubscriber(modid = EternalBlade.MODID)
public final class Stings {
    /** How long each sting runs, in ticks, with a moment's room after. */
    public static final int VAULT_TICKS = 140, JOURNAL_TICKS = 150, RELIC_TICKS = 110, BLADE_TICKS = 200;
    /** How near a player must be to hear a sting played at a place. */
    private static final double RANGE = 24.0;

    private record Waiting(Holder<SoundEvent> sound, int at) {}

    /** When each player's last sting (playing or waiting) ends, in server ticks, and which it was. */
    private static final Map<UUID, Integer> BUSY_UNTIL = new HashMap<>();
    private static final Map<UUID, Holder<SoundEvent>> LAST = new HashMap<>();
    private static final Map<UUID, Deque<Waiting>> WAITING = new HashMap<>();

    private Stings() {}

    /** Plays a sting for this player now, or once the one they're hearing has ended. */
    public static void play(ServerPlayer player, Holder<SoundEvent> sound, int ticks) {
        int now = player.level().getServer().getTickCount();
        UUID id = player.getUUID();
        int free = BUSY_UNTIL.getOrDefault(id, 0);
        if (now < free && LAST.get(id) == sound) return;
        LAST.put(id, sound);
        if (now < free) {
            WAITING.computeIfAbsent(id, key -> new ArrayDeque<>()).add(new Waiting(sound, free));
            BUSY_UNTIL.put(id, free + ticks);
            return;
        }
        send(player, sound);
        BUSY_UNTIL.put(id, now + ticks);
    }

    /** Plays a sting for every player within 24 blocks of {@code pos}. */
    public static void playNear(ServerLevel level, BlockPos pos, Holder<SoundEvent> sound, int ticks) {
        Vec3 at = Vec3.atCenterOf(pos);
        for (ServerPlayer near : level.getPlayers(p -> p.distanceToSqr(at) <= RANGE * RANGE)) play(near, sound, ticks);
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
    static void onCrafted(PlayerEvent.ItemCraftedEvent event) {
        ItemStack made = event.getCrafting();
        if (event.getEntity() instanceof ServerPlayer player && Arrays.stream(Relic.values()).anyMatch(r -> made.is(r.item()))) {
            play(player, ModSounds.RELIC_MADE, RELIC_TICKS);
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
        LAST.clear();
        WAITING.clear();
    }
}
