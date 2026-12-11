package dev.eternalblade.forge;

import dev.eternalblade.registry.ModBlocks;
import dev.eternalblade.registry.ModMenus;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;
import org.jspecify.annotations.Nullable;

/**
 * The Eternal Forge's screen on both sides: twelve input slots, three output slots, the player's inventory, and the
 * Forge's numbers (see {@link EternalForgeBlockEntity#data()}). Button 0 is the Forge button.
 */
public class EternalForgeMenu extends AbstractContainerMenu {
    public static final int BUTTON_FORGE = 0;
    private static final int INVENTORY_START = EternalForgeBlockEntity.SLOTS;

    private final ContainerData data;
    private final ContainerLevelAccess access;
    private final @Nullable EternalForgeBlockEntity forge;

    /** The client's copy. */
    public EternalForgeMenu(int id, Inventory inventory) {
        this(id, inventory, new ItemStacksResourceHandler(EternalForgeBlockEntity.SLOTS) {
            @Override
            public boolean isValid(int index, net.neoforged.neoforge.transfer.item.ItemResource resource) {
                return index >= EternalForgeBlockEntity.INPUTS || EternalForgeBlockEntity.isIngredient(resource);
            }
        }, new SimpleContainerData(EternalForgeBlockEntity.DATA_COUNT), ContainerLevelAccess.NULL, null);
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
        for (int i = 0; i < EternalForgeBlockEntity.INPUTS; i++) {
            addSlot(new ResourceHandlerSlot(items, items::set, i, 8 + (i % 4) * 18, 20 + (i / 4) * 18));
        }
        for (int i = 0; i < EternalForgeBlockEntity.OUTPUTS; i++) {
            addSlot(new ResourceHandlerSlot(items, items::set, EternalForgeBlockEntity.INPUTS + i, 152, 20 + i * 18) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            });
        }
        addStandardInventorySlots(inventory, 8, 140);
        addDataSlots(data);
    }

    private long value(int first) {
        long value = 0;
        for (int i = 0; i < 4; i++) value |= (long) (data.get(first + i) & 0xFFFF) << (16 * i);
        return value;
    }

    /** FE put toward the job so far. */
    public long stored() {
        return value(0);
    }

    /** The job's cost in FE, or 0 with no job. */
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

    private EternalForgeBlockEntity.Job job(int shift) {
        int n = (data.get(12) >> shift) & 7;
        EternalForgeBlockEntity.Job[] jobs = EternalForgeBlockEntity.Job.values();
        return jobs[Math.min(n, jobs.length - 1)];
    }

    /** What the Forge is working on. */
    public EternalForgeBlockEntity.Job job() {
        return job(EternalForgeBlockEntity.JOB_SHIFT);
    }

    /** The armor piece the Forge button would order, or {@code NONE}. */
    public EternalForgeBlockEntity.Job ready() {
        return job(EternalForgeBlockEntity.READY_SHIFT);
    }

    /** The armor piece the Forge button ordered, or {@code NONE}. */
    public EternalForgeBlockEntity.Job ordered() {
        return job(EternalForgeBlockEntity.ORDERED_SHIFT);
    }

    public int mounted() {
        return data.get(13);
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        return id == BUTTON_FORGE && forge != null && forge.orderArmor();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < INVENTORY_START) {
            if (!moveItemStackTo(stack, INVENTORY_START, slots.size(), true)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 0, EternalForgeBlockEntity.INPUTS, false)) {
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
