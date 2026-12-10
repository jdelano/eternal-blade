package dev.eternalblade.client;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.registry.ModBlockEntities;
import dev.eternalblade.registry.ModItems;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/** The companion mod's block entity renderers, and the Eternal Crown's model. */
@EventBusSubscriber(modid = EternalBlade.MODID, value = Dist.CLIENT)
public final class ClientRenderers {
    private ClientRenderers() {}

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.MAELSTROM_HEART.get(), MaelstromHeartRenderer::new);
    }

    @SubscribeEvent
    public static void onRegisterLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(CrownModel.LAYER, CrownModel::createLayer);
    }

    @SubscribeEvent
    public static void onRegisterClientExtensions(RegisterClientExtensionsEvent event) {
        ModItems.NOT_BUILT_YET.stream().filter(item -> item.getId().getPath().equals("eternal_crown"))
            .forEach(crown -> event.registerItem(CrownModel.EXTENSIONS, crown.get()));
    }
}
