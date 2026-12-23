package dev.eternalblade.forge;

import dev.eternalblade.registry.ModBlocks;
import dev.eternalblade.registry.ModMenus;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;
import org.jspecify.annotations.Nullable;

/**
 * The Eternal Forge's screen on both sides: the 3×3 grid (slots 0 to 8, in reading order), the output (slot 9), the
 * player's inventory, and the Forge's numbers (see {@link EternalForgeBlockEntity#data()}). Button 0 is Craft.
 */
public class EternalForgeMenu extends AbstractContainerMenu {
    public static final int BUTTON_CRAFT = 0;
    /** Where the grid's top-left slot and the output are drawn. */
    public static final int GRID_X = 8, GRID_Y = 20, OUTPUT_X = 124, OUTPUT_Y = 38;
    private static final int INVENTORY_START = EternalForgeBlockEntity.SLOTS;

    private final ContainerData data;
    private final ContainerLevelAccess access;
    private final @Nullable EternalForgeBlockEntity forge;

    /** The client's copy. */
    public EternalForgeMenu(int id, Inventory inventory) {
        this(id, inventory, new ItemStacksResourceHandler(EternalForgeBlockEntity.SLOTS),
                new SimpleContainerData(EternalForgeBlockEntity.DATA_COUNT), ContainerLevelAccess.NULL, null);
    }

    public EternalForgeMenu(int id, Inventory inventory, EternalForgeBlockEntity forge, ContainerLevelAccess access) {
        this(id, inventory, forge.items(), forge.data(), access, forge);
    }

    private EternalForgeMenu(int id, Inventory inventory, ItemStacksResourceHandler items, ContainerData data,
                             ContainerLevelAccess access, @Nullable EternalForgeBlockEntity forge) {
        super(ModMenus.ETERNAL_FORGE.get(), id);
        this.data = data;
        this.access = access;
        this.forge = forge;
        for (int i = 0; i < EternalForgeBlockEntity.GRID; i++) {
            addSlot(new ResourceHandlerSlot(items, items::set, i, GRID_X + (i % 3) * 18, GRID_Y + (i / 3) * 18));
        }
        addSlot(new ResourceHandlerSlot(items, items::set, EternalForgeBlockEntity.OUTPUT, OUTPUT_X, OUTPUT_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
        addStandardInventorySlots(inventory, 8, 140);
        addDataSlots(data);
    }

    private long value(int first) {
        long value = 0;
        for (int i = 0; i < 4; i++) value |= (long) (data.get(first + i) & 0xFFFF) << (16 * i);
        return value;
    }

    /** FE put toward the craft so far. */
    public long stored() {
        return value(0);
    }

    /** What the recipe in the grid takes, in FE, or 0 with none. */
    public long cost() {
        return value(4);
    }

    /** FE a tick coming in, averaged over the last second. */
    public long rate() {
        return value(8);
    }

    private boolean flag(int flag) {
        return (data.get(12) & flag) != 0;
    }

    public boolean formed() {
        return flag(EternalForgeBlockEntity.FLAG_FORMED);
    }

    /** The grid holds a forging recipe. */
    public boolean hasRecipe() {
        return flag(EternalForgeBlockEntity.FLAG_RECIPE);
    }

    /** The output has room for what it makes. */
    public boolean room() {
        return flag(EternalForgeBlockEntity.FLAG_ROOM);
    }

    /** It's been told to make it, and is taking power. */
    public boolean crafting() {
        return flag(EternalForgeBlockEntity.FLAG_CRAFTING);
    }

    /** Presses of Craft (or redstone pulses) waiting. */
    public int queued() {
        return (data.get(12) >> EternalForgeBlockEntity.QUEUED_SHIFT) & 0x7F;
    }

    public int mounted() {
        return data.get(13);
    }

    /** What the recipe in the grid makes, as a new item, or empty. */
    public ItemStack preview() {
        int id = (data.get(14) & 0xFFFF) | (data.get(15) & 0xFFFF) << 16;
        if (id < 0) return ItemStack.EMPTY;
        Item item = BuiltInRegistries.ITEM.byId(id);
        return item == null ? ItemStack.EMPTY : new ItemStack(item, Math.max(1, data.get(16)));
    }

    /** How many times over the grid's items make its recipe, counting the craft under way: the most presses that can wait. */
    public int batches() {
        int batches = Integer.MAX_VALUE;
        for (int i = 0; i < EternalForgeBlockEntity.GRID; i++) {
            if (slots.get(i).hasItem()) batches = Math.min(batches, slots.get(i).getItem().getCount());
        }
        return batches == Integer.MAX_VALUE ? 0 : batches;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id != BUTTON_CRAFT || forge == null) return false;
        forge.press();
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < INVENTORY_START) {
            if (!moveItemStackTo(stack, INVENTORY_START, slots.size(), true)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 0, EternalForgeBlockEntity.GRID, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        if (stack.getCount() == original.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return original;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.ETERNAL_FORGE.get());
    }
}
