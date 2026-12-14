package dev.eternalblade.compat.mysticalagriculture;

import com.blakebr0.mysticalagriculture.api.IMysticalAgriculturePlugin;
import com.blakebr0.mysticalagriculture.api.MysticalAgriculturePlugin;
import com.blakebr0.mysticalagriculture.api.crop.Crop;
import com.blakebr0.mysticalagriculture.api.crop.CropTier;
import com.blakebr0.mysticalagriculture.api.crop.CropType;
import com.blakebr0.mysticalagriculture.api.lib.LazyIngredient;
import com.blakebr0.mysticalagriculture.api.registry.IAugmentRegistry;
import com.blakebr0.mysticalagriculture.api.registry.ICropRegistry;
import com.blakebr0.mysticalagriculture.api.tinkering.Augment;
import com.blakebr0.mysticalagriculture.api.tinkering.AugmentType;
import dev.eternalblade.EternalBlade;
import java.util.EnumSet;
import net.minecraft.resources.Identifier;

/**
 * The pack's own Mystical Agriculture crops, cloggrum, Forgotten Nuggets, utheric clusters and desh, and its one augment, Radiation Shielding. Mystical Agriculture finds this class by its annotation and calls it while
 * it registers its crops, then makes each crop's block, seeds and essence (as mysticalagriculture:&lt;name&gt;_seeds and
 * _essence), their tinted models and the seeds' Infusion Altar recipe itself. Only the crop's name (lang, as
 * crop.eternalblade.&lt;name&gt;) and the essence's crafting recipe come from this mod.
 */
@MysticalAgriculturePlugin
public final class EternalBladeCrops implements IMysticalAgriculturePlugin {
    /**
     * Cloggrum, The Undergarden's common metal, as a tier 1 crop: its seeds are a Prosperity Seed Base with Inferium
     * Essence and cloggrum ingots, and the Purity Censer takes two of them. Tinted the brown of a cloggrum ingot.
     */
    public static final Identifier CLOGGRUM = EternalBlade.id("cloggrum");
    /**
     * The Forgotten Nugget, chapter 2's square of the Eternium Blend, as a tier 1 crop: otherwise they come only from each
     * catacomb's one Forgotten Guardian and the catacombs' chests, too few for every Blend. Its seeds are a Prosperity
     * Seed Base with Inferium Essence and four Forgotten Nuggets. Tinted the nuggets' teal, a little lighter.
     */
    public static final Identifier FORGOTTEN = EternalBlade.id("forgotten");
    /**
     * The Utheric Cluster, utherium's raw ore, as a tier 2 crop (John's call), one tier above cloggrum as utherium armor
     * is above cloggrum's. Its essence makes clusters, not crystals, so they still go through the Infuser with rogdorium:
     * the crop saves the mining, not the purifying. Its seeds are a Prosperity Seed Base with four Prudentium Essence and
     * four Utheric Clusters (the clusters have no tag). Tinted a little lighter than a Utherium Crystal's red.
     */
    public static final Identifier UTHERIC = EternalBlade.id("utheric");
    /**
     * Desh, Stellaris's Moon metal, as a tier 4 crop (John's call), so the Advanced Space Modules, the Dynamo Heart and the
     * Stabilizer don't each need another trip to the Moon. Its seeds take desh blocks, not ingots (John's call too), so
     * the first good haul from the Moon still comes first: a Prosperity Seed Base with four Imperium Essence and four
     * desh blocks. Tinted the orange of a desh ingot.
     */
    public static final Identifier DESH = EternalBlade.id("desh");

    /**
     * Radiation Shielding, a tier 3 armor augment (John's idea): on any piece of Mystical Agriculture armor from Tertium
     * up, it keeps out Mekanism's radiation as a whole Hazmat suit does, so Tertium armor can go down into Oren's bunker.
     * The augment itself does nothing each tick: compat/mekanism/RadiationShielding gives a piece carrying it Mekanism's
     * radiation shielding. Mystical Agriculture makes its item (mysticalagriculture:radiation_shielding_augment) and
     * names it from augment.eternalblade.radiation_shielding; its model and its Infusion Altar recipe (a Blank Augment
     * with the four Hazmat pieces and four Tertium Essence) come from tools/gen/gen_data.py. Hazmat orange over lead grey.
     */
    public static final Identifier RADIATION_SHIELDING = EternalBlade.id("radiation_shielding");
    private static Augment radiationShielding;

    /** The Radiation Shielding augment, once Mystical Agriculture has registered it (null before). */
    public static Augment radiationShielding() {
        return radiationShielding;
    }

    @Override
    public void onRegisterAugments(IAugmentRegistry registry) {
        radiationShielding = new Augment(RADIATION_SHIELDING, 3, EnumSet.of(AugmentType.ARMOR), 0xF08A24, 0x5B6670);
        registry.register(radiationShielding);
    }

    @Override
    public void onRegisterCrops(ICropRegistry registry) {
        registry.register(new Crop(CLOGGRUM, CropTier.ONE, CropType.RESOURCE, 0x8F7A63, LazyIngredient.tag("c:ingots/cloggrum")));
        registry.register(new Crop(FORGOTTEN, CropTier.ONE, CropType.RESOURCE, 0x50C8A0, LazyIngredient.tag("c:nuggets/forgotten_metal")));
        registry.register(new Crop(UTHERIC, CropTier.TWO, CropType.RESOURCE, 0xB8443C, LazyIngredient.item("undergarden:utheric_cluster")));
        registry.register(new Crop(DESH, CropTier.FOUR, CropType.RESOURCE, 0xC07849, LazyIngredient.tag("c:storage_blocks/desh")));
    }
}
