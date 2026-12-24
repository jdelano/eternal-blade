package dev.eternalblade.registry;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.power.PowerSourceBlock;
import dev.eternalblade.power.UplinkBlock;
import dev.eternalblade.block.ArchiveLockBlock;
import dev.eternalblade.block.HeartPedestalBlock;
import dev.eternalblade.block.FoldPortalBlock;
import dev.eternalblade.block.MaelstromHeartBlock;
import dev.eternalblade.block.MeridianHatchBlock;
import dev.eternalblade.block.MiningTeleporterBlock;
import dev.eternalblade.block.ReactorCoreBlock;
import dev.eternalblade.block.StarDoorBlock;
import dev.eternalblade.block.StasisFieldBlock;
import dev.eternalblade.block.VaultDoorBlock;
import dev.eternalblade.breach.BreachStabilizerBlock;
import dev.eternalblade.fold.FoldGateBlock;
import dev.eternalblade.block.WaygateCoreBlock;
import dev.eternalblade.block.WaygatePortalBlock;
import dev.eternalblade.block.WaygateSocketBlock;
import dev.eternalblade.forge.EternalForgeBlock;
import dev.eternalblade.forge.ForgeCasingBlock;
import dev.eternalblade.forge.ForgeInterfaceBlock;
import dev.eternalblade.forge.ForgePortBlock;
import dev.eternalblade.forge.ForgeStructure;
import dev.eternalblade.forge.RelicMountBlock;
import dev.eternalblade.furnace.EterniumFurnaceBlock;
import dev.eternalblade.relic.Relic;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(EternalBlade.MODID);

    /** Meridian stone can't be broken, like bedrock: the vault walls (and later the Fold arena) are made of it. */
    public static final DeferredBlock<Block> MERIDIAN_STONE = BLOCKS.registerSimpleBlock("meridian_stone", ModBlocks::unbreakable);
    public static final DeferredBlock<Block> MERIDIAN_BRICKS = BLOCKS.registerSimpleBlock("meridian_bricks", ModBlocks::unbreakable);

    public static final Map<Relic, DeferredBlock<VaultDoorBlock>> VAULT_DOORS = new EnumMap<>(Relic.class);

    public static final DeferredBlock<Block> ETERNIUM_BLOCK = BLOCKS.registerSimpleBlock("eternium_block",
            () -> metal(MapColor.COLOR_CYAN));
    public static final DeferredBlock<Block> COMPRESSED_ETERNIUM_BLOCK = BLOCKS.registerSimpleBlock("compressed_eternium_block",
            () -> metal(MapColor.COLOR_CYAN).strength(100.0f, 2400.0f));
    public static final DeferredBlock<Block> NETHER_STAR_BLOCK = BLOCKS.registerSimpleBlock("nether_star_block",
            () -> metal(MapColor.SNOW).lightLevel(state -> 10));
    public static final DeferredBlock<Block> COMPRESSED_NETHER_STAR_BLOCK = BLOCKS.registerSimpleBlock("compressed_nether_star_block",
            () -> metal(MapColor.SNOW).strength(100.0f, 2400.0f).lightLevel(state -> 15));

    /** Takes players to the mining dimension and back (see {@link dev.eternalblade.world.MiningDimension}). */
    public static final DeferredBlock<MiningTeleporterBlock> MINING_TELEPORTER = BLOCKS.registerBlock("mining_teleporter",
            MiningTeleporterBlock::new, () -> BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .requiresCorrectToolForDrops()
                    .strength(5.0f, 6.0f)
                    .lightLevel(state -> 7)
                    .noOcclusion()
                    .sound(SoundType.METAL));

    /** The sealed door of the bunker's reactor hall, which a Nether Star opens (see {@link dev.eternalblade.vault.BunkerVault}). */
    public static final DeferredBlock<StarDoorBlock> STAR_DOOR = BLOCKS.registerBlock("star_door", StarDoorBlock::new,
            () -> unbreakable().noOcclusion().sound(SoundType.METAL));
    /** The bunker reactor's core, still running: it keeps the hall radioactive. */
    public static final DeferredBlock<ReactorCoreBlock> REACTOR_CORE = BLOCKS.registerBlock("reactor_core", ReactorCoreBlock::new,
            () -> unbreakable().mapColor(MapColor.COLOR_LIGHT_GREEN).lightLevel(state -> 15).sound(SoundType.METAL));

    /** The Waygate's ring (see {@link dev.eternalblade.halcyon.WaygateRing}): Meridian work, so it can't be broken. */
    public static final DeferredBlock<Block> WAYGATE_FRAME = BLOCKS.registerSimpleBlock("waygate_frame",
            () -> unbreakable().mapColor(MapColor.COLOR_PURPLE).lightLevel(state -> 4).sound(SoundType.AMETHYST));
    /** What a Waygate Core sits on, beside the ring. */
    public static final DeferredBlock<WaygateSocketBlock> WAYGATE_SOCKET = BLOCKS.registerBlock("waygate_socket", WaygateSocketBlock::new,
            () -> unbreakable().noOcclusion());
    /** The Waygate's heart, which the player makes; it can be picked back up. */
    public static final DeferredBlock<WaygateCoreBlock> WAYGATE_CORE = BLOCKS.registerBlock("waygate_core", WaygateCoreBlock::new,
            () -> BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .requiresCorrectToolForDrops()
                    .strength(5.0f, 1200.0f)
                    .lightLevel(state -> 10)
                    .noOcclusion()
                    .pushReaction(PushReaction.BLOCK)
                    .sound(SoundType.NETHERITE_BLOCK));
    /** The light in an open Waygate's ring. */
    public static final DeferredBlock<WaygatePortalBlock> WAYGATE_PORTAL = BLOCKS.registerBlock("waygate_portal", WaygatePortalBlock::new,
            () -> unbreakable().mapColor(MapColor.COLOR_PURPLE).noCollision().noOcclusion().lightLevel(state -> 11)
                    .sound(SoundType.GLASS).forceSolidOff());

    /** The broken hull of the engine that became Entropy, cracked through with its light (see {@link dev.eternalblade.halcyon.Maelstrom}). */
    public static final DeferredBlock<Block> MAELSTROM_HULL = BLOCKS.registerSimpleBlock("maelstrom_hull",
            () -> unbreakable().mapColor(MapColor.COLOR_BLACK).lightLevel(state -> 7).sound(SoundType.NETHERITE_BLOCK));
    /** The engine's heart, inside the hull: the ring of hull circles it. A player wearing the Stormeye Anchor can tear it out. */
    public static final DeferredBlock<MaelstromHeartBlock> MAELSTROM_HEART = BLOCKS.registerBlock("maelstrom_heart", MaelstromHeartBlock::new,
            () -> unbreakable().mapColor(MapColor.COLOR_PURPLE).lightLevel(state -> 15).sound(SoundType.NETHERITE_BLOCK));
    /** Where the engine's heart goes, outside Ilse Marrow's vault door: the door stays shut until it's there. */
    public static final DeferredBlock<HeartPedestalBlock> HEART_PEDESTAL = BLOCKS.registerBlock("heart_pedestal", HeartPedestalBlock::new,
            () -> unbreakable().mapColor(MapColor.TERRACOTTA_GRAY).noOcclusion().sound(SoundType.TUFF_BRICKS)
                    .lightLevel(state -> state.getValue(HeartPedestalBlock.HEART) ? 12 : 0));
    /** The sculk lock before Dov Arkell's vault door: the door opens once a Warden Tendril is set in it. */
    public static final DeferredBlock<ArchiveLockBlock> ARCHIVE_LOCK = BLOCKS.registerBlock("archive_lock", ArchiveLockBlock::new,
            () -> unbreakable().mapColor(MapColor.DEEPSLATE).noOcclusion().sound(SoundType.DEEPSLATE_BRICKS)
                    .lightLevel(state -> state.getValue(ArchiveLockBlock.TENDRIL) ? 6 : 0));
    /** The hatch in Ada Vane's workshop floor, over the ladder to her bunker: sealed until the Fold Coordinates come. */
    public static final DeferredBlock<MeridianHatchBlock> MERIDIAN_HATCH = BLOCKS.registerBlock("meridian_hatch", MeridianHatchBlock::new,
            () -> unbreakable().mapColor(MapColor.COLOR_GRAY).noOcclusion());

    // The Fold (see dev.eternalblade.fold.Fold): Entropy's stone, which nothing can break, and Ada's lock and cell.
    /** The Fold's ground: dark stone, split with violet light. */
    public static final DeferredBlock<Block> FOLD_STONE = BLOCKS.registerSimpleBlock("fold_stone",
            () -> unbreakable().mapColor(MapColor.COLOR_BLACK).sound(SoundType.DEEPSLATE));
    /** The same stone cut into blocks: the Fold's towers and ruins. */
    public static final DeferredBlock<Block> FOLD_BRICKS = BLOCKS.registerSimpleBlock("fold_bricks",
            () -> unbreakable().mapColor(MapColor.COLOR_BLACK));
    /** Stairs of the same blocks, up the Outer Fold's towers. */
    public static final DeferredBlock<StairBlock> FOLD_BRICK_STAIRS = BLOCKS.registerBlock("fold_brick_stairs",
            properties -> new StairBlock(FOLD_BRICKS.get().defaultBlockState(), properties),
            () -> unbreakable().mapColor(MapColor.COLOR_BLACK));
    /** Sandy gold tiles with glowing studs: the floors of the Outer Fold's towers, easy to tell from their dark walls. */
    public static final DeferredBlock<Block> FOLD_TILES = BLOCKS.registerSimpleBlock("fold_tiles",
            () -> unbreakable().mapColor(MapColor.SAND).lightLevel(state -> 7));
    /** The stone split wide open, its light pouring out. */
    public static final DeferredBlock<Block> FOLD_RIFT = BLOCKS.registerSimpleBlock("fold_rift",
            () -> unbreakable().mapColor(MapColor.COLOR_PURPLE).lightLevel(state -> 9).sound(SoundType.DEEPSLATE));
    /** Ada's lock, on the Fold's side: Eternium, which Entropy can't unmake or pass, round the way home. */
    public static final DeferredBlock<Block> SEALED_ETERNIUM_FRAME = BLOCKS.registerSimpleBlock("sealed_eternium_frame",
            () -> unbreakable().mapColor(MapColor.COLOR_CYAN).lightLevel(state -> 3).sound(SoundType.NETHERITE_BLOCK));
    /** The field strung across Ada's lock: walking into it goes home. */
    public static final DeferredBlock<FoldPortalBlock> FOLD_PORTAL = BLOCKS.registerBlock("fold_portal", FoldPortalBlock::new,
            () -> unbreakable().mapColor(MapColor.COLOR_PURPLE).noCollision().noOcclusion().lightLevel(state -> 11)
                    .sound(SoundType.GLASS).forceSolidOff());
    /** Ada's Breach Stabilizer (see dev.eternalblade.breach): it opens a crack into the Fold, on the Moon. */
    public static final DeferredBlock<BreachStabilizerBlock> BREACH_STABILIZER = BLOCKS.registerBlock("breach_stabilizer", BreachStabilizerBlock::new,
            () -> BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .requiresCorrectToolForDrops()
                    .strength(5.0f, 1200.0f)
                    .pushReaction(PushReaction.BLOCK)
                    .lightLevel(state -> state.getValue(BreachStabilizerBlock.ACTIVE) ? 13 : 5)
                    .sound(SoundType.NETHERITE_BLOCK));
    /** The Fold Gate's frame: Eternium, which Entropy can't unmake or pass (see dev.eternalblade.fold.FoldGateFrame). */
    public static final DeferredBlock<Block> ETERNIUM_FRAME = BLOCKS.registerSimpleBlock("eternium_frame",
            () -> metal(MapColor.COLOR_CYAN).strength(5.0f, 1200.0f).pushReaction(PushReaction.BLOCK).lightLevel(state -> 3));
    /** The Fold Gate's controller: one block of the frame, with the card slot and the power going in. Its lens lights while the Gate is open. */
    public static final DeferredBlock<FoldGateBlock> FOLD_GATE_CONTROLLER = BLOCKS.registerBlock("fold_gate_controller", FoldGateBlock::new,
            () -> metal(MapColor.COLOR_CYAN).strength(5.0f, 1200.0f).pushReaction(PushReaction.BLOCK)
                    .lightLevel(state -> state.getValue(FoldGateBlock.OPEN) ? 12 : 3));
    /** The walls of Ada's stasis cell: solid light. */
    public static final DeferredBlock<StasisFieldBlock> STASIS_FIELD = BLOCKS.registerBlock("stasis_field", StasisFieldBlock::new,
            () -> unbreakable().mapColor(MapColor.COLOR_LIGHT_BLUE).noOcclusion().lightLevel(state -> 12).sound(SoundType.GLASS)
                    .isViewBlocking((state, level, pos) -> false).isSuffocating((state, level, pos) -> false)
                    .isRedstoneConductor((state, level, pos) -> false));

    // The Eternal Forge (see dev.eternalblade.forge.ForgeStructure): a 3×3×3 of these and a Block of Nether Star.
    public static final DeferredBlock<ForgeCasingBlock> FORGE_CASING = BLOCKS.registerBlock("forge_casing", ForgeCasingBlock::new,
            () -> forge(3));
    public static final DeferredBlock<RelicMountBlock> RELIC_MOUNT = BLOCKS.registerBlock("relic_mount", RelicMountBlock::new,
            () -> forge(7));
    public static final DeferredBlock<ForgePortBlock> FORGE_POWER_PORT = BLOCKS.registerBlock("forge_power_port",
            props -> new ForgePortBlock(ForgeStructure.Role.POWER, props), () -> forge(5));
    public static final DeferredBlock<ForgeInterfaceBlock> FORGE_INTERFACE = BLOCKS.registerBlock("forge_interface",
            ForgeInterfaceBlock::new, () -> forge(5));
    public static final DeferredBlock<EternalForgeBlock> ETERNAL_FORGE = BLOCKS.registerBlock("eternal_forge", EternalForgeBlock::new,
            () -> forge(9));

    /** The Eternium Furnace (dev.eternalblade.furnace): Iron Furnaces' furnace, a full stack a tick, no fuel. */
    public static final DeferredBlock<EterniumFurnaceBlock> ETERNIUM_FURNACE = BLOCKS.registerBlock("eternium_furnace",
            EterniumFurnaceBlock::new, () -> BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.NETHERITE_BLOCK));

    /** The Eternium Generator and the Meridian Engine: power from nothing, pushed out on every side (dev.eternalblade.power). */
    public static final DeferredBlock<PowerSourceBlock> ETERNIUM_GENERATOR = BLOCKS.registerBlock("eternium_generator",
            props -> new PowerSourceBlock(PowerSourceBlock.GENERATOR_RATE, props), ModBlocks::powerSource);
    public static final DeferredBlock<PowerSourceBlock> MERIDIAN_ENGINE = BLOCKS.registerBlock("meridian_engine",
            props -> new PowerSourceBlock(PowerSourceBlock.UNLIMITED, props), ModBlocks::powerSource);

    /** The Uplink: takes FE and sends it to its owner's reserve, for the Dynamo Heart (dev.eternalblade.power). */
    public static final DeferredBlock<UplinkBlock> UPLINK = BLOCKS.registerBlock("uplink", UplinkBlock::new,
            () -> BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .requiresCorrectToolForDrops()
                    .strength(5.0f, 1200.0f)
                    .pushReaction(PushReaction.BLOCK)
                    .lightLevel(state -> 9)
                    .sound(SoundType.NETHERITE_BLOCK));

    private static BlockBehaviour.Properties powerSource() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_BLACK)
                .requiresCorrectToolForDrops()
                .strength(5.0f, 1200.0f)
                .pushReaction(PushReaction.BLOCK)
                .lightLevel(state -> 12)
                .sound(SoundType.NETHERITE_BLOCK);
    }

    static {
        for (Relic relic : Relic.values()) {
            VAULT_DOORS.put(relic, BLOCKS.registerBlock("vault_door_" + relic.chapter(),
                    props -> new VaultDoorBlock(relic, props),
                    () -> unbreakable().noOcclusion().sound(SoundType.METAL)));
        }
    }

    private ModBlocks() {}

    private static BlockBehaviour.Properties unbreakable() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_GRAY)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .strength(-1.0f, 3600000.0f)
                .noLootTable()
                .isValidSpawn((state, level, pos, type) -> false)
                .pushReaction(PushReaction.BLOCK)
                .sound(SoundType.DEEPSLATE_BRICKS);
    }

    /** The Forge's parts: tough and blast-proof like netherite, quick to take down with a pickaxe; lit once the Forge is whole. */
    private static BlockBehaviour.Properties forge(int light) {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_BLACK)
                .requiresCorrectToolForDrops()
                .strength(5.0f, 1200.0f)
                .pushReaction(PushReaction.BLOCK)
                .lightLevel(state -> state.getValue(ForgeStructure.FORMED) ? light : 0)
                .sound(SoundType.NETHERITE_BLOCK);
    }

    private static BlockBehaviour.Properties metal(MapColor color) {
        return BlockBehaviour.Properties.of()
                .mapColor(color)
                .requiresCorrectToolForDrops()
                .strength(50.0f, 1200.0f)
                .sound(SoundType.NETHERITE_BLOCK);
    }
}
