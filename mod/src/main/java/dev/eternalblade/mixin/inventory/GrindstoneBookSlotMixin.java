package dev.eternalblade.mixin.inventory;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.eternalblade.recipe.GrindstoneBooks;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The grindstone's bottom slot also takes a plain book, which the top slot's enchanted piece gives its enchantments to:
 * see {@link GrindstoneBooks}. The two input slots are the menu's second and third anonymous classes; both are targeted
 * and only the bottom one, slot {@link GrindstoneMenu#ADDITIONAL_SLOT}, changes, whichever class it turns out to be.
 */
@Mixin(targets = {"net.minecraft.world.inventory.GrindstoneMenu$2", "net.minecraft.world.inventory.GrindstoneMenu$3"})
public abstract class GrindstoneBookSlotMixin {
    @ModifyReturnValue(method = "mayPlace(Lnet/minecraft/world/item/ItemStack;)Z", at = @At("RETURN"))
    private boolean eternalblade$takeBook(boolean original, ItemStack stack) {
        return original || ((Slot) (Object) this).getContainerSlot() == GrindstoneMenu.ADDITIONAL_SLOT && GrindstoneBooks.isBlank(stack);
    }
}
