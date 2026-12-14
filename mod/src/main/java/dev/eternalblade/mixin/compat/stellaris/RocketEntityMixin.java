package dev.eternalblade.mixin.compat.stellaris;

import dev.eternalblade.compat.stellaris.CreativeRocket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Stellaris 2.0.11's rocket, for {@link CreativeRocket}: a rocket made from a Creative Rocket ({@code fromItemStack},
 * which the Rocket item places) is marked, a marked rocket's tank is kept full each tick, and it turns back into a
 * Creative Rocket ({@code toItemStack}, used when it's broken down and when it lands, for the lander's inventory).
 */
@Pseudo
@Mixin(targets = "org.exodusstudio.stellaris.common.entities.vehicles.RocketEntity")
public abstract class RocketEntityMixin {
    @Shadow
    public abstract int getTankCapacity();

    @Inject(method = "fromItemStack", at = @At("RETURN"))
    private static void eternalblade$markCreativeRocket(Level level, ItemStack stack, CallbackInfoReturnable<Entity> cir) {
        CreativeRocket.placed(stack, cir.getReturnValue());
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void eternalblade$keepCreativeRocketFull(CallbackInfo ci) {
        CreativeRocket.tick((Entity) (Object) this, getTankCapacity());
    }

    @Inject(method = "toItemStack", at = @At("RETURN"), cancellable = true)
    private void eternalblade$backToCreativeRocket(CallbackInfoReturnable<ItemStack> cir) {
        cir.setReturnValue(CreativeRocket.item((Entity) (Object) this, cir.getReturnValue()));
    }
}
