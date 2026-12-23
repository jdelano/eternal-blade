package dev.eternalblade.mixin.compat.powah;

import dev.eternalblade.fold.Fold;
import java.util.Optional;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Powah's Player Transmitter stops at the Fold's seal, as Flux Networks' wireless charging does
 * ({@link dev.eternalblade.mixin.compat.fluxnetworks.FluxControllerHandlerMixin}): with a card bound across dimensions
 * it charges its player anywhere, but not in the Fold from outside it. One set down in the Fold still works there, on
 * whatever power was carried in. {@code require = 0} keeps the game starting should Powah change this.
 */
@Pseudo
@Mixin(targets = "owmii.powah.block.transmitter.PlayerTransmitterBlockEntity")
public abstract class PlayerTransmitterMixin {
    @Redirect(
            method = "postTick(Lnet/minecraft/world/level/Level;)I",
            at = @At(value = "INVOKE", target = "Ljava/util/Optional;isPresent()Z"),
            require = 0)
    private boolean eternalblade$notThroughTheSeal(Optional<?> bound, Level level) {
        return bound.isPresent() && !(bound.get() instanceof ServerPlayer player && Fold.sealed(player.level()) && player.level() != level);
    }
}
