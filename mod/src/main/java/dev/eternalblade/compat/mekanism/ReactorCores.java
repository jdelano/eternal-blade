package dev.eternalblade.compat.mekanism;

import com.mojang.serialization.Codec;
import dev.eternalblade.EternalBlade;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import mekanism.api.radiation.IRadiationManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

/**
 * Keeps the radiation of Oren Vask's reactor cores in their bunkers (John's call: it must never reach the surface).
 * Mekanism's radiation falls off with the square of the distance, through rock and all, and reaches as far as its
 * check radius: the core's 1,000 Sv/h would still be about 1 Sv/h thirty blocks up. Mekanism tracks each source with a
 * box around it, and only places inside the box feel it, so a core's source gets a box that fits its bunker instead
 * ({@link #reach}; {@code mixin.compat.mekanism.RadiationLevelDataMixin}): the dungeon above and the surface never
 * read anything, not even on a Geiger counter, while inside the bunker it's Mekanism's own radiation, shielding and
 * all.
 *
 * <p>The cores are kept in a list saved with the world, since Mekanism adds its saved sources back when a world loads,
 * before the cores tick: once the server has started, each core's old source is taken away, and the core puts back one
 * with the bunker's box the next time it ticks (it does every five seconds while its chunk is loaded).
 */
public final class ReactorCores extends SavedData {
    /** How far the radiation reaches from a core: across, below and above it. The bunker's rooms all lie within 24
     * blocks across of the core, the vault's floor 4 below it, and the hall's ceiling 6 above. */
    public static final int ACROSS = 25, BELOW = 4, ABOVE = 6;

    private static final Codec<ReactorCores> CODEC = GlobalPos.CODEC.listOf()
            .xmap(ReactorCores::new, data -> List.copyOf(data.cores));
    private static final SavedDataType<ReactorCores> TYPE = new SavedDataType<>(EternalBlade.id("reactor_cores"), ReactorCores::new, CODEC);
    /** Every core known this session, for Mekanism to ask about while it adds a source. */
    private static final Set<BlockPos> KNOWN = ConcurrentHashMap.newKeySet();

    private final List<GlobalPos> cores;

    private ReactorCores() {
        this(List.of());
    }

    private ReactorCores(List<GlobalPos> cores) {
        this.cores = new ArrayList<>(cores);
    }

    public static void register(IEventBus bus) {
        bus.addListener(ReactorCores::onServerStarted);
        bus.addListener(ReactorCores::onServerStopped);
    }

    /** Whether a reactor core is at {@code pos}. */
    public static boolean isCore(BlockPos pos) {
        return KNOWN.contains(pos);
    }

    /** The box a core's radiation reaches: min x, y, z, then max x, y, z. */
    public static int[] reach(BlockPos core) {
        return new int[] {core.getX() - ACROSS, core.getY() - BELOW, core.getZ() - ACROSS,
                core.getX() + ACROSS, core.getY() + ABOVE, core.getZ() + ACROSS};
    }

    /**
     * Notes the core at {@code pos}, the first time; a source Mekanism already had there (from before the cores were
     * kept, its box as wide as any) is taken away, so the core's next top-up makes one with the bunker's box.
     */
    static void note(ServerLevel level, BlockPos pos) {
        if (KNOWN.contains(pos)) return;
        KNOWN.add(pos.immutable());
        ReactorCores data = level.getServer().getDataStorage().computeIfAbsent(TYPE);
        GlobalPos at = GlobalPos.of(level.dimension(), pos.immutable());
        if (!data.cores.contains(at)) {
            data.cores.add(at);
            data.setDirty();
        }
        IRadiationManager.INSTANCE.removeRadiationSource(level, pos);
    }

    private static void onServerStarted(ServerStartedEvent event) {
        MinecraftServer server = event.getServer();
        KNOWN.clear();
        for (GlobalPos core : server.getDataStorage().computeIfAbsent(TYPE).cores) {
            KNOWN.add(core.pos());
            ServerLevel level = server.getLevel(core.dimension());
            if (level != null && IRadiationManager.INSTANCE.isRadiationEnabled()) {
                IRadiationManager.INSTANCE.removeRadiationSource(level, core.pos());
            }
        }
    }

    private static void onServerStopped(ServerStoppedEvent event) {
        KNOWN.clear();
    }
}
