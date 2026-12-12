package dev.eternalblade.registry;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.block.entity.MaelstromHeartBlockEntity;
import dev.eternalblade.breach.BreachStabilizerBlockEntity;
import dev.eternalblade.block.entity.WaygateCoreBlockEntity;
import dev.eternalblade.fold.FoldGateBlockEntity;
import dev.eternalblade.forge.EternalForgeBlockEntity;
import dev.eternalblade.forge.ForgePortBlock;
import dev.eternalblade.forge.RelicMountBlockEntity;
import dev.eternalblade.furnace.EterniumFurnaceBlockEntity;
import dev.eternalblade.power.PowerSourceBlockEntity;
import dev.eternalblade.power.UplinkBlockEntity;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.transfer.item.WorldlyContainerWrapper;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, EternalBlade.MODID);

    public static final Supplier<BlockEntityType<EterniumFurnaceBlockEntity>> ETERNIUM_FURNACE = BLOCK_ENTITIES.register("eternium_furnace",
            () -> new BlockEntityType<>(EterniumFurnaceBlockEntity::new, ModBlocks.ETERNIUM_FURNACE.get()));

    public static final Supplier<BlockEntityType<WaygateCoreBlockEntity>> WAYGATE_CORE = BLOCK_ENTITIES.register("waygate_core",
            () -> new BlockEntityType<>(WaygateCoreBlockEntity::new, ModBlocks.WAYGATE_CORE.get()));

    public static final Supplier<BlockEntityType<MaelstromHeartBlockEntity>> MAELSTROM_HEART = BLOCK_ENTITIES.register("maelstrom_heart",
            () -> new BlockEntityType<>(MaelstromHeartBlockEntity::new, ModBlocks.MAELSTROM_HEART.get()));

    public static final Supplier<BlockEntityType<RelicMountBlockEntity>> RELIC_MOUNT = BLOCK_ENTITIES.register("relic_mount",
            () -> new BlockEntityType<>(RelicMountBlockEntity::new, ModBlocks.RELIC_MOUNT.get()));

    public static final Supplier<BlockEntityType<EternalForgeBlockEntity>> ETERNAL_FORGE = BLOCK_ENTITIES.register("eternal_forge",
            () -> new BlockEntityType<>(EternalForgeBlockEntity::new, ModBlocks.ETERNAL_FORGE.get()));

    public static final Supplier<BlockEntityType<PowerSourceBlockEntity>> POWER_SOURCE = BLOCK_ENTITIES.register("power_source",
            () -> new BlockEntityType<>(PowerSourceBlockEntity::new, ModBlocks.ETERNIUM_GENERATOR.get(), ModBlocks.MERIDIAN_ENGINE.get()));
    public static final Supplier<BlockEntityType<UplinkBlockEntity>> UPLINK = BLOCK_ENTITIES.register("uplink",
            () -> new BlockEntityType<>(UplinkBlockEntity::new, ModBlocks.UPLINK.get()));
    public static final Supplier<BlockEntityType<BreachStabilizerBlockEntity>> BREACH_STABILIZER = BLOCK_ENTITIES.register("breach_stabilizer",
            () -> new BlockEntityType<>(BreachStabilizerBlockEntity::new, ModBlocks.BREACH_STABILIZER.get()));
    public static final Supplier<BlockEntityType<FoldGateBlockEntity>> FOLD_GATE = BLOCK_ENTITIES.register("fold_gate",
            () -> new BlockEntityType<>(FoldGateBlockEntity::new, ModBlocks.FOLD_GATE_CONTROLLER.get()));

    private ModBlockEntities() {}

    public static void register(IEventBus modBus) {
        BLOCK_ENTITIES.register(modBus);
        modBus.addListener(ModBlockEntities::onRegisterCapabilities);
    }

    /**
     * The Waygate Core takes power on every side. A whole Eternal Forge takes power through its Power Port, and takes its
     * ingredients and gives up what it made through its Interface, on every side of each.
     * The Uplink, the Fold Gate Controller and the Breach Stabilizer take power on every side; the Eternium Generator and
     * the Meridian Engine give it on every side.
     */
    private static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.Energy.BLOCK, WAYGATE_CORE.get(), (core, side) -> core.energy());
        // As Iron Furnaces does for its own furnaces: its sided inventory for pipes and hoppers, and its FE buffer.
        event.registerBlockEntity(Capabilities.Item.BLOCK, ETERNIUM_FURNACE.get(), WorldlyContainerWrapper::new);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ETERNIUM_FURNACE.get(), (furnace, side) -> furnace.energyStorage);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, UPLINK.get(), (uplink, side) -> uplink.energy());
        event.registerBlockEntity(Capabilities.Energy.BLOCK, POWER_SOURCE.get(), (source, side) -> source.energy());
        event.registerBlockEntity(Capabilities.Energy.BLOCK, FOLD_GATE.get(), (gate, side) -> gate.energy());
        event.registerBlockEntity(Capabilities.Energy.BLOCK, BREACH_STABILIZER.get(), (stabilizer, side) -> stabilizer.energy());
        event.registerBlock(Capabilities.Energy.BLOCK, (level, pos, state, be, side) -> {
            EternalForgeBlockEntity forge = ForgePortBlock.forge(level, pos, state);
            return forge == null ? null : forge.energy();
        }, ModBlocks.FORGE_POWER_PORT.get());
        event.registerBlock(Capabilities.Item.BLOCK, (level, pos, state, be, side) -> {
            EternalForgeBlockEntity forge = ForgePortBlock.forge(level, pos, state);
            return forge == null ? null : forge.interfaceHandler();
        }, ModBlocks.FORGE_INTERFACE.get());
    }
}
