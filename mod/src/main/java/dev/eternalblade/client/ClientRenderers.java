package dev.eternalblade.client;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.registry.ModBlockEntities;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The companion mod's block entity renderers. */
@EventBusSubscriber(modid = EternalBlade.MODID, value = Dist.CLIENT)
public final class ClientRenderers {
    private ClientRenderers() {}

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.MAELSTROM_HEART.get(), MaelstromHeartRenderer::new);
    }
}
