package dev.eternalblade.registry;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.block.HeartPedestalBlock;
import dev.eternalblade.block.MaelstromHeartBlock;
import dev.eternalblade.block.MiningTeleporterBlock;
import dev.eternalblade.block.ReactorCoreBlock;
import dev.eternalblade.block.StarDoorBlock;
import dev.eternalblade.block.VaultDoorBlock;
import dev.eternalblade.block.WaygateCoreBlock;
import dev.eternalblade.block.WaygatePortalBlock;
import dev.eternalblade.block.WaygateSocketBlock;
import dev.eternalblade.forge.EternalForgeBlock;
import dev.eternalblade.forge.ForgeCasingBlock;
import dev.eternalblade.forge.ForgePortBlock;
import dev.eternalblade.forge.ForgeStructure;
import dev.eternalblade.forge.RelicMountBlock;
import dev.eternalblade.relic.Relic;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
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

    // The Eternal Forge (see dev.eternalblade.forge.ForgeStructure): a 3×3×3 of these and a Block of Nether Star.
    public static final DeferredBlock<ForgeCasingBlock> FORGE_CASING = BLOCKS.registerBlock("forge_casing", ForgeCasingBlock::new,
            () -> forge(3));
    public static final DeferredBlock<RelicMountBlock> RELIC_MOUNT = BLOCKS.registerBlock("relic_mount", RelicMountBlock::new,
            () -> forge(7));
    public static final DeferredBlock<ForgePortBlock> FORGE_POWER_PORT = BLOCKS.registerBlock("forge_power_port",
            props -> new ForgePortBlock(ForgeStructure.Role.POWER, props), () -> forge(5));
    public static final DeferredBlock<ForgePortBlock> FORGE_INPUT_HATCH = BLOCKS.registerBlock("forge_input_hatch",
            props -> new ForgePortBlock(ForgeStructure.Role.INPUT, props), () -> forge(5));
    public static final DeferredBlock<ForgePortBlock> FORGE_OUTPUT_HATCH = BLOCKS.registerBlock("forge_output_hatch",
            props -> new ForgePortBlock(ForgeStructure.Role.OUTPUT, props), () -> forge(5));
    public static final DeferredBlock<EternalForgeBlock> ETERNAL_FORGE = BLOCKS.registerBlock("eternal_forge", EternalForgeBlock::new,
            () -> forge(9));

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
