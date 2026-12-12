package dev.eternalblade.compat.mysticalagriculture;

import com.blakebr0.mysticalagriculture.api.IMysticalAgriculturePlugin;
import com.blakebr0.mysticalagriculture.api.MysticalAgriculturePlugin;
import com.blakebr0.mysticalagriculture.api.crop.Crop;
import com.blakebr0.mysticalagriculture.api.crop.CropTier;
import com.blakebr0.mysticalagriculture.api.crop.CropType;
import com.blakebr0.mysticalagriculture.api.lib.LazyIngredient;
import com.blakebr0.mysticalagriculture.api.registry.ICropRegistry;
import dev.eternalblade.EternalBlade;
import net.minecraft.resources.Identifier;

/**
 * The pack's own Mystical Agriculture crops: cloggrum and Forgotten Nuggets. Mystical Agriculture finds this class by its annotation and calls it while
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

    @Override
    public void onRegisterCrops(ICropRegistry registry) {
        registry.register(new Crop(CLOGGRUM, CropTier.ONE, CropType.RESOURCE, 0x8F7A63, LazyIngredient.tag("c:ingots/cloggrum")));
        registry.register(new Crop(FORGOTTEN, CropTier.ONE, CropType.RESOURCE, 0x50C8A0, LazyIngredient.tag("c:nuggets/forgotten_metal")));
    }
}
