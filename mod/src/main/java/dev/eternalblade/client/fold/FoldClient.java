package dev.eternalblade.client.fold;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.fold.FoldNet;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;

/** The Fold on players' games: the window's bar, Entropy's weapon clouds and great attacks, and the ending, from what the server sends (FoldNet). */
@EventBusSubscriber(modid = EternalBlade.MODID, value = Dist.CLIENT)
public final class FoldClient {
    private FoldClient() {}

    @SubscribeEvent
    public static void onRegisterPayloadHandlers(RegisterClientPayloadHandlersEvent event) {
        event.register(FoldNet.State.TYPE, (state, context) -> FoldHud.update(state));
        event.register(FoldNet.Cloud.TYPE, (cloud, context) -> WeaponClouds.start(cloud));
        event.register(FoldNet.Hazard.TYPE, (hazard, context) -> HazardClient.start(hazard));
        event.register(FoldNet.HazardCircle.TYPE, (circle, context) -> HazardClient.circle(circle));
        event.register(FoldNet.Ending.TYPE, (ending, context) -> EndingScreen.queue());
        event.register(FoldNet.FinishingMove.TYPE, (move, context) -> FinisherClient.start(move));
    }

    /** Drawn after the air bubbles: the last of the rows over the hotbar, so it goes over all of them. */
    @SubscribeEvent
    public static void onRegisterGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.AIR_LEVEL, EternalBlade.id("fold_window"), FoldHud::render);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        FoldHud.tick();
        WeaponClouds.tick();
        HazardClient.tick();
        EndingScreen.tick(Minecraft.getInstance());
    }
}
