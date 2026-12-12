package dev.eternalblade.client;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.story.Intro;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;

/** The Legend of the Meridian's telling, when the server asks for it (story.Intro): see {@link IntroScreen}. */
@EventBusSubscriber(modid = EternalBlade.MODID, value = Dist.CLIENT)
public final class IntroClient {
    private IntroClient() {}

    @SubscribeEvent
    public static void onRegisterPayloadHandlers(RegisterClientPayloadHandlersEvent event) {
        event.register(Intro.Play.TYPE, (play, context) -> IntroScreen.queue());
        event.register(Intro.Replay.TYPE, (replay, context) -> IntroScreen.replay());
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        IntroScreen.tick(Minecraft.getInstance());
    }
}
