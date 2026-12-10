package dev.eternalblade.item;

import dev.eternalblade.EternalBlade;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddAttributeTooltipsEvent;
import net.neoforged.neoforge.event.GatherSkippedAttributeTooltipsEvent;
import org.jspecify.annotations.Nullable;

/**
 * The Eternal Blade: every hit a player lands with it does {@link #DAMAGE} damage, through any armor and Protection.
 *
 * <p>The damage can't come from the attack damage attribute, which Minecraft caps at 2,048, so the Blade adds it to
 * the hit itself ({@link #getAttackDamageBonus}), scaled by how far the attack had recharged, as any weapon's damage
 * is. Its hits are their own damage type, {@code eternalblade:eternal_blade}, which the data pack tags to bypass armor
 * and enchantments and to count as a player's attack. Only a player wields it so: a mob that picks it up hits as
 * though bare-handed. The Arc Blade (DESIGN.md) comes later.
 */
@EventBusSubscriber(modid = EternalBlade.MODID)
public class EternalBladeItem extends LoreItem {
    public static final ResourceKey<DamageType> DAMAGE_TYPE = ResourceKey.create(Registries.DAMAGE_TYPE, EternalBlade.id("eternal_blade"));
    public static final float DAMAGE = 10_000.0F;
    private static final double SPEED = 1.6;

    public EternalBladeItem(Properties properties) {
        super(properties);
    }

    public static Item.Properties properties() {
        return new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant().attributes(ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, SPEED - Attributes.DEFAULT_ATTACK_SPEED,
                        AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .build());
    }

    @Override
    @SuppressWarnings("deprecation")
    public @Nullable DamageSource getItemDamageSource(LivingEntity attacker) {
        return attacker instanceof Player ? attacker.damageSources().source(DAMAGE_TYPE, attacker) : null;
    }

    /** Brings a player's hit up to {@link #DAMAGE}, scaled as the hit already is by the attack's recharge. */
    @Override
    public float getAttackDamageBonus(Entity victim, float damage, DamageSource source) {
        if (!(source.getEntity() instanceof Player player) || !source.is(DAMAGE_TYPE)) return 0.0F;
        double unscaled = player.getAttributeValue(Attributes.ATTACK_DAMAGE);
        float recharge = unscaled > 0 ? (float) (damage / unscaled) : 1.0F;
        return recharge * (DAMAGE - 1.0F);
    }

    // The tooltip shows the Blade's damage where any weapon's is, though no attribute carries it.
    @SubscribeEvent
    public static void onGatherSkippedTooltips(GatherSkippedAttributeTooltipsEvent event) {
        if (event.getStack().getItem() instanceof EternalBladeItem) event.setSkipAll(true);
    }

    @SubscribeEvent
    public static void onAddTooltips(AddAttributeTooltipsEvent event) {
        if (!(event.getStack().getItem() instanceof EternalBladeItem) || !event.shouldShow()) return;
        event.addTooltipLines(Component.empty(), Component.translatable("item.modifiers.mainhand").withStyle(ChatFormatting.GRAY),
                stat("10,000", Attributes.ATTACK_DAMAGE), stat("1.6", Attributes.ATTACK_SPEED));
    }

    private static Component stat(String amount, Holder<Attribute> attribute) {
        return Component.literal(" ").append(Component.translatable("attribute.modifier.equals.0", amount,
                Component.translatable(attribute.value().getDescriptionId()))).withStyle(ChatFormatting.DARK_GREEN);
    }
}
