package dev.eternalblade.vault;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.eternalblade.EternalBlade;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jspecify.annotations.Nullable;

/**
 * Where the Meridian vaults are, and building them.
 *
 * <p>Every host structure gets a vault (every ocean monument, woodland mansion, Nether fortress, dragon roost, Dungeon
 * Crawl dungeon and ancient city), so players can go to whichever they find. A host is noticed when the chunk holding
 * its start loads, in new worlds and old ones alike, and its vault is built a moment later, once the chunks around it
 * are loaded, like the dig sites: nothing is generated early, and nothing is built in a chunk that isn't there yet.
 * Petra Quill's vault isn't under a structure: the Undergarden is cut into regions, and each region with some Infected
 * Depths in it gets one (see {@link RotVault#anchor}).
 */
public final class VaultSites extends SavedData {
    /** How often, in ticks, to look for vaults to build. One is built at a time. */
    private static final int INTERVAL = 20;

    /**
     * A vault: built, or waiting for its chunks.
     *
     * @param host   the host structure's id (none for Petra's)
     * @param anchor the host's start chunk's corner, or for Petra's the spot in the Infected Depths it's built near
     * @param min    with max, the area that has to be loaded before building
     * @param door   where the vault's door ended up, once built (empty if it couldn't be built)
     */
    private record Site(VaultKind kind, ResourceKey<Level> dimension, Optional<Identifier> host, BlockPos anchor,
                        BlockPos min, BlockPos max, boolean built, Optional<BlockPos> door) {
        static final Codec<Site> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.STRING.comapFlatMap(VaultSites::kind, VaultKind::id).fieldOf("kind").forGetter(Site::kind),
                Level.RESOURCE_KEY_CODEC.fieldOf("dimension").forGetter(Site::dimension),
                Identifier.CODEC.optionalFieldOf("host").forGetter(Site::host),
                BlockPos.CODEC.fieldOf("anchor").forGetter(Site::anchor),
                BlockPos.CODEC.fieldOf("min").forGetter(Site::min),
                BlockPos.CODEC.fieldOf("max").forGetter(Site::max),
                Codec.BOOL.fieldOf("built").forGetter(Site::built),
                BlockPos.CODEC.optionalFieldOf("door").forGetter(Site::door)
        ).apply(instance, Site::new));

        String key() {
            return key(kind, dimension, anchor);
        }

        static String key(VaultKind kind, ResourceKey<Level> dimension, BlockPos anchor) {
            return kind.id() + "|" + dimension.identifier() + "|" + anchor.asLong();
        }
    }

    private static DataResult<VaultKind> kind(String id) {
        VaultKind kind = VaultKind.byId(id);
        return kind != null ? DataResult.success(kind) : DataResult.error(() -> "No vault called " + id);
    }

    private static final Codec<VaultSites> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Site.CODEC.listOf().fieldOf("sites").forGetter(data -> data.sites),
            Codec.LONG.listOf().fieldOf("rot_regions").forGetter(data -> List.copyOf(data.rotRegions))
    ).apply(instance, VaultSites::new));
    private static final SavedDataType<VaultSites> TYPE = new SavedDataType<>(EternalBlade.id("vault_sites"), VaultSites::new, CODEC);

    /** A host structure seen in a chunk as it loaded: chunk loading isn't the moment to touch the world, so it waits. */
    private record Found(VaultKind kind, ResourceKey<Level> dimension, Identifier host, ChunkPos chunk, BoundingBox focus) {}

    private static final Queue<Found> FOUND = new ConcurrentLinkedQueue<>();

    private final List<Site> sites;
    private final Set<Long> rotRegions;
    private final Set<String> keys = new HashSet<>();

    private VaultSites() {
        this(List.of(), List.of());
    }

    private VaultSites(List<Site> sites, List<Long> rotRegions) {
        this.sites = new ArrayList<>(sites);
        this.rotRegions = new HashSet<>(rotRegions);
        for (Site site : this.sites) keys.add(site.key());
    }

    private static VaultSites get(MinecraftServer server) {
        return server.getDataStorage().computeIfAbsent(TYPE);
    }

    public static void register(IEventBus bus) {
        bus.addListener(VaultSites::onChunkLoad);
        bus.addListener(VaultSites::onServerTick);
        bus.addListener(VaultSites::onRegisterCommands);
        bus.addListener((ServerStoppedEvent event) -> FOUND.clear());
    }

    private static void onChunkLoad(ChunkEvent.Load event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        Map<Structure, StructureStart> starts = event.getChunk().getAllStarts();
        if (starts.isEmpty()) return;
        Registry<Structure> structures = level.registryAccess().lookupOrThrow(Registries.STRUCTURE);
        for (Map.Entry<Structure, StructureStart> entry : starts.entrySet()) {
            StructureStart start = entry.getValue();
            if (!start.isValid()) continue;
            Identifier id = structures.getKey(entry.getKey());
            VaultKind kind = id == null ? null : VaultKind.hostedBy(id);
            if (kind != null) FOUND.add(new Found(kind, level.dimension(), id, start.getChunkPos(), kind.focus(start)));
        }
    }

    private static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % INTERVAL != 0) return;
        VaultSites data = get(server);
        for (Found found; (found = FOUND.poll()) != null; ) {
            BlockPos anchor = new BlockPos(found.chunk().getMinBlockX(), 0, found.chunk().getMinBlockZ());
            data.add(found.kind(), found.dimension(), Optional.of(found.host()), anchor, found.focus());
        }
        data.findRotSites(server);
        data.buildOne(server);
    }

    private void add(VaultKind kind, ResourceKey<Level> dimension, Optional<Identifier> host, BlockPos anchor, BoundingBox focus) {
        if (!keys.add(Site.key(kind, dimension, anchor))) return;
        int reach = kind.reach();
        sites.add(new Site(kind, dimension, host, anchor, new BlockPos(focus.minX() - reach, 0, focus.minZ() - reach),
                new BlockPos(focus.maxX() + reach, 0, focus.maxZ() + reach), false, Optional.empty()));
        setDirty();
    }

    /** Looks at the regions of the Undergarden around each player there, once each, for a place for Petra's vault. */
    private void findRotSites(MinecraftServer server) {
        ServerLevel level = server.getLevel(RotVault.UNDERGARDEN);
        if (level == null) return;
        for (ServerPlayer player : level.players()) {
            int regionX = Math.floorDiv(player.chunkPosition().x(), RotVault.REGION);
            int regionZ = Math.floorDiv(player.chunkPosition().z(), RotVault.REGION);
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (!rotRegions.add(ChunkPos.pack(regionX + dx, regionZ + dz))) continue;
                    setDirty();
                    BlockPos anchor = RotVault.anchor(level, regionX + dx, regionZ + dz);
                    if (anchor != null) add(VaultKind.ROT, level.dimension(), Optional.empty(), anchor, new BoundingBox(anchor));
                }
            }
        }
    }

    /** Builds the first vault whose area is loaded, if any. */
    private void buildOne(MinecraftServer server) {
        for (int i = 0; i < sites.size(); i++) {
            Site site = sites.get(i);
            if (site.built()) continue;
            ServerLevel level = server.getLevel(site.dimension());
            if (level == null || !level.hasChunksAt(site.min().getX(), site.min().getZ(), site.max().getX(), site.max().getZ())) continue;
            long start = System.nanoTime();
            BlockPos door = null;
            try {
                door = build(level, site);
            } catch (RuntimeException e) {
                EternalBlade.LOGGER.error("Couldn't build the {} vault at {}", site.kind().id(), site.anchor().toShortString(), e);
            }
            sites.set(i, new Site(site.kind(), site.dimension(), site.host(), site.anchor(), site.min(), site.max(), true, Optional.ofNullable(door)));
            setDirty();
            if (door != null) {
                EternalBlade.LOGGER.info("Built the {} vault in {}, its door at {} ({} ms)", site.kind().id(),
                        site.dimension().identifier(), door.toShortString(), (System.nanoTime() - start) / 1_000_000);
            } else {
                EternalBlade.LOGGER.info("Found no room for the {} vault at {}", site.kind().id(), site.anchor().toShortString());
            }
            return;
        }
    }

    private static @Nullable BlockPos build(ServerLevel level, Site site) {
        StructureStart start = null;
        if (site.host().isPresent()) {
            Structure structure = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).getValue(site.host().get());
            if (structure == null) return null;
            start = level.getChunk(site.anchor()).getStartForStructure(structure);
            if (start == null || !start.isValid()) return null;
        }
        VaultKind.Host host = new VaultKind.Host(level, start, site.host().orElse(null), site.anchor(), null,
                level.getRandom());
        return site.kind().builder().build(host);
    }

    private static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal(EternalBlade.MODID)
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("vault")
                        .then(Commands.literal("list").executes(context -> list(context.getSource())))
                        .then(Commands.literal("here")
                                .then(Commands.argument("kind", StringArgumentType.word())
                                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                                                Arrays.stream(VaultKind.values()).map(VaultKind::id), builder))
                                        .executes(context -> here(context.getSource(), StringArgumentType.getString(context, "kind")))))));
    }

    /** Lists the vaults, nearest first in the player's dimension. */
    private static int list(CommandSourceStack source) {
        VaultSites data = get(source.getServer());
        BlockPos from = BlockPos.containing(source.getPosition());
        List<Site> sorted = new ArrayList<>(data.sites);
        sorted.sort((a, b) -> Double.compare(distance(source, a, from), distance(source, b, from)));
        source.sendSuccess(() -> Component.literal(sorted.size() + " vault sites"), false);
        for (Site site : sorted) {
            String where = site.door().map(BlockPos::toShortString).orElse("near " + site.anchor().toShortString());
            String state = site.built() ? (site.door().isPresent() ? "built" : "no room") : "waiting for its chunks";
            source.sendSuccess(() -> Component.literal(site.kind().id() + " in " + site.dimension().identifier() + " at " + where + ": " + state), false);
        }
        return sorted.size();
    }

    private static double distance(CommandSourceStack source, Site site, BlockPos from) {
        if (site.dimension() != source.getLevel().dimension()) return Double.MAX_VALUE;
        return site.door().orElse(site.anchor()).distSqr(from);
    }

    /** Builds a vault where the player stands, the way in facing the way they look: for seeing what one looks like. */
    private static int here(CommandSourceStack source, String id) {
        VaultKind kind = VaultKind.byId(id);
        if (kind == null) {
            source.sendFailure(Component.literal("No vault called " + id));
            return 0;
        }
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.literal("Only a player can do that"));
            return 0;
        }
        VaultKind.Host host = new VaultKind.Host(player.level(), null, null, player.blockPosition().below(), player.getDirection(),
                player.getRandom());
        BlockPos door = kind.builder().build(host);
        if (door == null) {
            source.sendFailure(Component.literal("Couldn't build it here"));
            return 0;
        }
        source.sendSuccess(() -> Component.literal("Built a " + id + " vault; its door is at " + door.toShortString()), true);
        return 1;
    }
}
