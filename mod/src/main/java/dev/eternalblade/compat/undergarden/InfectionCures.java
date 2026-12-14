package dev.eternalblade.compat.undergarden;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.consume_effects.ConsumeEffect;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import quek.undergarden.event.UthericInfectionEvents;
import quek.undergarden.item.consumeeffects.ModifyUthericInfectionConsumeEffect;
import quek.undergarden.registry.UGConsumables;
import quek.undergarden.registry.UGFoods;
import quek.undergarden.registry.UGItems;

/**
 * The Utheric Infection's cures, made to match their cost. As The Undergarden ships them, eating a Rogdorium crystal
 * clears the whole infection and a nugget takes off a tenth of it, while a Rogdorium Infused Underbean, which costs an
 * underbean and a rogdorium's worth of the Infuser's fuel, takes off only 0.7 of the 20. So here the bean is the cure:
 * eating one clears the infection, even on a full stomach, and rogdorium and its nuggets are no longer food (their
 * "Soothes Utheric Infection" line goes with it). The Rogdoric Gronglet, a gronglet purified in the Infuser, keeps
 * clearing it too.
 *
 * <p>Like {@link dev.eternalblade.item.Durability}, it changes the items' default components, so beans already made
 * change too. Only registered with The Undergarden present.
 */
public final class InfectionCures {
    private static final String SOOTHES = "tooltip.undergarden.soothes_infection";
    private static final String CLEARS = "tooltip.eternalblade.clears_infection";

    private InfectionCures() {}

    public static void register(IEventBus modBus, IEventBus gameBus) {
        modBus.addListener(InfectionCures::onModifyComponents);
        gameBus.addListener(InfectionCures::onTooltip);
    }

    private static void onModifyComponents(ModifyDefaultComponentsEvent event) {
        event.modify(UGItems.ROGDORIUM_INFUSED_UNDERBEANS.get(), (components, context, item) -> {
            components.set(DataComponents.CONSUMABLE, clearing(UGConsumables.ROGDORIUM_INFUSED_UNDERBEANS));
            // A cure has to work on a full stomach, as a golden apple does.
            FoodProperties food = UGFoods.ROASTED_UNDERBEANS;
            components.set(DataComponents.FOOD, new FoodProperties(food.nutrition(), food.saturation(), true));
        });
        event.modify(UGItems.ROGDORIUM.get(), (components, context, item) -> components.set(DataComponents.CONSUMABLE, null));
        event.modify(UGItems.ROGDORIUM_NUGGET.get(), (components, context, item) -> components.set(DataComponents.CONSUMABLE, null));
    }

    /** {@code beans} as they're eaten (time, sound, particles), but clearing the whole infection. */
    private static Consumable clearing(Consumable beans) {
        List<ConsumeEffect> effects = new ArrayList<>();
        for (ConsumeEffect effect : beans.onConsumeEffects()) {
            if (!(effect instanceof ModifyUthericInfectionConsumeEffect)) effects.add(effect);
        }
        effects.add(new ModifyUthericInfectionConsumeEffect(-UthericInfectionEvents.MAX_INFECTION, true));
        return new Consumable(beans.consumeSeconds(), beans.animation(), beans.sound(), beans.hasConsumeParticles(), List.copyOf(effects));
    }

    private static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        List<Component> lines = event.getToolTip();
        if (stack.is(UGItems.ROGDORIUM.get()) || stack.is(UGItems.ROGDORIUM_NUGGET.get())) {
            lines.removeIf(line -> line.getContents() instanceof TranslatableContents t && t.getKey().equals(SOOTHES));
        } else if (stack.is(UGItems.ROGDORIUM_INFUSED_UNDERBEANS.get()) && !lines.isEmpty()) {
            lines.add(1, Component.translatable(CLEARS).withStyle(ChatFormatting.GRAY));
        }
    }
}
