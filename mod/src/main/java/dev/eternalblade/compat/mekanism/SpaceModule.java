package dev.eternalblade.compat.mekanism;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.registry.ModComponents;
import dev.eternalblade.registry.ModItems;
import java.util.function.Consumer;
import java.util.function.Supplier;
import mekanism.api.MekanismAPI;
import mekanism.api.MekanismIMC;
import mekanism.api.gear.ICustomModule;
import mekanism.api.gear.IHUDElement;
import mekanism.api.gear.IModule;
import mekanism.api.gear.IModuleContainer;
import mekanism.api.gear.IModuleHelper;
import mekanism.api.gear.ModuleData;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.equipment.Equippable;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.InterModEnqueueEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The Space Modules: MekaSuit modules, in two tiers, that let the suit breathe where Stellaris has no air. Each fits
 * every piece, the Eternal Armor's included (it's a MekaSuit underneath), and the suit breathes only with one
 * installed and enabled in all four; a piece with an Advanced Space Module counts as either tier. A suit can mix
 * MekaSuit and Eternal pieces.
 *
 * <p>Stellaris checks for air once a second and, finding none and no Space Suit with oxygen, hurts the wearer with
 * {@code stellaris:oxygen_deprivation}. Each of those checks is a breath, two while sprinting (Stellaris's own suit
 * uses twice the oxygen then), and the suit pays for it instead of taking the damage:
 * <ul>
 *   <li><b>Space Module:</b> from a tank in the helmet that holds {@link #TANK} breaths. It refills, {@link #REFILL}
 *       breaths a second, once Stellaris has stopped finding the wearer short of air: on Earth, or in a room an Oxygen
 *       Distributor fills. The MekaSuit's HUD shows what's left.</li>
 *   <li><b>Advanced Space Module:</b> from the suit's power, {@link #ENERGY_PER_BREATH} a breath from whichever piece
 *       holds the most. A suit without the power suffocates, which matters in the Breach, where Entropy drains worn
 *       gear. An Eternal piece's power is its own charge, which only its modules can draw on.</li>
 * </ul>
 *
 * <p>A suit that can't pay takes the damage, and the Eternal Armor's shield doesn't stop it
 * ({@link dev.eternalblade.armor.EternalShield}): the air runs out inside the suit, so nothing outside it is there to
 * turn aside.
 */
public final class SpaceModule {
    /** Breaths in a full tank: 30 minutes at one a second. */
    public static final int TANK = 30 * 60;
    /** Breaths a second the tank gets back where there's air: an empty tank fills in half a minute. */
    public static final int REFILL = TANK / 30;
    /** Joules an Advanced Space Module pays for a breath. A MekaSuit piece with no Energy Units holds 16 MJ. */
    public static final long ENERGY_PER_BREATH = 4_000;

    public static final ResourceKey<DamageType> OXYGEN_DEPRIVATION = ResourceKey.create(Registries.DAMAGE_TYPE,
            Identifier.fromNamespaceAndPath("stellaris", "oxygen_deprivation"));
    private static final EquipmentSlot[] PIECES = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    /** When Stellaris last found the player short of air (game time), in the player's persistent data. */
    private static final String LAST_AIRLESS = "eternalblade:last_airless";
    /** The tank counts as back in air once Stellaris has skipped two of its once-a-second checks. */
    private static final int AIR_AGAIN_AFTER = 40;
    private static final int[] WARN_AT = {60, 30, 10};
    private static final Identifier HUD_ICON = EternalBlade.id("gui/hud/space_air.png");

    /** On a MekaSuit helmet: how many breaths its Space Module tank has used. Absent when the tank is full. */
    public static final Supplier<DataComponentType<Integer>> AIR_USED = ModComponents.COMPONENTS.registerComponentType("space_air_used",
            builder -> builder.persistent(ExtraCodecs.NON_NEGATIVE_INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    public static final DeferredRegister<ModuleData<?>> MODULES = DeferredRegister.create(MekanismAPI.MODULE_REGISTRY_NAME, EternalBlade.MODID);
    public static final DeferredItem<Item> ITEM = ModItems.ITEMS.registerItem("space_module",
            props -> IModuleHelper.INSTANCE.createModuleItem(() -> SpaceModule.TANK_MODULE, props),
            () -> new Item.Properties().rarity(Rarity.RARE));
    public static final DeferredItem<Item> ADVANCED_ITEM = ModItems.ITEMS.registerItem("advanced_space_module",
            props -> IModuleHelper.INSTANCE.createModuleItem(() -> SpaceModule.POWER_MODULE, props),
            () -> new Item.Properties().rarity(Rarity.EPIC));
    public static final DeferredHolder<ModuleData<?>, ModuleData<Tank>> TANK_MODULE = MODULES.register("space_module",
            () -> new ModuleData<>(ModuleData.ModuleDataBuilder.customInstanced(Tank::new, ITEM).rendersHUD()));
    public static final DeferredHolder<ModuleData<?>, ModuleData<?>> POWER_MODULE = MODULES.register("advanced_space_module",
            () -> new ModuleData<>(ModuleData.ModuleDataBuilder.marker(ADVANCED_ITEM)));

    private SpaceModule() {}

    public static void register(IEventBus modBus) {
        MODULES.register(modBus);
        modBus.addListener(SpaceModule::sendIMC);
        NeoForge.EVENT_BUS.addListener(SpaceModule::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(SpaceModule::onPlayerTick);
    }

    /** Lets both modules go in the MekaSuit's helmet, bodyarmor, pants and boots. */
    private static void sendIMC(InterModEnqueueEvent event) {
        MekanismIMC.addMekaSuitModules(TANK_MODULE, POWER_MODULE);
    }

    /** 0 for no Space Module, 1 for a Space Module, 2 for an Advanced one. */
    private static int tier(ItemStack piece) {
        IModuleContainer container = IModuleHelper.INSTANCE.getModuleContainer(piece);
        if (container == null) return 0;
        if (container.hasEnabled(POWER_MODULE)) return 2;
        return container.hasEnabled(TANK_MODULE) ? 1 : 0;
    }

    /** The suit breathes as well as its worst piece. */
    private static int suitTier(LivingEntity wearer) {
        int tier = 2;
        for (EquipmentSlot slot : PIECES) tier = Math.min(tier, tier(wearer.getItemBySlot(slot)));
        return tier;
    }

    private static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (!event.getSource().is(OXYGEN_DEPRIVATION)) return;
        LivingEntity wearer = event.getEntity();
        if (wearer instanceof Player player) player.getPersistentData().putLong(LAST_AIRLESS, player.level().getGameTime());
        int tier = suitTier(wearer);
        if (tier == 0) return;
        int breaths = wearer.isSprinting() ? 2 : 1;
        if (tier == 2 ? breatheOnPower(wearer, breaths) : breatheFromTank(wearer, breaths)) event.setCanceled(true);
    }

    private static boolean breatheOnPower(LivingEntity wearer, int breaths) {
        IModule<?> richest = null;
        ItemStack richestPiece = ItemStack.EMPTY;
        for (EquipmentSlot slot : PIECES) {
            ItemStack piece = wearer.getItemBySlot(slot);
            IModule<?> module = IModuleHelper.INSTANCE.getModuleContainer(piece).get(POWER_MODULE);
            if (richest == null || module.getContainerEnergy(piece) > richest.getContainerEnergy(richestPiece)) {
                richest = module;
                richestPiece = piece;
            }
        }
        long cost = breaths * ENERGY_PER_BREATH;
        if (!richest.canUseEnergy(wearer, richestPiece, cost, false)) return false;
        richest.useEnergy(wearer, richestPiece, cost);
        return true;
    }

    private static boolean breatheFromTank(LivingEntity wearer, int breaths) {
        ItemStack helmet = wearer.getItemBySlot(EquipmentSlot.HEAD);
        int used = helmet.getOrDefault(AIR_USED, 0);
        if (used >= TANK) return false;
        int nowUsed = Math.min(TANK, used + breaths);
        helmet.set(AIR_USED, nowUsed);
        if (wearer instanceof Player player) {
            int before = TANK - used, left = TANK - nowUsed;
            if (left == 0) {
                player.sendOverlayMessage(Component.translatable("message.eternalblade.space_air_out"));
            } else {
                for (int at : WARN_AT) {
                    if (before > at && left <= at) {
                        player.sendOverlayMessage(Component.translatable("message.eternalblade.space_air_low", left));
                    }
                }
            }
        }
        return true;
    }

    /** Refills a Space Module tank once the wearer is breathing air again. */
    private static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide() || player.tickCount % 20 != 0) return;
        ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
        Integer used = helmet.get(AIR_USED);
        if (used == null) return;
        if (player.level().getGameTime() - player.getPersistentData().getLongOr(LAST_AIRLESS, 0) < AIR_AGAIN_AFTER) return;
        if (used <= REFILL) {
            helmet.remove(AIR_USED);
        } else {
            helmet.set(AIR_USED, used - REFILL);
        }
    }

    /** The Space Module's part of the MekaSuit HUD: how much air is left in the helmet's tank. */
    public static final class Tank implements ICustomModule<Tank> {
        @Override
        public void addHUDElements(IModule<Tank> module, IModuleContainer container, ItemStack stack, Player player,
                                   Consumer<IHUDElement> hudElementAdder) {
            Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
            if (!module.isEnabled() || equippable == null || equippable.slot() != EquipmentSlot.HEAD) return;
            double left = 1 - stack.getOrDefault(AIR_USED, 0) / (double) TANK;
            hudElementAdder.accept(IModuleHelper.INSTANCE.hudElementPercent(HUD_ICON, left));
        }
    }
}
