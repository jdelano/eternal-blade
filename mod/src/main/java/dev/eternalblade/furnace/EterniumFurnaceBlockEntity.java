package dev.eternalblade.furnace;

import dev.eternalblade.registry.ModBlockEntities;
import ironfurnaces.Config;
import ironfurnaces.items.augments.ItemAugmentFuel;
import ironfurnaces.items.augments.ItemAugmentSpeed;
import ironfurnaces.tileentity.furnaces.BlockIronFurnaceTileBase;
import javax.annotation.Nullable;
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
 *   <li>Every operation takes one tick and smelts a whole stack: each input slot, a full stack a tick, factory slots
 *       included. Neither augment slows it (the Fuel Augment normally costs a quarter more time).</li>
 *   <li>It needs no fuel: its fire burns whenever it has something to cook. In factory mode it needs no power.</li>
 *   <li>As a generator it makes {@link #GENERATION} FE a tick, twice the Unobtainium Furnace.</li>
 * </ul>
 *
 * <p>Smelting never waits on experience. Iron Furnaces keeps a count of each recipe smelted and pays the experience out
 * when a player takes from the output; nothing caps or checks that count, so the furnace runs whether or not anyone
 * collects it (its "recipeMaxXPLevel" setting is never read). A furnace stops only when its output is full.
 */
public class EterniumFurnaceBlockEntity extends BlockIronFurnaceTileBase {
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

    @Override
    protected void smelt(@Nullable RecipeHolder<?> recipe) {
        smeltItemMult(recipe, 64);
    }

    @Override
    protected void factorySmelt(@Nullable RecipeHolder<?> recipe, int slot) {
        smeltFactoryItemMult(recipe, slot, 64);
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
