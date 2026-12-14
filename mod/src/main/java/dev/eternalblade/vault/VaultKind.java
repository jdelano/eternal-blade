package dev.eternalblade.vault;

import dev.eternalblade.relic.Relic;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.storage.loot.LootTable;
import org.jspecify.annotations.Nullable;

/**
 * The Meridian vaults, one for each chapter whose vault is hidden in a structure of this world, and what each is
 * built under. Chapter 7's is in the Maelstrom on Halcyon and is built with it; chapter 8's is Ada's bunker, under her
 * workshop on the Moon, and is built with that.
 */
public enum VaultKind {
    /** Corin Hale's, under an ocean monument's core room. */
    MONUMENT(Relic.TIDEWALKERS_ASTROLABE, 32, MonumentVault::build, "minecraft:monument"),
    /** Petra Quill's, in the Undergarden's Infected Depths (which aren't a structure: see {@link RotVault#anchor}). */
    ROT(Relic.PURITY_CENSER, 64, RotVault::build),
    /** Mirela Ost's, a secret room under a woodland mansion. */
    MANSION(Relic.LAST_BREATH_LOCKET, 40, MansionVault::build, "minecraft:mansion"),
    /** Tobias Krell's, sunk in a lava cistern below a Nether fortress. */
    FORTRESS(Relic.EMBER_CORE, 24, FortressVault::build, "minecraft:fortress"),
    /** Sefa Lind's, on a floating island over a dragon's roost. */
    ROOST(Relic.SKYWARD_GYROSCOPE, 24, RoostVault::build,
            "iceandfire:fire_dragon_roost", "iceandfire:ice_dragon_roost", "iceandfire:lightning_dragon_roost"),
    /** Oren Vask's, at the end of a bunker below a Dungeon Crawl dungeon. */
    BUNKER(Relic.LEADHEART_FILTER, 56, BunkerVault::build, "dungeoncrawl:dungeon"),
    /** Dov Arkell's Archive, under an ancient city. */
    ARCHIVE(Relic.LUMEN_LENS, 48, ArchiveVault::build, "minecraft:ancient_city"),
    /** Ilse Marrow's, under the engine's wreck at the Maelstrom's eye; built with the Maelstrom, not by {@link VaultSites}. */
    MAELSTROM(Relic.STORMEYE_ANCHOR, 40, MaelstromVault::build),
    /** Ada Vane's bunker, under her workshop on the Moon; built with the workshop ({@code breach.WorkshopBuilder}). */
    WORKSHOP(Relic.DYNAMO_HEART, 24, WorkshopVault::build);

    /** Where to build a vault, and what with. */
    record Host(ServerLevel level, @Nullable StructureStart start, @Nullable Identifier structure, BlockPos anchor,
                @Nullable Direction facing, RandomSource random) {}

    @FunctionalInterface
    interface Builder {
        /**
         * Builds the vault and its way in, and returns where its door is. With no structure start (the {@code here}
         * command), builds at the anchor: the block the player stands on, the way in facing the way they look.
         */
        @Nullable BlockPos build(Host host);
    }

    /** How wide a host's part to load before building: more than this and a player would have to stand right on it. */
    private static final int MAX_FOCUS = 160;

    private final Relic relic;
    private final int reach;
    private final Builder builder;
    private final List<Identifier> hosts;

    VaultKind(Relic relic, int reach, Builder builder, String... hosts) {
        this.relic = relic;
        this.reach = reach;
        this.builder = builder;
        this.hosts = Arrays.stream(hosts).map(Identifier::parse).toList();
    }

    public Relic relic() {
        return relic;
    }

    public int chapter() {
        return relic.chapter();
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** How far past the host's focus the vault and its way in may reach. */
    int reach() {
        return reach;
    }

    Builder builder() {
        return builder;
    }

    ResourceKey<LootTable> loot() {
        return Rooms.loot("chests/vault_" + chapter());
    }

    /**
     * Builds this vault with its stairs coming up through the floor block at anchor, heading down toward back; returns
     * where its door is. For places the companion mod builds itself, like the Maelstrom.
     */
    public @Nullable BlockPos buildAt(ServerLevel level, BlockPos anchor, @Nullable Direction back, RandomSource random) {
        return builder.build(new Host(level, null, null, anchor, back, random));
    }

    static @Nullable VaultKind byId(String id) {
        for (VaultKind kind : values()) {
            if (kind.id().equals(id)) return kind;
        }
        return null;
    }

    static @Nullable VaultKind hostedBy(Identifier structure) {
        for (VaultKind kind : values()) {
            if (kind.hosts.contains(structure)) return kind;
        }
        return null;
    }

    /** The part of the host the vault is built under, which has to be loaded (give or take its reach) to build it. */
    BoundingBox focus(StructureStart start) {
        BoundingBox box = switch (this) {
            case FORTRESS, ARCHIVE -> start.getPieces().getFirst().getBoundingBox();
            default -> start.getBoundingBox();
        };
        if (box.getXSpan() <= MAX_FOCUS && box.getZSpan() <= MAX_FOCUS) return box;
        BlockPos center = box.getCenter();
        int half = MAX_FOCUS / 2;
        return new BoundingBox(center.getX() - half, box.minY(), center.getZ() - half, center.getX() + half, box.maxY(), center.getZ() + half);
    }
}
