package dev.eternalblade.registry;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.block.MiningTeleporterBlock;
import dev.eternalblade.block.ReactorCoreBlock;
import dev.eternalblade.block.StarDoorBlock;
import dev.eternalblade.block.VaultDoorBlock;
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

    private static BlockBehaviour.Properties metal(MapColor color) {
        return BlockBehaviour.Properties.of()
                .mapColor(color)
                .requiresCorrectToolForDrops()
                .strength(50.0f, 1200.0f)
                .sound(SoundType.NETHERITE_BLOCK);
    }
}
