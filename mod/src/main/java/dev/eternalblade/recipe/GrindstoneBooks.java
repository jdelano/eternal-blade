package dev.eternalblade.recipe;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.GrindstoneEvent;
import org.jspecify.annotations.Nullable;

/**
 * The grindstone takes enchantments off onto a book (John's call), so ones found on gear can go onto the armor, sword
 * and pickaxe chains at an anvil. An enchanted piece in the top slot and a plain book in the bottom one make an
 * enchanted book of the piece's enchantments; taking it leaves the piece in the top slot without them. Curses stay on
 * the piece, as at any grindstone, and so does any enchantment the item comes with when it's made. It takes one book
 * from a stack and gives no experience: the enchantments are kept, not ground away.
 *
 * <p>The grindstone's bottom slot takes a plain book through {@code mixin.inventory.GrindstoneBookSlotMixin}; its top slot still
 * doesn't, so a book can only go below.
 */
public final class GrindstoneBooks {
    private GrindstoneBooks() {}

    public static void register(IEventBus bus) {
        bus.addListener(GrindstoneBooks::onPlace);
        bus.addListener(GrindstoneBooks::onTake);
    }

    /** Whether {@code stack} is a book the grindstone can put enchantments on: a plain one. */
    public static boolean isBlank(ItemStack stack) {
        return stack.is(Items.BOOK);
    }

    /** What taking the book leaves: the piece without its enchantments, and the book they went onto. */
    private record Split(ItemStack piece, ItemStack book) {}

    /** The split of {@code top} onto the book in {@code bottom}, or null if there's nothing to take off. */
    private static @Nullable Split split(ItemStack top, ItemStack bottom) {
        if (!isBlank(bottom) || top.getCount() != 1 || top.is(Items.ENCHANTED_BOOK) || isBlank(top)) return null;
        ItemEnchantments on = top.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        ItemEnchantments made = top.getPrototype().getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        ItemEnchantments.Mutable taken = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        ItemEnchantments.Mutable kept = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        for (var entry : on.entrySet()) {
            Holder<Enchantment> enchantment = entry.getKey();
            boolean stays = enchantment.is(EnchantmentTags.CURSE) || made.getLevel(enchantment) > 0;
            (stays ? kept : taken).set(enchantment, entry.getIntValue());
        }
        if (taken.keySet().isEmpty()) return null;

        ItemStack piece = top.copy();
        ItemEnchantments left = kept.toImmutable();
        piece.set(DataComponents.ENCHANTMENTS, left);
        // As the grindstone does when it strips a piece: the anvil's cost of past work starts again from what's left.
        int cost = 0;
        for (int i = 0; i < left.size(); i++) cost = AnvilMenu.calculateIncreasedRepairCost(cost);
        piece.set(DataComponents.REPAIR_COST, cost);

        ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);
        book.set(DataComponents.STORED_ENCHANTMENTS, taken.toImmutable());
        return new Split(piece, book);
    }

    private static void onPlace(GrindstoneEvent.OnPlaceItem event) {
        if (!isBlank(event.getBottomItem())) return;
        Split split = split(event.getTopItem(), event.getBottomItem());
        if (split == null) {
            // A book under anything else makes nothing.
            event.setCanceled(true);
            return;
        }
        event.setOutput(split.book());
        event.setXp(0);
    }

    private static void onTake(GrindstoneEvent.OnTakeItem event) {
        Split split = split(event.getTopItem(), event.getBottomItem());
        if (split == null) return;
        ItemStack books = event.getBottomItem();
        event.setNewTopItem(split.piece());
        event.setNewBottomItem(books.getCount() > 1 ? books.copyWithCount(books.getCount() - 1) : ItemStack.EMPTY);
        event.setXp(0);
    }
}
