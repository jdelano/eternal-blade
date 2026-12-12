package dev.eternalblade.furnace;

import dev.eternalblade.registry.ModBlockEntities;
import ironfurnaces.Config;
import ironfurnaces.items.augments.ItemAugmentFuel;
import ironfurnaces.items.augments.ItemAugmentSpeed;
import ironfurnaces.tileentity.furnaces.BlockIronFurnaceTileBase;
import javax.annotation.Nullable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.common.ModConfigSpec.IntValue;

/**
 * The Eternium Furnace: Iron Furnaces' furnace at its best, and then some. It is Iron Furnaces' own furnace underneath
 * (BlockIronFurnaceTileBase), so it takes every augment, side setting and redstone mode the others do, and works with
 * their GUI, settings copier and packets.
 *
 * <p>Where it goes further than the best of them (the Unobtainium Furnace: a tick an operation, 64 items at a time,
 * when its metals exist):
 * <ul>
 *   <li>Its slots hold four stacks each ({@link #STACKS}: 256 of anything that stacks to 64), and every tick each input
 *       slot smelts all it holds into its output, factory slots included. Neither augment slows it (the Fuel Augment
 *       normally costs a quarter more time).</li>
 *   <li>It needs no fuel: its fire burns whenever it has something to cook. In factory mode it needs no power.</li>
 *   <li>As a generator it makes {@link #GENERATION} FE a tick, twice the Unobtainium Furnace.</li>
 * </ul>
 *
 * <p>Smelting never waits on experience. Iron Furnaces keeps a count of each recipe smelted and pays the experience out
 * when a player takes from the output; nothing caps or checks that count, so the furnace runs whether or not anyone
 * collects it (its "recipeMaxXPLevel" setting is never read). A furnace stops only when its output is full.
 */
public class EterniumFurnaceBlockEntity extends BlockIronFurnaceTileBase {
    /** How many normal stacks a slot holds: 256 of anything that stacks to 64. */
    public static final int STACKS = 4;
    /** FE a tick in generator mode, before augments: twice the Unobtainium Furnace's default. */
    public static final int GENERATION = 10_000;
    /** Burn time kept on the fire while there's something to cook; it dies down within a second of running out. */
    private static final int FIRE = 20;

