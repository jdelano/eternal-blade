package dev.eternalblade.client;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.client.entropy.EntropyBlazeRenderer;
import dev.eternalblade.client.entropy.EntropyModels;
import dev.eternalblade.client.entropy.EntropyRenderer;
import dev.eternalblade.client.entropy.EntropySkeletonRenderer;
import dev.eternalblade.client.entropy.EntropyStoneRenderer;
import dev.eternalblade.client.entropy.EntropyZombieRenderer;
import dev.eternalblade.client.entropy.ResonatorRenderer;
import dev.eternalblade.client.fold.AdaModel;
import dev.eternalblade.client.fold.AdaRenderer;
import dev.eternalblade.client.fold.FoldCrystalRenderer;
import dev.eternalblade.registry.ModBlockEntities;
import dev.eternalblade.registry.ModEntities;
import dev.eternalblade.registry.ModItems;
import dev.eternalblade.registry.ModMenus;
import net.minecraft.world.entity.EquipmentSlot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/** The companion mod's block entity and entity renderers, its screens, and the Eternal Crown's, Entropy's creatures' and Ada's models. */
@EventBusSubscriber(modid = EternalBlade.MODID, value = Dist.CLIENT)
public final class ClientRenderers {
    private ClientRenderers() {}

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.MAELSTROM_HEART.get(), MaelstromHeartRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.RELIC_MOUNT.get(), RelicMountRenderer::new);
        event.registerEntityRenderer(ModEntities.ARC_BLADE.get(), SpinningGlowRenderer::arcBlade);
        event.registerEntityRenderer(ModEntities.ENTROPY_ZOMBIE.get(), EntropyZombieRenderer::new);
        event.registerEntityRenderer(ModEntities.ENTROPY_SKELETON.get(), EntropySkeletonRenderer::new);
        event.registerEntityRenderer(ModEntities.ENTROPY_BLAZE.get(), EntropyBlazeRenderer::new);
        event.registerEntityRenderer(ModEntities.RESONATOR.get(), ResonatorRenderer::new);
        event.registerEntityRenderer(ModEntities.ENTROPY.get(), EntropyRenderer::new);
        event.registerEntityRenderer(ModEntities.ENTROPY_BOLT.get(), SpinningGlowRenderer.entropy("entropy_bolt", 0.6F, 20.0F));
        event.registerEntityRenderer(ModEntities.RESONANT_ARC.get(), SpinningGlowRenderer.entropy("resonant_arc", 1.3F, 50.0F));
        event.registerEntityRenderer(ModEntities.ENTROPY_STONE.get(), EntropyStoneRenderer::new);
        event.registerEntityRenderer(ModEntities.FOLD_CRYSTAL.get(), FoldCrystalRenderer::new);
        event.registerEntityRenderer(ModEntities.ADA.get(), AdaRenderer::new);
        event.registerEntityRenderer(ModEntities.BREACH_RIFT.get(), BreachRiftRenderer::new);
    }

    @SubscribeEvent
    public static void onRegisterScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.ETERNAL_FORGE.get(), EternalForgeScreen::new);
        event.register(ModMenus.FOLD_GATE.get(), FoldGateScreen::new);
        event.register(ModMenus.ETERNIUM_FURNACE.get(), EterniumFurnaceScreen::new);
    }

    @SubscribeEvent
    public static void onRegisterLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(CrownModel.LAYER, CrownModel::createLayer);
        event.registerLayerDefinition(AdaModel.LAYER, AdaModel::createLayer);
        event.registerLayerDefinition(BreachRiftRenderer.LAYER, BreachRiftRenderer::createLayer);
        EntropyModels.register(event);
    }

    @SubscribeEvent
    public static void onRegisterClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(CrownModel.EXTENSIONS, ModItems.ETERNAL_ARMOR.get(EquipmentSlot.HEAD).get());
    }
}
