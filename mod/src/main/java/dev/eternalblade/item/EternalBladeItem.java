package dev.eternalblade.item;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.armor.EternalShield;
import dev.eternalblade.entity.ArcBlade;
import dev.eternalblade.power.GearPower;
import dev.eternalblade.registry.ModItems;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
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
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;
import net.neoforged.neoforge.event.AddAttributeTooltipsEvent;
import net.neoforged.neoforge.event.GatherSkippedAttributeTooltipsEvent;
import mekanism.api.energy.IEnergyContainer;
import mekanism.api.energy.IEnergyConversionHelper;
import mekanism.common.util.StorageUtils;
import org.jspecify.annotations.Nullable;

/**
 * The Eternal Blade: every hit a player lands with it does {@link #DAMAGE} damage, through any armor and Protection.
 *
 * <p>The damage can't come from the attack damage attribute, which Minecraft caps at 2,048, so the Blade adds it to
 * the hit itself ({@link #getAttackDamageBonus}), scaled by how far the attack had recharged, as any weapon's damage
 * is. Its hits are their own damage type, {@code eternalblade:eternal_blade}, which the data pack tags to bypass armor
 * and enchantments and to count as a player's attack. Only a player wields it so: a mob that picks it up hits as
 * though bare-handed.
 *
 * <p>Its secondary fire is a right-click: it throws an {@link ArcBlade}, then rests {@link #ARC_COOLDOWN} ticks. A
 * right-click on a block or creature that does something (a door, a chest, a villager) does that instead, as with any
 * item. Each throw takes {@link #ARC_COST} FE from the Blade's own charge ({@link GearPower}: a billion FE, ten throws,
 * shown as a bar under its icon); with too little, nothing is thrown (in creative, throws are free). The Dynamo Heart
 * refills it from the Uplink while it's in hand, and anything that charges items can too.
 */
@EventBusSubscriber(modid = EternalBlade.MODID)
public class EternalBladeItem extends LoreItem {
    public static final ResourceKey<DamageType> DAMAGE_TYPE = ResourceKey.create(Registries.DAMAGE_TYPE, EternalBlade.id("eternal_blade"));
    public static final float DAMAGE = 10_000.0F;
    private static final double SPEED = 1.6;
    /** Ticks between Arc Blades (a draft, to be set in play-testing against Entropy). */
    public static final int ARC_COOLDOWN = 30;
    /** FE a throw takes from the Blade's charge (a draft): a tick of a well-built 100M FE/t plant. */
    public static final long ARC_COST = 100_000_000L;

    public EternalBladeItem(Properties properties) {
        super(properties);
    }

    public static Item.Properties properties() {
        // Enchanted as a sword is (it's in the swords tag), at a table or an anvil; it keeps those it was forged with too.
        return new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant().enchantable(15).attributes(ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, SPEED - Attributes.DEFAULT_ATTACK_SPEED,
                        AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .build());
    }

    /**
     * The Blade forged from {@code disassembler} (the Eternal Forge's Blade job), the last step of the sword chain: it
     * keeps the Atomic Disassembler's enchantments and name, which the chain has carried up from the first sword, and
     * its power goes into the Blade's own charge.
     */
    public static ItemStack forgedFrom(ItemStack disassembler) {
        ItemStack blade = new ItemStack(ModItems.ETERNAL_BLADE.get());
        ItemEnchantments enchantments = disassembler.get(DataComponents.ENCHANTMENTS);
        if (enchantments != null && !enchantments.isEmpty()) blade.set(DataComponents.ENCHANTMENTS, enchantments);
        Component name = disassembler.get(DataComponents.CUSTOM_NAME);
        if (name != null) blade.set(DataComponents.CUSTOM_NAME, name);
        IEnergyContainer energy = StorageUtils.getEnergyContainer(disassembler, 0);
        long fe = energy == null ? 0 : IEnergyConversionHelper.INSTANCE.feConversion().convertTo(energy.getEnergy());
        GearPower.setCharge(blade, fe);
        return blade;
    }

    /**
     * A sword for enchanting (it's in the swords tag), but it doesn't sweep: a sweep would carry its full 10,000 to
     * everything round the target. Its reach to many at once is the Arc Blade.
     */
    @Override
    public boolean canPerformAction(ItemInstance stack, ItemAbility ability) {
        return ability != ItemAbilities.SWORD_SWEEP && super.canPerformAction(stack, ability);
    }

    /** Throws an Arc Blade. The cooldown keeps this from being called again until it's done. */
    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel server) {
            if (!player.hasInfiniteMaterials()) {
                long charge = GearPower.charge(stack);
                if (charge < ARC_COST) {
                    player.sendOverlayMessage(Component.translatable("message.eternalblade.arc_blade.no_power"));
                    level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 0.6F, 1.8F);
                    return InteractionResult.FAIL;
                }
                GearPower.setCharge(stack, charge - ARC_COST);
            }
            server.addFreshEntity(ArcBlade.thrownBy(player));
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0F, 0.7F);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.TRIDENT_THROW, SoundSource.PLAYERS, 1.0F, 1.3F);
        }
        player.getCooldowns().addCooldown(stack, ARC_COOLDOWN);
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return GearPower.barWidth(GearPower.charge(stack), GearPower.CAPACITY);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return EternalShield.COLOR;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        long charge = GearPower.charge(stack);
        GearPower.tooltip(tooltip, charge, GearPower.CAPACITY);
        tooltip.accept(Component.translatable("tooltip.eternalblade.arc_blades", charge / ARC_COST).withColor(EternalShield.COLOR));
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