    public EterniumFurnaceBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ETERNIUM_FURNACE.get(), pos, state);
    }

    /** Runs before Iron Furnaces' own tick: keeps the fire burning while there's input, and a factory's power full. */
    public static void tick(Level level, BlockPos pos, BlockState state, EterniumFurnaceBlockEntity furnace) {
        if (furnace.isFactory()) {
            furnace.setEnergy(furnace.getCapacity());
        } else if (furnace.isFurnace() && !furnace.getItem(0).isEmpty()) {
            furnace.furnaceBurnTime = FIRE;
            furnace.recipesUsed = FIRE; // the GUI's flame shows burn time over this: full
            // Iron Furnaces lights the block when its fire starts during its tick; this one starts before it, so light it here.
            // It goes out the usual way, when the fire dies down.
            if (!state.getValue(BlockStateProperties.LIT)) level.setBlock(pos, state = state.setValue(BlockStateProperties.LIT, true), 3);
        }
        BlockIronFurnaceTileBase.tick(level, pos, state, furnace);
    }

    @Override
    public int getCookTime() {
        return 1;
    }

    @Override
    protected int getFactoryCookTime(int slot) {
        return 1;
    }

    // --- Four stacks a slot, all smelted at once. Iron Furnaces' own smelting stops at 64 in the output, so these replace
    // it: the furnace slot (0 into 2) and each factory slot (into the one six along).

    @Override
    protected boolean canSmelt(@Nullable RecipeHolder<?> recipe) {
        return canCook(recipe, 0, 2);
    }

    @Override
    protected boolean canFactorySmelt(@Nullable RecipeHolder<?> recipe, int slot) {
        return canCook(recipe, slot, slot + 6);
    }

    @Override
    protected void smelt(@Nullable RecipeHolder<?> recipe) {
        cook(recipe, 0, 2);
    }

    @Override
    protected void factorySmelt(@Nullable RecipeHolder<?> recipe, int slot) {
        cook(recipe, slot, slot + 6);
    }

    private static ItemStack result(@Nullable RecipeHolder<?> recipe, ItemStack input) {
        return recipe != null && recipe.value() instanceof AbstractCookingRecipe cooking
                ? cooking.assemble(new SingleRecipeInput(input)) : ItemStack.EMPTY;
    }

    private boolean canCook(@Nullable RecipeHolder<?> recipe, int in, int out) {
        ItemStack input = getItem(in);
        if (input.isEmpty()) return false;
        ItemStack result = result(recipe, input);
        if (result.isEmpty()) return false;
        ItemStack output = getItem(out);
        return output.isEmpty() || ItemStack.isSameItemSameComponents(output, result)
                && output.getCount() + result.getCount() <= getMaxStackSize(output);
    }

    /** Smelts everything in the input that the output has room for, in one go. */
    private void cook(@Nullable RecipeHolder<?> recipe, int in, int out) {
        if (!canCook(recipe, in, out)) return;
        ItemStack input = getItem(in), output = getItem(out), result = result(recipe, input);
        int room = getMaxStackSize(result) - output.getCount();
        int count = Math.min(input.getCount(), room / result.getCount());
        if (count <= 0) return;
        if (output.isEmpty()) setItem(out, result.copyWithCount(result.getCount() * count));
        else output.grow(result.getCount() * count);
        if (level != null && !level.isClientSide()) recipes.addTo(recipe.id(), count); // the experience, paid out on taking
        input.shrink(count);
    }

    @Override
    public int getMaxStackSize() {
        return 64 * STACKS;
    }

    /** Four stacks of anything that stacks; one of anything that doesn't. Pipes and hoppers fill to this too. */
    @Override
    public int getMaxStackSize(ItemStack stack) {
        int max = stack.getMaxStackSize();
        return max <= 1 ? max : max * STACKS;
    }

    /** Taken a stack at a time (by a click, a pipe or a hopper), so no one ends up holding more than a stack. */
    @Override
    public ItemStack removeItem(int slot, int count) {
        ItemStack stack = getItem(slot);
        return super.removeItem(slot, stack.isEmpty() ? count : Math.min(count, stack.getMaxStackSize()));
    }

    // A saved item stack holds at most 99, so stacks are saved at 99 at most, with their real counts beside them.

    @Override
    protected void saveAdditional(ValueOutput output) {
        int[] counts = new int[inventory.size()];
        for (int i = 0; i < counts.length; i++) {
            ItemStack stack = inventory.get(i);
            counts[i] = stack.getCount();
            if (stack.getCount() > 99) stack.setCount(99);
        }
        try {
            super.saveAdditional(output);
        } finally {
            for (int i = 0; i < counts.length; i++) if (!inventory.get(i).isEmpty()) inventory.get(i).setCount(counts[i]);
        }
        output.putIntArray("EterniumCounts", counts);
    }

    @Override
    public void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        input.getIntArray("EterniumCounts").ifPresent(counts -> {
            for (int i = 0; i < Math.min(counts.length, inventory.size()); i++) {
                ItemStack stack = inventory.get(i);
                if (!stack.isEmpty() && counts[i] > stack.getCount()) stack.setCount(counts[i]);
            }
        });
    }

    @Override
    public int getGeneration() {
        var augment = getItem(4).getItem();
        if (augment instanceof ItemAugmentSpeed) return GENERATION * 2;
        if (augment instanceof ItemAugmentFuel) return GENERATION * 3 / 4;
        return GENERATION;
    }

    /** Not used for cooking (getCookTime is overridden); Iron Furnaces' base class only reads it to work cook times out. */
    @Override
    public IntValue getCookTimeConfig() {
        return Config.unobtainiumFurnaceSpeed;
    }

    @Override
    public int getTier() {
        return 2; // every augment slot, six factory slots, the largest energy buffer
    }

    @Override
    public String IgetName() {
        return "container.eternalblade.eternium_furnace";
    }

    @Override
    public AbstractContainerMenu IcreateMenu(int id, Inventory inventory, Player player) {
        return new EterniumFurnaceMenu(id, level, worldPosition, inventory, player);
    }
}
