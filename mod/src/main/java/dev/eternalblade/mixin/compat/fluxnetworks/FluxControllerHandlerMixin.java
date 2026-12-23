package dev.eternalblade.mixin.compat.fluxnetworks;

import dev.eternalblade.fold.Fold;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Flux Networks' wireless charging stops at the Fold's seal (John's call: the Fold is sealed, and only the Uplink reaches
 * through it, to the Dynamo Heart). A Flux Controller charges its network's players in any dimension, wherever they are;
 * it passes over the ones who aren't alive, and now over the ones in the Fold with them. It picks them up again when
 * they come out. {@code require = 0} keeps the game starting should Flux Networks change this.
 */
@Pseudo
@Mixin(targets = "sonar.fluxnetworks.common.device.FluxControllerHandler")
public abstract class FluxControllerHandlerMixin {
    @Redirect(
            method = {"updatePlayers", "chargeAllItems"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;isAlive()Z"),
            require = 0)
    private boolean eternalblade$notThroughTheSeal(ServerPlayer player) {
        return player.isAlive() && !Fold.sealed(player.level());
    }
}
