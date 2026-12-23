package dev.eternalblade.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.eternalblade.EternalBlade;
import dev.eternalblade.story.Chapters;
import dev.eternalblade.story.Unlocks;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import java.util.stream.IntStream;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.neoforged.neoforge.common.util.FakePlayer;

/**
 * Suits every chest a player opens to the chapter they're in ({@link Chapters}; John's call). Lootr rolls each player's
 * own copy of a chest the first time they open it, with them in the roll, so in a team each gets loot for how far they
 * have got.
 *
 * <ul>
 * <li><b>Nothing from later chapters:</b> anything the quest book first asks for in a later chapter is taken out (the
 * item tags {@code eternalblade:chapter/1} to {@code /10}, which {@code tools/gen/quests.py} writes from the book), and
 * each stack taken out is made up with a roll from the player's own chapter.</li>
 * <li><b>Nothing they haven't had:</b> anything those tags hold that the player has never held is taken out and made up
 * the same way, so a chest never gives away a chapter's things before the player has one of their own
 * ({@link Unlocks}; John's call). A make-up roll keeps only what they may have: three tries at their chapter's pool,
 * then one at each chapter's before it, since early in a chapter little of its own is unlocked.</li>
 * <li><b>Nothing from another world:</b> anything found in only one dimension (the item tags
 * {@code eternalblade:from/<namespace>/<path>}, all of them in {@code eternalblade:dimension_bound}, written by
 * {@code tools/gen/gen_data.py}) is taken out of a chest in any other, and made up the same way (John's call). The
 * chapter pools roll such things only where they're at home, and anything that slips through is dropped.</li>
 * <li><b>Something from this chapter:</b> with {@code chance}, one more roll from the player's chapter
 * ({@code eternalblade:chapter_loot/chapter_<n>}, written by {@code tools/gen/gen_data.py}).</li>
 * </ul>
 *
 * <p>Only what a player opens: a chest, barrel or chest minecart, not a block's or a mob's drops, fishing, a trial
 * vault, brushing, or a machine's fake player. The companion mod's own chests (the vaults, the camps, Ada's workshop) are left as they are, and
 * so are its items wherever they turn up (a journal or Schematic in a chest is always meant to be there).
 */
public class ChapterLootModifier extends LootModifier {
    public static final MapCodec<ChapterLootModifier> CODEC = RecordCodecBuilder.mapCodec(i -> codecStart(i)
            .and(Codec.floatRange(0.0f, 1.0f).fieldOf("chance").forGetter(m -> m.chance))
            .apply(i, ChapterLootModifier::new));

    private static final List<TagKey<Item>> FROM = IntStream.rangeClosed(0, Chapters.FINALE)
            .mapToObj(n -> TagKey.create(Registries.ITEM, EternalBlade.id("chapter/" + n))).toList();
    /** Everything found in only one dimension (or a few). */
    private static final TagKey<Item> BOUND = TagKey.create(Registries.ITEM, EternalBlade.id("dimension_bound"));

    private final float chance;

    public ChapterLootModifier(LootItemCondition[] conditions, int priority, float chance) {
        super(conditions, priority);
        this.chance = chance;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        if (!(context.getOptionalParameter(LootContextParams.THIS_ENTITY) instanceof ServerPlayer player) || player instanceof FakePlayer) return loot;
        if (context.hasParameter(LootContextParams.BLOCK_STATE) || context.hasParameter(LootContextParams.DAMAGE_SOURCE)
                || context.hasParameter(LootContextParams.TOOL)) return loot;
        Identifier table = context.getQueriedLootTableId();
        if (table.getNamespace().equals(EternalBlade.MODID) || table.getPath().startsWith("archaeology/")) return loot;

        int chapter = Chapters.of(player);
        TagKey<Item> home = home(context.getLevel().dimension());
        int heldBack = 0;
        for (int i = loot.size() - 1; i >= 0; i--) {
            ItemStack stack = loot.get(i);
            if (from(stack) > chapter || elsewhere(stack, home) || !Unlocks.allows(player, stack)) {
                loot.remove(i);
                heldBack++;
            }
        }
        ObjectArrayList<ItemStack> added = new ObjectArrayList<>();
        for (int i = 0; i < heldBack; i++) makeUp(context, player, chapter, home, added);
        if (context.getRandom().nextFloat() < chance) makeUp(context, player, chapter, home, added);
        loot.addAll(added);
        return loot;
    }

    /**
     * One roll's worth of what {@code player} may have: up to three tries at their chapter's pool, then one at each
     * earlier chapter's, down to the prologue's; nothing if every try comes up empty.
     */
    private static void makeUp(LootContext context, ServerPlayer player, int chapter, TagKey<Item> home, List<ItemStack> into) {
        for (int attempt = 0; attempt < 3 + chapter; attempt++) {
            int n = attempt < 3 ? chapter : chapter - (attempt - 2);
            LootTable pool = context.getLevel().getServer().reloadableRegistries()
                    .getLootTable(ResourceKey.create(Registries.LOOT_TABLE, EternalBlade.id("chapter_loot/chapter_" + n)));
            ObjectArrayList<ItemStack> rolled = new ObjectArrayList<>();
            pool.getRandomItemsRaw(context, LootTable.createStackSplitter(context.getLevel(), rolled::add));
            rolled.removeIf(stack -> elsewhere(stack, home) || !Unlocks.allows(player, stack));
            if (!rolled.isEmpty()) {
                into.addAll(rolled);
                return;
            }
        }
    }

    /** The tag of what's at home in {@code world}: {@code eternalblade:from/<namespace>/<path>}. */
    static TagKey<Item> home(ResourceKey<Level> world) {
        Identifier id = world.identifier();
        return TagKey.create(Registries.ITEM, EternalBlade.id("from/" + id.getNamespace() + "/" + id.getPath()));
    }

    /** Whether this stack is found only in other worlds than the one whose tag is {@code home}. */
    static boolean elsewhere(ItemStack stack, TagKey<Item> home) {
        return stack.is(BOUND) && !stack.is(home);
    }

    /** The chapter whose quests first ask for this stack's item: 0 if none does, or if it's one of the mod's own. */
    public static int from(ItemStack stack) {
        if (stack.isEmpty() || BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace().equals(EternalBlade.MODID)) return 0;
        for (int n = 1; n < FROM.size(); n++) {
            if (stack.is(FROM.get(n))) return n;
        }
        return 0;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
