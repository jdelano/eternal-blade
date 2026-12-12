package dev.eternalblade.compat.mysticalagriculture;

import com.blakebr0.mysticalagriculture.api.IMysticalAgriculturePlugin;
import com.blakebr0.mysticalagriculture.api.MysticalAgriculturePlugin;
import com.blakebr0.mysticalagriculture.api.crop.Crop;
import com.blakebr0.mysticalagriculture.api.crop.CropTier;
import com.blakebr0.mysticalagriculture.api.crop.CropType;
import com.blakebr0.mysticalagriculture.api.lib.LazyIngredient;
import com.blakebr0.mysticalagriculture.api.registry.ICropRegistry;
import dev.eternalblade.EternalBlade;

/**
 * A tier 1 Mystical Agriculture crop that grows The Undergarden's Forgotten Nuggets, chapter 2's square of the Eternium
 * Blend: without it they come only from each catacomb's one Forgotten Guardian and the catacombs' chests, too few for
 * every Blend. Mystical Agriculture finds this class by its annotation, and only when it's loaded; nothing else in the
 * mod touches it.
 *
 * <p>Mystical Agriculture makes the rest: the crop, Forgotten Seeds and Forgotten Essence (in its own namespace, as
 * {@code mysticalagriculture:forgotten_seeds} and {@code forgotten_essence}), the seeds' Infusion Altar recipe (a
 * Prosperity Seed Base, four Inferium Essence and four Forgotten Nuggets), and their models, its blank ones tinted in
 * the nuggets' teal. The crop's name is {@code crop.eternalblade.forgotten} in the lang file; the essence's recipe back
 * into nuggets is in the data (tools/gen/gen_data.py).
 */
@MysticalAgriculturePlugin
public final class ForgottenCropPlugin implements IMysticalAgriculturePlugin {
    /** The Forgotten Nugget's teal, a little lighter for Mystical Agriculture's grey templates. */
    private static final int COLOR = 0x50C8A0;

    @Override
    public void onRegisterCrops(ICropRegistry registry) {
        registry.register(new Crop(EternalBlade.id("forgotten"), CropTier.ONE, CropType.RESOURCE,
                LazyIngredient.tag("c:nuggets/forgotten_metal")).setColor(COLOR));
    }
}
