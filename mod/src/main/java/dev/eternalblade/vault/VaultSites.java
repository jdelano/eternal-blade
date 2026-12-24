package dev.eternalblade.vault;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.eternalblade.EternalBlade;
import dev.eternalblade.world.Builds;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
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
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.LodestoneTracker;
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
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Where the Meridian vaults are, and building them.
 *
 * <p>Every host structure gets a vault (every ocean monument, woodland mansion, Nether fortress, dragon roost, Dungeon
 * Crawl dungeon and ancient city), so players can go to whichever they find. A host is noticed when the chunk holding
 * its start loads, in new worlds and old ones alike, and its vault is built a moment later, once the chunks around it
 * are loaded, like the dig sites: nothing is generated early, and nothing is built in a chunk that isn't there yet.
 * Petra Quill's vault isn't under a structure: the Undergarden is cut into regions, and each region with some Infected
 * Depths in it gets one (see {@link RotVault#anchor}). Petra's Compass ({@code /eternalblade rot_compass}, given with
 * chapter 2's Purity Censer) points to the nearest of them: no map works under the Undergarden's ceiling.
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

    /** Whether {@code at} is within {@code range} of the door of an Archive (Dov Arkell's vault) built in {@code level}. */
    public static boolean nearArchive(ServerLevel level, Vec3 at, double range) {
        for (Site site : get(level.getServer()).sites) {
            if (site.kind() == VaultKind.ARCHIVE && site.dimension() == level.dimension() && site.door().isPresent()
                    && Vec3.atCenterOf(site.door().get()).distanceToSqr(at) <= range * range) {
                return true;
            }
        }
        return false;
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
            BlockPos[] built = {null};
            boolean worked = Builds.run(level, "the " + site.kind().id() + " vault", site.anchor(),
                    "/eternalblade vault here " + site.kind().id() + " builds one where you stand.", () -> built[0] = build(level, site));
            BlockPos door = built[0];
            sites.set(i, new Site(site.kind(), site.dimension(), site.host(), site.anchor(), site.min(), site.max(), true, Optional.ofNullable(door)));
            setDirty();
            if (door != null) {
                EternalBlade.LOGGER.info("Built the {} vault in {}, its door at {} ({} ms)", site.kind().id(),
                        site.dimension().identifier(), door.toShortString(), (System.nanoTime() - start) / 1_000_000);
            } else if (worked) {
                EternalBlade.LOGGER.info("Found no room for the {} vault at {}", site.kind().id(), site.anchor().toShortString());
            }
            if (site.kind() == VaultKind.ROT) turnCompasses(level, site.anchor(), door);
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
                .then(Commands.literal("vault").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .then(Commands.literal("list").executes(context -> list(context.getSource())))
                        .then(Commands.literal("here")
                                .then(Commands.argument("kind", StringArgumentType.word())
                                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                                                Arrays.stream(VaultKind.values()).map(VaultKind::id), builder))
                                        .executes(context -> here(context.getSource(), StringArgumentType.getString(context, "kind"))))))
                .then(Commands.literal("survey_camp").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .executes(context -> surveyCamp(context.getSource())))
                .then(Commands.literal("rot_compass").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .executes(context -> rotCompass(context.getSource(), List.of(context.getSource().getPlayerOrException())))
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(context -> rotCompass(context.getSource(), EntityArgument.getPlayers(context, "targets"))))));
    }

    // --- Petra's Compass

    /** How far to look for Infected Depths around a player, in regions: eight are 2,048 blocks. */
    private static final int COMPASS_RANGE = 8;

    /**
     * Gives each player Petra's Compass: a lodestone compass (with no lodestone) that points to the Petra vault nearest
     * them in the Undergarden, and spins anywhere else.
     */
    private static int rotCompass(CommandSourceStack source, Collection<ServerPlayer> players) {
        ServerLevel undergarden = source.getServer().getLevel(RotVault.UNDERGARDEN);
        if (undergarden == null) {
            source.sendFailure(Component.translatable("message.eternalblade.rot_compass.no_undergarden"));
            return 0;
        }
        VaultSites data = get(source.getServer());
        int given = 0;
        for (ServerPlayer player : players) {
            BlockPos target = data.nearestRotVault(undergarden, inUndergarden(player, undergarden));
            if (target == null) {
                player.sendSystemMessage(Component.translatable("message.eternalblade.rot_compass.none"));
                continue;
            }
            ItemStack compass = new ItemStack(Items.COMPASS);
            compass.set(DataComponents.LODESTONE_TRACKER, pointingTo(target));
            // A compass with a target names itself "Lodestone Compass" over its item name, so this is its custom name.
            compass.set(DataComponents.CUSTOM_NAME, Component.translatable("item.eternalblade.rot_compass").withStyle(style -> style.withItalic(false)));
            compass.set(DataComponents.LORE, new ItemLore(List.of(hint("item.eternalblade.rot_compass.hint1"), hint("item.eternalblade.rot_compass.hint2"))));
            if (!player.getInventory().add(compass)) player.drop(compass, false);
            given++;
        }
        return given;
    }

    private static LodestoneTracker pointingTo(BlockPos target) {
        return new LodestoneTracker(Optional.of(GlobalPos.of(RotVault.UNDERGARDEN, target)), false);
    }

    /**
     * The vault near {@code anchor} has been built, or there was no room for it ({@code door} is null): every Petra's
     * Compass a player is carrying to it turns to its door, or to the next nearest vault.
     */
    private void turnCompasses(ServerLevel level, BlockPos anchor, @Nullable BlockPos door) {
        LodestoneTracker old = pointingTo(anchor);
        for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
            BlockPos target = door;
            for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
                ItemStack stack = player.getInventory().getItem(slot);
                if (!stack.is(Items.COMPASS) || !old.equals(stack.get(DataComponents.LODESTONE_TRACKER))) continue;
                if (target == null) {
                    target = nearestRotVault(level, inUndergarden(player, level));
                    if (target == null) break;
                    player.sendSystemMessage(Component.translatable("message.eternalblade.rot_compass.turned"));
                }
                stack.set(DataComponents.LODESTONE_TRACKER, pointingTo(target));
            }
        }
    }

    private static Component hint(String key) {
        return Component.translatable(key).withStyle(style -> style.withColor(ChatFormatting.GRAY).withItalic(false));
    }

    /** Where the player is in the Undergarden's coordinates: their own there, or scaled from where they are, as a portal would. */
    private static BlockPos inUndergarden(ServerPlayer player, ServerLevel undergarden) {
        if (player.level() == undergarden) return player.blockPosition();
        double scale = player.level().dimensionType().coordinateScale() / undergarden.dimensionType().coordinateScale();
        return BlockPos.containing(player.getX() * scale, -32, player.getZ() * scale);
    }

    /**
     * The Petra vault nearest pos, across: its door if it's built, or else the spot in the Infected Depths it'll be built
     * near (within 32 blocks). That region is noted as a vault site if it wasn't, so it's built once a player comes near.
     * Regions whose vault there was no room for are passed over. Null if no other region within {@link #COMPASS_RANGE} has
     * any Infected Depths.
     */
    private @Nullable BlockPos nearestRotVault(ServerLevel level, BlockPos pos) {
        int regionX = Math.floorDiv(pos.getX() >> 4, RotVault.REGION);
        int regionZ = Math.floorDiv(pos.getZ() >> 4, RotVault.REGION);
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        int foundRing = -1;
        Set<BlockPos> noRoom = new HashSet<>();
        for (Site site : sites) {
            if (site.kind() == VaultKind.ROT && site.built() && site.door().isEmpty()) noRoom.add(site.anchor());
        }
        for (int ring = 0; ring <= COMPASS_RANGE; ring++) {
            // A spot in the next ring out can still be nearer than one found in this ring, but none two rings out can.
            if (foundRing >= 0 && ring > foundRing + 1) break;
            for (int dx = -ring; dx <= ring; dx++) {
                for (int dz = -ring; dz <= ring; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != ring) continue;
                    BlockPos anchor = RotVault.anchor(level, regionX + dx, regionZ + dz);
                    if (anchor == null || noRoom.contains(anchor)) continue;
                    double distance = Math.pow(anchor.getX() - pos.getX(), 2) + Math.pow(anchor.getZ() - pos.getZ(), 2);
                    if (distance < bestDistance) {
                        best = anchor;
                        bestDistance = distance;
                        if (foundRing < 0) foundRing = ring;
                    }
                }
            }
        }
        if (best == null) return null;
        add(VaultKind.ROT, level.dimension(), Optional.empty(), best, new BoundingBox(best));
        String key = Site.key(VaultKind.ROT, level.dimension(), best);
        for (Site site : sites) {
            if (site.key().equals(key) && site.door().isPresent()) return site.door().get();
        }
        return best;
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

    /**
     * Builds a survey camp near the player: for a world whose ancient cities had their Archives built before the camps
     * were added, or for seeing what one looks like.
     */
    private static int surveyCamp(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.literal("Only a player can do that"));
            return 0;
        }
        BlockPos camp = SurveyCamp.near(player.level(), player.blockPosition().below(), player.getRandom());
        if (camp == null) {
            source.sendFailure(Component.literal("No floor for a camp near here"));
            return 0;
        }
        source.sendSuccess(() -> Component.literal("Built a survey camp at " + camp.toShortString()), true);
        return 1;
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
        // It counts as one of the world's vaults, as one built at a host would (its music, the vault list).
        VaultSites data = get(player.level().getServer());
        Site site = new Site(kind, player.level().dimension(), Optional.empty(), door, door, door, true, Optional.of(door));
        if (data.keys.add(site.key())) {
            data.sites.add(site);
            data.setDirty();
        }
        source.sendSuccess(() -> Component.literal("Built a " + id + " vault; its door is at " + door.toShortString()), true);
        return 1;
    }
}
