package dev.eternalblade.relic;

import dev.eternalblade.EternalBlade;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.Item;

/**
 * The nine Relics, in chapter order. Each is made from its chapter's Meridian Schematic.
 *
 * <p>What a Relic protects against is partly data, so the pack can tune it without a new build of the mod:
 * <ul>
 *   <li>{@link #immuneTo()}: damage types its wearer takes no damage from
 *       ({@code data/eternalblade/tags/damage_type/relic_immune/<relic>.json}).
 *   <li>{@link #blocks()}: effects that can't be applied to its wearer
 *       ({@code data/eternalblade/tags/mob_effect/relic_blocks/<relic>.json}).
 * </ul>
 * The rest of each perk is code, in {@link RelicItem} and {@link RelicEvents}.
 */
public enum Relic {
    TIDEWALKERS_ASTROLABE(1, "tidewalkers_astrolabe", "astrolabe"),
    LAST_BREATH_LOCKET(2, "last_breath_locket", "locket"),
    EMBER_CORE(3, "ember_core", "ember_core"),
    SKYWARD_GYROSCOPE(4, "skyward_gyroscope", "gyroscope"),
    LEADHEART_FILTER(5, "leadheart_filter", "leadheart"),
    STORMEYE_ANCHOR(6, "stormeye_anchor", "stormeye"),
    LUMEN_LENS(7, "lumen_lens", "lumen_lens"),
    STARBREATH_REGULATOR(8, "starbreath_regulator", "starbreath"),
    DYNAMO_HEART(9, "dynamo_heart", "dynamo_heart");

    private final int chapter;
    private final String id;
    private final String schematicId;
    private final TagKey<DamageType> immuneTo;
    private final TagKey<MobEffect> blocks;
    private Supplier<? extends Item> item = () -> null;
    private Supplier<? extends Item> schematic = () -> null;

    Relic(int chapter, String id, String schematicSuffix) {
        this.chapter = chapter;
        this.id = id;
        this.schematicId = "schematic_" + schematicSuffix;
        this.immuneTo = TagKey.create(Registries.DAMAGE_TYPE, EternalBlade.id("relic_immune/" + id));
        this.blocks = TagKey.create(Registries.MOB_EFFECT, EternalBlade.id("relic_blocks/" + id));
    }

    public int chapter() {
        return chapter;
    }

    public String id() {
        return id;
    }

    public String schematicId() {
        return schematicId;
    }

    public TagKey<DamageType> immuneTo() {
        return immuneTo;
    }

    public TagKey<MobEffect> blocks() {
        return blocks;
    }

    public Item item() {
        return item.get();
    }

    public Item schematic() {
        return schematic.get();
    }

    /** Called once by the item registry, which creates the Relic and Schematic items. */
    public void bind(Supplier<? extends Item> item, Supplier<? extends Item> schematic) {
        this.item = item;
        this.schematic = schematic;
    }

    public static Relic byChapter(int chapter) {
        return values()[chapter - 1];
    }
}
