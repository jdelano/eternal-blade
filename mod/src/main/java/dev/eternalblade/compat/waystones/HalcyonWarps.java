package dev.eternalblade.compat.waystones;

import dev.eternalblade.halcyon.Halcyon;
import net.blay09.mods.waystones.api.event.WaystoneTeleportEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

/**
 * No waystone, warp stone or scroll takes a player out of Halcyon (John's call: its Waygate goes one way, and a Mekanism
 * Teleporter is the way home). Warping from place to place within Halcyon works as ever, and so does warping in. FTB
 * Essentials' commands are stopped by its own setting (config/ftbessentials.json5).
 *
 * <p>Waystones asks before it takes anything for the trip, so a warp that's stopped costs nothing.
 */
public final class HalcyonWarps {
    private HalcyonWarps() {}

    public static void register(IEventBus modBus) {
        modBus.addListener((FMLCommonSetupEvent event) ->
                event.enqueueWork(() -> WaystoneTeleportEvent.Before.EVENT.register(HalcyonWarps::beforeWarp)));
    }

    private static void beforeWarp(WaystoneTeleportEvent.Before event) {
        Entity entity = event.getContext().getEntity();
        if (!Halcyon.is(entity.level()) || event.getContext().getTargetWaystone().getDimension().equals(Halcyon.HALCYON)) return;
        // Whoever's riding goes along with what they ride.
        entity.getSelfAndPassengers().forEach(rider -> {
            if (!(rider instanceof ServerPlayer player) || player.isCreative() || player.isSpectator()) return;
            event.setCanceled(true);
            player.sendSystemMessage(Component.translatable("message.eternalblade.halcyon_no_warp"));
        });
    }
}
