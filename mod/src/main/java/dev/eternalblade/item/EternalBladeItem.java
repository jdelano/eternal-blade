package dev.eternalblade.item;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.armor.EternalShield;
import dev.eternalblade.entity.ArcBlade;
import dev.eternalblade.power.GearPower;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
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
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;
import net.neoforged.neoforge.event.AddAttributeTooltipsEvent;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.GatherSkippedAttributeTooltipsEvent;
import mekanism.common.item.gear.ItemAtomicDisassembler;
import mekanism.common.item.gear.ItemMekaTool;
import mekanism.common.registries.MekanismModules;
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
 * <p>It's a Meka-Tool underneath, forged from one ({@link EternalMekaTool}), and a sword: it sweeps, takes a sword's
 * enchantments, and cuts as a sword does rather than digging. It keeps the Meka-Tool's modules that aren't for
 * digging: with the Teleportation Unit, a sneaking right-click teleports.
 *
 * <p>Its secondary fire is a right-click: it throws an {@link ArcBlade}, then rests. It throws only with an
 * {@link ArcBladeUnit} installed and enabled, and each unit more shortens the rest ({@link ArcBladeUnit#cooldown}). A
 * right-click on a block or creature that does something (a door, a chest, a villager) does that instead, as with any
 * item. Each throw takes {@link #ARC_COST} FE from the Blade's own charge ({@link GearPower}: a billion FE, ten throws,
 * shown as a bar under its icon); with too little, nothing is thrown (in creative, throws are free). The Dynamo Heart
 * refills it from the Uplink while it's in hand, and anything that charges items can too.
 */
@EventBusSubscriber(modid = EternalBlade.MODID)
public class EternalBladeItem extends ItemMekaTool {
    public static final ResourceKey<DamageType> DAMAGE_TYPE = ResourceKey.create(Registries.DAMAGE_TYPE, EternalBlade.id("eternal_blade"));
    public static final float DAMAGE = 10_000.0F;
    private static final double SPEED = 1.6;
    /** Ticks between Arc Blades with one Arc Blade Unit (a draft, to be set in play-testing against Entropy). */
    public static final int ARC_COOLDOWN = 30;
    /** FE a throw takes from the Blade's charge (a draft): a tick of a well-built 100M FE/t plant. */
    public static final long ARC_COST = 100_000_000L;

    public EternalBladeItem(Properties properties) {
        super(properties);
    }

    public static Item.Properties properties() {
        // A sword (it's in the swords tag): enchanted as one at a table or an anvil, and it sweeps. It keeps the
        // enchantments it was forged with too. (Mekanism makes it a single, epic item.)
        return new Item.Properties().fireResistant().enchantable(15).attributes(ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, SPEED - Attributes.DEFAULT_ATTACK_SPEED,
                        AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .build());
    }

    /**
     * Throws an Arc Blade, with an Arc Blade Unit fitted; the cooldown keeps this from being called again until it's
     * done. Sneaking, it teleports instead, with a Teleportation Unit fitted (Mekanism's own, as on a Meka-Tool).
     */
    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown() && isModuleEnabled(stack, MekanismModules.TELEPORTATION_UNIT)) return super.use(level, player, hand);
        int units = ArcBladeUnit.units(stack);
        if (units == 0) {
            if (level instanceof ServerLevel) player.sendOverlayMessage(Component.translatable("message.eternalblade.arc_blade.no_unit"));
            return InteractionResult.FAIL;
        }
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
        player.getCooldowns().addCooldown(stack, ArcBladeUnit.cooldown(units));
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResult.SUCCESS;
    }

    /** Gives a Blade that has never had an Arc Blade Unit its first (one forged before there were units, say). */
    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
        super.inventoryTick(stack, level, owner, slot);
        if (owner instanceof Player) ArcBladeUnit.fitFirst(stack, level.registryAccess());
    }

    // --- A sword, not a digger: Mekanism's Meka-Tool digs anything on its power.

    @Override
    public boolean canPerformAction(ItemInstance instance, ItemAbility ability) {
        if (ability == ItemAbilities.SWORD_SWEEP) return true;
        if (ItemAtomicDisassembler.ALWAYS_SUPPORTED_ACTIONS.contains(ability)) return false;
        return super.canPerformAction(instance, ability);
    }

    /** A sword's: cobwebs fast, bamboo at once, leaves and the like a little quicker; anything else as a hand would. */
    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        if (state.is(Blocks.COBWEB)) return 15.0F;
        if (state.is(BlockTags.SWORD_INSTANTLY_MINES)) return Float.MAX_VALUE;
        return state.is(BlockTags.SWORD_EFFICIENT) ? 1.5F : 1.0F;
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        return state.is(Blocks.COBWEB);
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity entity) {
        return true;
    }

    /** As a sword, it breaks nothing in creative. */
    @Override
    public boolean canDestroyBlock(ItemStack stack, BlockState state, Level level, BlockPos pos, LivingEntity user) {
        return !(user instanceof Player player && player.getAbilities().instabuild);
    }

    /** The Blade's hit is its own ({@link #getAttackDamageBonus}), and its speed a sword's, not the Meka-Tool's. */
    @Override
    public void adjustAttributes(ItemAttributeModifierEvent event) {
        super.adjustAttributes(event);
        event.removeModifier(Attributes.ATTACK_DAMAGE, BASE_ATTACK_DAMAGE_ID);
        event.replaceModifier(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, SPEED - Attributes.DEFAULT_ATTACK_SPEED,
                AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
    }

    // Enchanted as a sword is (Mekanism keeps any enchantment off a Meka-Tool).
    @Override
    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return stack.is(Items.ENCHANTED_BOOK) || enchantment.value().isSupportedItem(stack);
    }

    @Override
    public boolean isPrimaryItemFor(ItemStack stack, Holder<Enchantment> enchantment) {
        Optional<HolderSet<Item>> primary = enchantment.value().definition().primaryItems();
        return supportsEnchantment(stack, enchantment) && (primary.isEmpty() || stack.is(primary.get()));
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

    /** The lore, the charge and the throws it holds, then its modules while the details key is held. */
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        LoreItem.addLore(getDescriptionId(), tooltip);
        long charge = GearPower.charge(stack);
        GearPower.tooltip(tooltip, charge, GearPower.CAPACITY);
        tooltip.accept(Component.translatable("tooltip.eternalblade.arc_blades", charge / ARC_COST).withColor(EternalShield.COLOR));
        EterniumPaxelItem.moduleLines(this, stack, tooltip);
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
