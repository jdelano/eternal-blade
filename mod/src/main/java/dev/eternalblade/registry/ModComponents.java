package dev.eternalblade.registry;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.map.MapChart;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModComponents {
    public static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, EternalBlade.MODID);

    /** On an explorer map from loot that hasn't been charted yet: what it should point to. See {@link dev.eternalblade.map.MapCharting}. */
    public static final Supplier<DataComponentType<MapChart>> MAP_CHART = COMPONENTS.registerComponentType("map_chart",
            builder -> builder.persistent(MapChart.CODEC).networkSynchronized(MapChart.STREAM_CODEC));

    private ModComponents() {}
}
