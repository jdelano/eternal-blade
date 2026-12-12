package dev.eternalblade.fold;

import dev.eternalblade.registry.ModBlocks;
import dev.eternalblade.registry.ModItems;
import dev.eternalblade.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;

/**
 * The Fold Gate Controller's screen on both sides: the card's slot, the player's inventory, and the Gate's numbers (see
 * {@link FoldGateBlockEntity#data()}).
 */
public class FoldGateMenu extends AbstractContainerMenu {
    /**
     * The screen's width (wider than a chest's 176, so the card slot's label fits beside it), and where the card and the
     * player's inventory sit: the inventory centred under the bars.
     */
    public static final int WIDTH = 200, CARD_X = 8, CARD_Y = 22, INVENTORY_X = (WIDTH - 9 * 18) / 2 + 1, INVENTORY_Y = 140;
    private final ContainerData data;
    private final ContainerLevelAccess access;

    /** The client's copy. */
    public FoldGateMenu(int id, Inventory inventory) {
        this(id, inventory, new ItemStacksResourceHandler(1) {
            @Override
            public boolean isValid(int index, ItemResource resource) {
                return resource.is(ModItems.FOLD_COORDINATES.get());
            }

            @Override
            protected int getCapacity(int index, ItemResource resource) {
                return 1;
            }
        }, new SimpleContainerData(FoldGateBlockEntity.DATA_COUNT), ContainerLevelAccess.NULL);
    }

    public FoldGateMenu(int id, Inventory inventory, FoldGateBlockEntity gate, ContainerLevelAccess access) {
        this(id, inventory, gate.cardSlot(), gate.data(), access);
    }

    private FoldGateMenu(int id, Inventory inventory, ItemStacksResourceHandler card, ContainerData data, ContainerLevelAccess access) {
        super(ModMenus.FOLD_GATE.get(), id);
        this.data = data;
        this.access = access;
        addSlot(new ResourceHandlerSlot(card, card::set, 0, CARD_X, CARD_Y));
        addStandardInventorySlots(inventory, INVENTORY_X, INVENTORY_Y);
        addDataSlots(data);
    }

    private long value(int first) {
        long value = 0;
        for (int i = 0; i < 4; i++) value |= (long) (data.get(first + i) & 0xFFFF) << (16 * i);
        return value;
    }

    /** FE held: the charge while it's closed, the reserve while it's open. */
    public long stored() {
        return value(0);
    }

    /** FE a tick coming in, averaged over the last second. */
    public long rate() {
        return value(4);
    }

    private boolean flag(int flag) {
        return (data.get(8) & flag) != 0;
    }

    public boolean open() {
        return flag(FoldGateBlockEntity.FLAG_OPEN);
    }

    public boolean frameWhole() {
        return flag(FoldGateBlockEntity.FLAG_FRAME);
    }

    public boolean hasCard() {
        return flag(FoldGateBlockEntity.FLAG_CARD);
    }

    /** Whether the frame's first wrong place is in its opening (something blocks it), not a missing frame. */
    public boolean problemInOpening() {
        return flag(FoldGateBlockEntity.FLAG_OPENING);
    }

    /** How many places of the frame are wrong. */
    public int problems() {
        return data.get(9);
    }

    /** Where the first of them is. */
    public BlockPos firstProblem() {
        int[] xyz = new int[3];
        for (int i = 0; i < 3; i++) xyz[i] = (data.get(10 + 2 * i) & 0xFFFF) | (data.get(11 + 2 * i) & 0xFFFF) << 16;
        return new BlockPos(xyz[0], xyz[1], xyz[2]);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index == 0) {
            if (!moveItemStackTo(stack, 1, slots.size(), true)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 0, 1, false)) {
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
        return stillValid(access, player, ModBlocks.FOLD_GATE_CONTROLLER.get());
    }
}
