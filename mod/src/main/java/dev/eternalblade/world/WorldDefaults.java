package dev.eternalblade.world;

import com.mojang.serialization.Codec;
import dev.eternalblade.EternalBlade;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * Game rules the pack sets in every world. Each is set once, the first time a world starts with a version of the
 * companion mod that has it, so a player who changes it back with /gamerule keeps their choice. The world remembers
 * which version it has had; a later version that adds a rule sets only the new one.
 */
public final class WorldDefaults extends SavedData {
    private static final int VERSION = 1;

    private static final Codec<WorldDefaults> CODEC = Codec.INT.fieldOf("version").codec()
            .xmap(WorldDefaults::new, defaults -> defaults.version);
    private static final SavedDataType<WorldDefaults> TYPE =
            new SavedDataType<>(EternalBlade.id("world_defaults"), WorldDefaults::new, CODEC);

    private int version;

    private WorldDefaults() {
        this(0);
    }

    private WorldDefaults(int version) {
        this.version = version;
    }

    public static void register(IEventBus bus) {
        bus.addListener(WorldDefaults::onServerStarted);
    }

    private static void onServerStarted(ServerStartedEvent event) {
        MinecraftServer server = event.getServer();
        WorldDefaults defaults = server.getDataStorage().computeIfAbsent(TYPE);
        if (defaults.version >= VERSION) return;

        if (defaults.version < 1) {
            // Version 1: no wandering traders. They turn up every day or two, and nothing in the story needs them.
            server.getGameRules().set(GameRules.SPAWN_WANDERING_TRADERS, false, server);
            EternalBlade.LOGGER.info("Turned off wandering traders in this world (/gamerule spawn_wandering_traders true turns them back on)");
        }

        defaults.version = VERSION;
        defaults.setDirty();
    }
}
