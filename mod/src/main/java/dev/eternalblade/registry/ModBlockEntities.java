package dev.eternalblade.registry;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.block.entity.MaelstromHeartBlockEntity;
import dev.eternalblade.block.entity.WaygateCoreBlockEntity;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, EternalBlade.MODID);

    public static final Supplier<BlockEntityType<WaygateCoreBlockEntity>> WAYGATE_CORE = BLOCK_ENTITIES.register("waygate_core",
            () -> new BlockEntityType<>(WaygateCoreBlockEntity::new, ModBlocks.WAYGATE_CORE.get()));

    public static final Supplier<BlockEntityType<MaelstromHeartBlockEntity>> MAELSTROM_HEART = BLOCK_ENTITIES.register("maelstrom_heart",
            () -> new BlockEntityType<>(MaelstromHeartBlockEntity::new, ModBlocks.MAELSTROM_HEART.get()));

    private ModBlockEntities() {}

    public static void register(IEventBus modBus) {
        BLOCK_ENTITIES.register(modBus);
        modBus.addListener(ModBlockEntities::onRegisterCapabilities);
    }

    /** The Waygate Core takes power on every side. */
    private static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.Energy.BLOCK, WAYGATE_CORE.get(), (core, side) -> core.energy());
    }
}
