package dev.eternalblade.registry;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.map.MapChart;
import com.mojang.serialization.Codec;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModComponents {
    public static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, EternalBlade.MODID);

    /** On an explorer map from loot that hasn't been charted yet: what it should point to. See {@link dev.eternalblade.map.MapCharting}. */
    public static final Supplier<DataComponentType<MapChart>> MAP_CHART = COMPONENTS.registerComponentType("map_chart",
            builder -> builder.persistent(MapChart.CODEC).networkSynchronized(MapChart.STREAM_CODEC));

    /** On the Eternal Chestplate: the FE in the Eternal Armor's shield. See {@link dev.eternalblade.armor.EternalShield}. */
    public static final Supplier<DataComponentType<Long>> SHIELD = COMPONENTS.registerComponentType("shield",
            builder -> builder.persistent(Codec.LONG).networkSynchronized(ByteBufCodecs.VAR_LONG));

    /** On the rest of the Eternal gear (Crown, leggings, boots, Blade): the FE it holds. See {@link dev.eternalblade.power.GearPower}. */
    public static final Supplier<DataComponentType<Long>> ENERGY = COMPONENTS.registerComponentType("energy",
            builder -> builder.persistent(Codec.LONG).networkSynchronized(ByteBufCodecs.VAR_LONG));

    private ModComponents() {}
}
