package dev.eternalblade.compat.mekanism;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.registry.ModItems;
import mekanism.api.MekanismAPI;
import mekanism.api.MekanismIMC;
import mekanism.api.gear.IModule;
import mekanism.api.gear.IModuleContainer;
import mekanism.api.gear.IModuleHelper;
import mekanism.api.gear.ModuleData;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.InterModEnqueueEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The Space Module: a MekaSuit module that fits every piece of the suit. With one installed and enabled in all four
 * pieces, the suit breathes where Stellaris has no air, on its own power. Stellaris checks for air once a second and,
 * finding none and no Space Suit with oxygen, hurts the wearer with {@code stellaris:oxygen_deprivation}; the suit
 * pays {@link #ENERGY_PER_BREATH} for each of those checks instead, twice that while sprinting (Stellaris's own
 * Space Suit uses twice the oxygen then), from whichever piece holds the most. A suit with too little left suffocates
 * like anyone else, which matters in the Breach, where Entropy drains worn gear.
 *
 * <p>Everything here touches Mekanism's API, so {@link EternalBlade} loads this class only when Mekanism is loaded.
 */
public final class SpaceModule {
    /** Joules for each breath, about one a second. A MekaSuit piece with no Energy Units holds 16 MJ. */
    public static final long ENERGY_PER_BREATH = 4_000;

    public static final ResourceKey<DamageType> OXYGEN_DEPRIVATION = ResourceKey.create(Registries.DAMAGE_TYPE,
            Identifier.fromNamespaceAndPath("stellaris", "oxygen_deprivation"));
    private static final EquipmentSlot[] PIECES = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    public static final DeferredRegister<ModuleData<?>> MODULES = DeferredRegister.create(MekanismAPI.MODULE_REGISTRY_NAME, EternalBlade.MODID);
    public static final DeferredItem<Item> ITEM = ModItems.ITEMS.registerItem("space_module",
            props -> IModuleHelper.INSTANCE.createModuleItem(SpaceModule::holder, props),
            () -> new Item.Properties().rarity(Rarity.EPIC));
    public static final DeferredHolder<ModuleData<?>, ModuleData<?>> MODULE = MODULES.register("space_module",
            () -> new ModuleData<>(ModuleData.ModuleDataBuilder.marker(ITEM)));

    private SpaceModule() {}

    public static void register(IEventBus modBus) {
        MODULES.register(modBus);
        modBus.addListener(SpaceModule::sendIMC);
        NeoForge.EVENT_BUS.addListener(SpaceModule::onIncomingDamage);
    }

    private static Holder<ModuleData<?>> holder() {
        return MODULE;
    }

    /** Lets the module go in the MekaSuit's helmet, bodyarmor, pants and boots. */
    private static void sendIMC(InterModEnqueueEvent event) {
        MekanismIMC.addMekaSuitModules(holder());
    }

    private static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (!event.getSource().is(OXYGEN_DEPRIVATION)) return;
        LivingEntity wearer = event.getEntity();
        IModule<?> richest = null;
        ItemStack richestPiece = ItemStack.EMPTY;
        for (EquipmentSlot slot : PIECES) {
            ItemStack piece = wearer.getItemBySlot(slot);
            IModuleContainer container = IModuleHelper.INSTANCE.getModuleContainer(piece);
            IModule<?> module = container == null ? null : container.getIfEnabled(holder());
            if (module == null) return;
            if (richest == null || module.getContainerEnergy(piece) > richest.getContainerEnergy(richestPiece)) {
                richest = module;
                richestPiece = piece;
            }
        }
        long cost = wearer.isSprinting() ? 2 * ENERGY_PER_BREATH : ENERGY_PER_BREATH;
        if (richest.canUseEnergy(wearer, richestPiece, cost, false)) {
            richest.useEnergy(wearer, richestPiece, cost);
            event.setCanceled(true);
        }
    }
}
