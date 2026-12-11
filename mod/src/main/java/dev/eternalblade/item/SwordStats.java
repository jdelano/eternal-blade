package dev.eternalblade.item;

import java.util.List;
import mekanism.common.config.MekanismConfig;
import mekanism.common.registries.MekanismItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import org.jspecify.annotations.Nullable;

/**
 * The sword chain's numbers (DESIGN.md, "The sword chain"): each tier's attack damage, so every sword hits harder than
 * the one it's crafted from, as {@link dev.eternalblade.armor.ArmorStats} does for armor. The damage is what a hit does,
 * the player's own 1 included, as the tooltip shows it. Copper and iron keep vanilla's; each sword keeps its own speed.
 *
 * <p>The swords' default components are changed, so it reaches every sword, old ones included, except one whose
 * attribute modifiers were changed by hand. The Atomic Disassembler sets its damage itself as its power changes, so its
 * damage is scaled after Mekanism's: an empty one still does Mekanism's least, and a charged one {@link #DISASSEMBLER}.
 */
public final class SwordStats {
    private record Tier(String id, double damage) {}

    private static final List<Tier> TIERS = List.of(
            new Tier("undergarden:cloggrum_sword", 7),
            new Tier("undergarden:utherium_sword", 8),
            new Tier("minecraft:diamond_sword", 9),
            new Tier("minecraft:netherite_sword", 10),
            new Tier("mysticalagriculture:inferium_sword", 11),
            new Tier("mysticalagriculture:prudentium_sword", 13),
            new Tier("mysticalagriculture:tertium_sword", 15),
            new Tier("mysticalagriculture:imperium_sword", 17),
            new Tier("mysticalagriculture:supremium_sword", 20),
            new Tier("iceandfire:dragonsteel_fire_sword", 24),
            new Tier("iceandfire:dragonsteel_ice_sword", 24),
            new Tier("iceandfire:dragonsteel_lightning_sword", 24));
    /** A charged Atomic Disassembler's hit (Mekanism's own is 21). */
    public static final double DISASSEMBLER = 28;
    private static final Identifier BASE_DAMAGE = Item.BASE_ATTACK_DAMAGE_ID;

    private SwordStats() {}

    public static void register(IEventBus modBus, IEventBus gameBus) {
        modBus.addListener(SwordStats::onModifyComponents);
        gameBus.addListener(EventPriority.LOW, SwordStats::onItemAttributes);
    }

    private static void onModifyComponents(ModifyDefaultComponentsEvent event) {
        for (Tier tier : TIERS) {
            Identifier id = Identifier.parse(tier.id());
            // A tier whose mod isn't installed is skipped.
            if (!BuiltInRegistries.ITEM.containsKey(id)) continue;
            double bonus = tier.damage() - 1;
            event.modify(BuiltInRegistries.ITEM.getValue(id), (components, context, item) -> components.set(
                    DataComponents.ATTRIBUTE_MODIFIERS, withDamage(components.get(DataComponents.ATTRIBUTE_MODIFIERS), bonus)));
        }
    }

    /** The sword's modifiers with its attack damage replaced, under vanilla's modifier ID; its speed and the rest stay. */
    private static ItemAttributeModifiers withDamage(@Nullable ItemAttributeModifiers old, double bonus) {
        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_DAMAGE, bonus, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND);
        if (old != null) {
            for (ItemAttributeModifiers.Entry entry : old.modifiers()) {
                if (entry.attribute().is(Attributes.ATTACK_DAMAGE) && entry.modifier().id().equals(BASE_DAMAGE)) continue;
                builder.add(entry.attribute(), entry.modifier(), entry.slot(), entry.display());
            }
        }
        return builder.build();
    }

    /**
     * After Mekanism has set the Disassembler's damage for its power (its least when empty, rising to its most once it
     * holds a hit's worth), the same share of the way from its least to {@link #DISASSEMBLER}.
     */
    private static void onItemAttributes(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        if (!stack.is(MekanismItems.ATOMIC_DISASSEMBLER.get())) return;
        double least = MekanismConfig.gear.disassemblerMinDamage.get(), most = MekanismConfig.gear.disassemblerMaxDamage.get();
        double target = DISASSEMBLER - 1;
        for (ItemAttributeModifiers.Entry entry : event.getModifiers()) {
            if (!entry.attribute().is(Attributes.ATTACK_DAMAGE) || !entry.modifier().id().equals(BASE_DAMAGE)) continue;
            double share = most > least ? (entry.modifier().amount() - least) / (most - least) : 1.0;
            double amount = least + Math.max(0.0, Math.min(1.0, share)) * (target - least);
            event.replaceModifier(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_DAMAGE, amount, AttributeModifier.Operation.ADD_VALUE),
                    EquipmentSlotGroup.MAINHAND);
            return;
        }
    }
}
