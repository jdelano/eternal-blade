package dev.eternalblade.armor;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.item.LoreItem;
import dev.eternalblade.registry.ModItems;
import java.util.Map;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityInvulnerabilityCheckEvent;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The Eternal Armor's defense (DESIGN.md, "The Eternal Armor"). A player wearing all four pieces can't be hurt, the
 * way a player in creative mode can't, in every dimension but the Fold. Only what gets through creative mode gets
 * through: falling out of the world, and {@code /kill}.
 *
 * <p>In the Fold the set protects as dragonsteel does, with dragonsteel's armor and toughness ({@link ArmorStats}),
 * which each piece also gives anywhere on its own. The shield that takes Entropy's hits first waits on the Uplink.
 */
@EventBusSubscriber(modid = EternalBlade.MODID)
public final class EternalArmor {
    /** The Fold, not built yet: the ID config/storms-server.toml already assumes for it. */
    public static final ResourceKey<Level> FOLD = ResourceKey.create(Registries.DIMENSION, EternalBlade.id("fold"));
    /** Dragonsteel's full-set armor and toughness. */
    private static final int ARMOR = 36;
    private static final double TOUGHNESS = 20;

    private EternalArmor() {}

    /** A piece for {@code slot}: wearable, with its share of the set's armor and toughness. */
    public static Item.Properties properties(EquipmentSlot slot) {
        ArmorType type = switch (slot) {
            case HEAD -> ArmorType.HELMET;
            case CHEST -> ArmorType.CHESTPLATE;
            case LEGS -> ArmorType.LEGGINGS;
            default -> ArmorType.BOOTS;
        };
        // ArmorStats.split gives helmet, chestplate, leggings and boots: ArmorType's own order.
        int armor = ArmorStats.split(ARMOR)[type.ordinal()];
        Identifier modifierId = Identifier.withDefaultNamespace("armor." + type.getName());
        EquipmentSlotGroup group = EquipmentSlotGroup.bySlot(slot);
        return new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()
                .component(DataComponents.EQUIPPABLE, Equippable.builder(slot).setEquipSound(SoundEvents.ARMOR_EQUIP_NETHERITE)
                        .setAsset(ModItems.ETERNIUM_ARMOR).build())
                .attributes(ItemAttributeModifiers.builder()
                        .add(Attributes.ARMOR, new AttributeModifier(modifierId, armor, AttributeModifier.Operation.ADD_VALUE), group)
                        .add(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(modifierId, TOUGHNESS / 4,
                                AttributeModifier.Operation.ADD_VALUE), group)
                        .build());
    }

    /** All four pieces: any one missing, and the set protects only as armor does. */
    public static boolean wearsFullSet(LivingEntity entity) {
        for (Map.Entry<EquipmentSlot, DeferredItem<LoreItem>> piece : ModItems.ETERNAL_ARMOR.entrySet()) {
            if (!entity.getItemBySlot(piece.getKey()).is(piece.getValue().get())) return false;
        }
        return true;
    }

    @SubscribeEvent
    public static void onInvulnerabilityCheck(EntityInvulnerabilityCheckEvent event) {
        if (event.isInvulnerable() || !(event.getEntity() instanceof Player player)) return;
        if (event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY) || player.level().dimension().equals(FOLD)) return;
        if (wearsFullSet(player)) event.setInvulnerable(true);
    }
}
