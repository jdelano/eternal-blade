package dev.eternalblade;

import com.mojang.logging.LogUtils;
import dev.eternalblade.armor.ArmorStats;
import dev.eternalblade.item.ArcBladeUnit;
import dev.eternalblade.item.EternalMekaTool;
import dev.eternalblade.item.Durability;
import dev.eternalblade.item.SwordStats;
import dev.eternalblade.armor.EternalMekaSuit;
import dev.eternalblade.compat.mekanism.Radiation;
import dev.eternalblade.compat.mekanism.ReactorCores;
import dev.eternalblade.compat.mekanism.RadiationShielding;
import dev.eternalblade.compat.mekanism.SpaceModule;
import dev.eternalblade.compat.undergarden.InfectionCures;
import dev.eternalblade.compat.waystones.HalcyonWarps;
import dev.eternalblade.breach.AdaWorkshop;
import dev.eternalblade.fold.Fold;
import dev.eternalblade.fold.FoldGateBlockEntity;
import dev.eternalblade.power.GearPower;
import dev.eternalblade.fold.FoldNet;
import dev.eternalblade.story.Intro;
import dev.eternalblade.story.Chapters;
import dev.eternalblade.story.Unlocks;
import dev.eternalblade.recipe.GrindstoneBooks;
import dev.eternalblade.map.MapCharting;
import dev.eternalblade.map.MapPreviews;
import dev.eternalblade.halcyon.Maelstrom;
import dev.eternalblade.halcyon.MaelstromCollapse;
import dev.eternalblade.halcyon.Towns;
import dev.eternalblade.halcyon.WaygateAssembly;
import dev.eternalblade.halcyon.WaygateCollapse;
import dev.eternalblade.halcyon.Waygates;
import dev.eternalblade.registry.ModAttachments;
import dev.eternalblade.registry.ModBlockEntities;
import dev.eternalblade.registry.ModBlocks;
import dev.eternalblade.registry.ModComponents;
import dev.eternalblade.registry.ModEffects;
import dev.eternalblade.registry.ModEntities;
import dev.eternalblade.registry.ModFeatures;
import dev.eternalblade.registry.ModItems;
import dev.eternalblade.registry.ModLoot;
import dev.eternalblade.registry.ModMenus;
import dev.eternalblade.registry.ModRecipes;
import dev.eternalblade.registry.ModSounds;
import dev.eternalblade.registry.ModTabs;
import dev.eternalblade.registry.ModWorldgen;
import dev.eternalblade.relic.RelicEvents;
import dev.eternalblade.relic.RelicNet;
import dev.eternalblade.site.DigSites;
import dev.eternalblade.vault.VaultSites;
import dev.eternalblade.world.WorldDefaults;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

/**
 * The Eternal Blade: the companion mod for the modpack of the same name. See DESIGN.md at the repo's root.
 */
@Mod(EternalBlade.MODID)
public final class EternalBlade {
    public static final String MODID = "eternalblade";
    public static final Logger LOGGER = LogUtils.getLogger();

    public EternalBlade(IEventBus modBus, ModContainer container) {
        ModBlocks.BLOCKS.register(modBus);
        // Registers the Space Modules' items too, so it has to come before the items are registered.
        SpaceModule.register(modBus);
        ArcBladeUnit.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModSounds.SOUNDS.register(modBus);
        ModBlockEntities.register(modBus);
        ModEntities.ENTITIES.register(modBus);
        ModEffects.EFFECTS.register(modBus);
        ModMenus.MENUS.register(modBus);
        ModComponents.COMPONENTS.register(modBus);
        ModAttachments.ATTACHMENTS.register(modBus);
        ModRecipes.register(modBus);
        ModLoot.MODIFIERS.register(modBus);
        ModFeatures.FEATURES.register(modBus);
        ModWorldgen.register(modBus);
        ModTabs.TABS.register(modBus);
        ArmorStats.register(modBus);
        SwordStats.register(modBus, NeoForge.EVENT_BUS);
        Durability.register(modBus);
        EternalMekaSuit.register(modBus);
        // Mystical Agriculture's Radiation Shielding augment (compat/mysticalagriculture/EternalBladeCrops) keeps out
        // Mekanism's radiation; Mystical Agriculture is only compiled against, so only when it's there.
        if (ModList.get().isLoaded("mysticalagriculture")) RadiationShielding.register(modBus);
        // The Leadheart Filter's radiation shielding (compat/mekanism/Radiation).
        if (ModList.get().isLoaded("mekanism")) {
            Radiation.register(modBus);
            // The reactor cores' radiation stays in their bunkers.
            ReactorCores.register(NeoForge.EVENT_BUS);
        }
        // The Utheric Infection's cures (compat/undergarden/InfectionCures): the Rogdorium Infused Underbean clears it.
        if (ModList.get().isLoaded("undergarden")) InfectionCures.register(modBus, NeoForge.EVENT_BUS);
        EternalMekaTool.register(modBus);
        RelicEvents.register(NeoForge.EVENT_BUS);
        RelicNet.register(modBus);
        MapCharting.register(NeoForge.EVENT_BUS);
        MapPreviews.register(NeoForge.EVENT_BUS);
        DigSites.register(NeoForge.EVENT_BUS);
        VaultSites.register(NeoForge.EVENT_BUS);
        Waygates.register(NeoForge.EVENT_BUS);
        WaygateAssembly.register(NeoForge.EVENT_BUS);
        WaygateCollapse.register(NeoForge.EVENT_BUS);
        // Waystones is only compiled against, so only when it's there.
        if (ModList.get().isLoaded("waystones")) HalcyonWarps.register(modBus);
        Towns.register(NeoForge.EVENT_BUS);
        Maelstrom.register(NeoForge.EVENT_BUS);
        MaelstromCollapse.register(NeoForge.EVENT_BUS);
        WorldDefaults.register(NeoForge.EVENT_BUS);
        Fold.register(NeoForge.EVENT_BUS);
        AdaWorkshop.register(NeoForge.EVENT_BUS);
        Chapters.register(NeoForge.EVENT_BUS);
        Unlocks.register(NeoForge.EVENT_BUS);
        GrindstoneBooks.register(NeoForge.EVENT_BUS);
        FoldNet.register(modBus);
        Intro.register(modBus, NeoForge.EVENT_BUS);
        FoldGateBlockEntity.registerTickets(modBus);
        GearPower.register(modBus);
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MODID, path);
    }
}
