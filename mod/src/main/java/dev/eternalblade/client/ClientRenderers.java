package dev.eternalblade.client;

import dev.eternalblade.EternalBlade;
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

/** The companion mod's block entity and entity renderers, its screens, and the Eternal Crown's model. */
@EventBusSubscriber(modid = EternalBlade.MODID, value = Dist.CLIENT)
public final class ClientRenderers {
    private ClientRenderers() {}

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.MAELSTROM_HEART.get(), MaelstromHeartRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.RELIC_MOUNT.get(), RelicMountRenderer::new);
        event.registerEntityRenderer(ModEntities.ARC_BLADE.get(), ArcBladeRenderer::new);
    }

    @SubscribeEvent
    public static void onRegisterScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.ETERNAL_FORGE.get(), EternalForgeScreen::new);
    }

    @SubscribeEvent
    public static void onRegisterLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(CrownModel.LAYER, CrownModel::createLayer);
    }

    @SubscribeEvent
    public static void onRegisterClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(CrownModel.EXTENSIONS, ModItems.ETERNAL_ARMOR.get(EquipmentSlot.HEAD).get());
    }
}
