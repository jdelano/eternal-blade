package dev.eternalblade.loot;

import dev.eternalblade.EternalBlade;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * Keeps the items the pack took out of the game (the {@code eternalblade:removed} tag, in kubegroovy/data: Corail
 * Tombstone's scrolls, tablets and the rest) out of the world, where {@link RemoveItemsModifier} can't reach. That one
 * takes them out of loot tables; but Tombstone also hands undead mobs extra drops in code (Strange Scrolls and Tablets,
 * scroll buffs, its "Nights of Nour" lore scrolls from husks), straight into their drops. So:
 * <ul>
 *   <li>a mob's drops lose them, after every mod has added its own;</li>
 *   <li>one landing in the world as a dropped item any other way is never added;</li>
 *   <li>and a player who already has some loses them when they log in.</li>
 * </ul>
 */
@EventBusSubscriber(modid = EternalBlade.MODID)
public final class RemovedItems {
    public static final TagKey<Item> TAG = TagKey.create(Registries.ITEM, EternalBlade.id("removed"));

    private RemovedItems() {}

    public static boolean removed(ItemStack stack) {
        return !stack.isEmpty() && stack.is(TAG);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDrops(LivingDropsEvent event) {
        event.getDrops().removeIf(drop -> removed(drop.getItem()));
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel && event.getEntity() instanceof ItemEntity item && removed(item.getItem())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        Inventory inventory = event.getEntity().getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (removed(inventory.getItem(i))) inventory.setItem(i, ItemStack.EMPTY);
        }
    }
}
