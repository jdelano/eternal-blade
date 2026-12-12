package dev.eternalblade.furnace;

import dev.eternalblade.registry.ModMenus;
import ironfurnaces.container.furnaces.BlockIronFurnaceContainerBase;
import ironfurnaces.container.slots.SlotIronFurnace;
import ironfurnaces.container.slots.SlotIronFurnaceInput;
import ironfurnaces.container.slots.SlotIronFurnaceInputFactory;
import ironfurnaces.container.slots.SlotIronFurnaceOutputFactory;
import ironfurnaces.tileentity.furnaces.BlockIronFurnaceTileBase;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * The Eternium Furnace's screen handler: Iron Furnaces' own, slots, augments and settings included, except that its
 * input and output slots take four stacks, as the furnace does. (A plain slot stops at one stack whatever its container
 * holds, so those slots are swapped for ones that ask the furnace.)
 */
public class EterniumFurnaceMenu extends BlockIronFurnaceContainerBase {
    public EterniumFurnaceMenu(int id, Level level, BlockPos pos, Inventory inventory, Player player) {
        super(ModMenus.ETERNIUM_FURNACE.get(), id, level, pos, inventory, player);
        this.te = (BlockIronFurnaceTileBase) level.getBlockEntity(pos);
        for (int i = 0; i < slots.size(); i++) {
            Slot old = slots.get(i);
            if (old.container != te) continue;
            int index = old.getContainerSlot();
            Slot big = index == 0 ? new Input(te, index, old.x, old.y)
                    : index == 2 ? new Output(player, te, index, old.x, old.y)
                    : index >= 7 && index <= 12 ? new FactoryInput(index - 7, te, index, old.x, old.y)
                    : index >= 13 && index <= 18 ? new FactoryOutput(index - 13, player, te, index, old.x, old.y)
                    : null;
            if (big == null) continue;
            big.index = old.index;
            slots.set(i, big);
        }
    }

    private static final class Input extends SlotIronFurnaceInput {
        Input(BlockIronFurnaceTileBase te, int index, int x, int y) { super(te, index, x, y); }
        @Override public int getMaxStackSize(ItemStack stack) { return container.getMaxStackSize(stack); }
    }

    private static final class Output extends SlotIronFurnace {
        Output(Player player, BlockIronFurnaceTileBase te, int index, int x, int y) { super(player, te, index, x, y); }
        @Override public int getMaxStackSize(ItemStack stack) { return container.getMaxStackSize(stack); }
    }

    private static final class FactoryInput extends SlotIronFurnaceInputFactory {
        FactoryInput(int lane, BlockIronFurnaceTileBase te, int index, int x, int y) { super(lane, te, index, x, y); }
        @Override public int getMaxStackSize(ItemStack stack) { return container.getMaxStackSize(stack); }
    }

    private static final class FactoryOutput extends SlotIronFurnaceOutputFactory {
        FactoryOutput(int lane, Player player, BlockIronFurnaceTileBase te, int index, int x, int y) { super(lane, player, te, index, x, y); }
        @Override public int getMaxStackSize(ItemStack stack) { return container.getMaxStackSize(stack); }
    }
}
