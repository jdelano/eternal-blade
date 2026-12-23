package dev.eternalblade.mixin.compat.hostilenetworks;

import java.util.function.Function;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Hostile Neural Networks 7.1.0's Loot Fabricator shows "Air" for a drop of more than the item stacks to: the evoker's
 * two Totems of Undying, and the snow golem's 32 snowballs. Its screen makes the pictures with
 * {@code ItemStackTemplate.create}, which refuses such a stack and gives an empty one, though the machine itself (and
 * the mod's JEI page) goes through a helper that allows it, so it makes the drop as it should. This makes the screen's
 * the same way. {@code require = 0} keeps the game starting once the mod changes this.
 */
@Pseudo
@Mixin(targets = "dev.shadowsoffire.hostilenetworks.gui.LootFabScreen")
public abstract class LootFabScreenMixin {
    @ModifyArg(
            method = {"extractTooltip", "mouseClicked", "extractBackground"},
            at = @At(value = "INVOKE", target = "Ljava/util/stream/Stream;map(Ljava/util/function/Function;)Ljava/util/stream/Stream;"),
            require = 0)
    private Function<ItemStackTemplate, ItemStack> eternalblade$showOversizedDrops(Function<ItemStackTemplate, ItemStack> strict) {
        return drop -> {
            ItemStack stack = new ItemStack(drop.item(), 1, drop.components());
            stack.setCount(drop.count());
            return stack;
        };
    }
}
