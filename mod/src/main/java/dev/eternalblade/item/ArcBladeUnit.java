package dev.eternalblade.item;

import com.mojang.serialization.Codec;
import dev.eternalblade.EternalBlade;
import dev.eternalblade.registry.ModComponents;
import dev.eternalblade.registry.ModItems;
import java.util.function.Supplier;
import mekanism.api.MekanismAPI;
import mekanism.api.gear.IModule;
import mekanism.api.gear.IModuleContainer;
import mekanism.api.gear.IModuleHelper;
import mekanism.api.gear.ModuleData;
import mekanism.common.content.gear.ModuleContainer;
import mekanism.common.content.gear.ModuleHelper;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The Arc Blade Unit: the Mekanism module, fitted to the Eternal Blade at the Modification Station, that throws its Arc
 * Blades. The Blade throws one only with a unit installed and enabled, and they stack: each one more shortens the rest
 * between throws ({@link #cooldown}), {@value #MAX} at most. Only the Blade takes it ({@link EternalMekaTool}).
 *
 * <p>Every Blade comes with one: the Forge fits one to a Blade it forges, and a Blade that has never had one (one forged
 * before the unit existed, or taken from the creative tab) is given one the first time it's in a player's inventory.
 * One taken out stays out.
 */
public final class ArcBladeUnit {
    /** The most units a Blade takes. */
    public static final int MAX = 4;

    public static final DeferredRegister<ModuleData<?>> MODULES = DeferredRegister.create(MekanismAPI.MODULE_REGISTRY_NAME, EternalBlade.MODID);
    public static final DeferredItem<Item> ITEM = ModItems.ITEMS.registerItem("arc_blade_unit",
            props -> IModuleHelper.INSTANCE.createModuleItem(() -> ArcBladeUnit.MODULE, props),
            () -> new Item.Properties().rarity(Rarity.EPIC).fireResistant());
    public static final DeferredHolder<ModuleData<?>, ModuleData<?>> MODULE = MODULES.register("arc_blade_unit",
            () -> new ModuleData<>(ModuleData.ModuleDataBuilder.marker(ITEM).maxStackSize(MAX)));
    /** On a Blade: whether it has been given its first unit, so one taken out isn't given back. */
    public static final Supplier<DataComponentType<Boolean>> FITTED = ModComponents.COMPONENTS.registerComponentType("arc_blade_fitted",
            builder -> builder.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));

    private ArcBladeUnit() {}

    public static void register(IEventBus modBus) {
        MODULES.register(modBus);
    }

    /** The units installed in {@code blade}, if they're enabled; 0 if they're switched off or there are none. */
    public static int units(ItemStack blade) {
        IModuleContainer container = IModuleHelper.INSTANCE.getModuleContainer(blade);
        if (container == null) return 0;
        IModule<?> module = container.getIfEnabled(MODULE);
        return module == null ? 0 : module.getInstalledCount();
    }

    /** Ticks between Arc Blades with {@code units} installed: {@link EternalBladeItem#ARC_COOLDOWN} shared out among them. */
    public static int cooldown(int units) {
        return Math.round((float) EternalBladeItem.ARC_COOLDOWN / Math.max(1, units));
    }

    /** Gives a Blade its first unit, once: none if it has had one, or already has one. */
    public static void fitFirst(ItemStack blade, HolderLookup.Provider registries) {
        if (blade.getOrDefault(FITTED, false)) return;
        ModuleContainer container = ModuleHelper.get().getModuleContainer(blade);
        if (container == null) return;
        if (container.installedCount(MODULE.value()) == 0) container.addModule(registries, blade, MODULE, 1);
        blade.set(FITTED, true);
    }
}
