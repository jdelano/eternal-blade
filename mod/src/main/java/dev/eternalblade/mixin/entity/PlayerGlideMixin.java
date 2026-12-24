package dev.eternalblade.mixin.entity;

import dev.eternalblade.entropy.Grounding;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** No one glides, on an elytra or anything like one, while Entropy holds them to the ground: see {@link Grounding}. */
@Mixin(Player.class)
public abstract class PlayerGlideMixin {
    @Inject(method = "canGlide", at = @At("HEAD"), cancellable = true)
    private void eternalblade$grounded(CallbackInfoReturnable<Boolean> cir) {
        if (Grounding.holds((Player) (Object) this)) cir.setReturnValue(false);
    }
}
