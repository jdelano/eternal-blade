package dev.eternalblade.story;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.eternalblade.EternalBlade;
import dev.eternalblade.loot.ChapterLootModifier;
import dev.eternalblade.registry.ModAttachments;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * What each player has unlocked for chests (John's call): something a chapter's quests ask for (the item tags
 * {@code eternalblade:chapter/1} to {@code /10}, which {@code tools/gen/quests.py} writes from the book) turns up in a
 * chest they open only once they've held one of their own, however they came by it: made, mined, dropped or handed to
 * them. Every two seconds the mod looks over each player's inventory and remembers anything new, and
 * {@link ChapterLootModifier} takes the rest out of their chests. Everything else (what no quest asks for, the
 * prologue's things and the mod's own) is always allowed. Kept per player, since Lootr rolls each player's own copy of a
 * chest; a player who had got this far before the mod kept count starts with everything from the chapters before theirs.
 *
 * <p>{@code /eternalblade unlocks [targets]} says how much of it a player has unlocked; {@code unlocks reset [targets]}
 * forgets it all, for testing.
 */
public final class Unlocks {
    private static final int CHECK_TICKS = 40;
    private static final List<TagKey<Item>> CHAPTERS = IntStream.rangeClosed(1, Chapters.FINALE)
            .mapToObj(n -> TagKey.create(Registries.ITEM, EternalBlade.id("chapter/" + n))).toList();

    /** A player's unlocks: whether they've been started off, and the ids of the items they've held. */
    public record Held(boolean started, Set<String> items) {
        public static final Held NONE = new Held(false, Set.of());
        public static final MapCodec<Held> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Codec.BOOL.fieldOf("started").forGetter(Held::started),
                Codec.STRING.listOf().<Set<String>>xmap(Set::copyOf, List::copyOf).fieldOf("items").forGetter(Held::items)
        ).apply(i, Held::new));
    }

    private Unlocks() {}

    public static void register(IEventBus bus) {
        bus.addListener(Unlocks::onPlayerTick);
        bus.addListener(Unlocks::onRegisterCommands);
    }

    /** Whether a chest may give {@code player} this stack: anything no chapter asks for, and the rest once they've held one. */
    public static boolean allows(ServerPlayer player, ItemStack stack) {
        if (ChapterLootModifier.from(stack) == 0) return true;
        return player.getData(ModAttachments.UNLOCKS).items().contains(id(stack.getItem()));
    }

    private static String id(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }

    private static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player instanceof FakePlayer || player.tickCount % CHECK_TICKS != 0) return;
        Held held = player.getData(ModAttachments.UNLOCKS);
        Set<String> found = new HashSet<>();
        if (!held.started()) {
            // Someone who got this far before the mod kept count: what the chapters behind them ask for.
            int chapter = Chapters.of(player);
            for (int n = 1; n < chapter && n <= CHAPTERS.size(); n++) {
                for (Holder<Item> item : BuiltInRegistries.ITEM.getTagOrEmpty(CHAPTERS.get(n - 1))) found.add(id(item.value()));
            }
        }
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (ChapterLootModifier.from(stack) == 0) continue;
            String id = id(stack.getItem());
            if (!held.items().contains(id)) found.add(id);
        }
        if (held.started() && found.isEmpty()) return;
        Set<String> items = new HashSet<>(held.items());
        items.addAll(found);
        player.setData(ModAttachments.UNLOCKS, new Held(true, Set.copyOf(items)));
    }

    private static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal(EternalBlade.MODID)
                .then(Commands.literal("unlocks").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .executes(context -> show(context.getSource(), List.of(context.getSource().getPlayerOrException())))
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(context -> show(context.getSource(), EntityArgument.getPlayers(context, "targets"))))
                        .then(Commands.literal("reset")
                                .executes(context -> reset(context.getSource(), List.of(context.getSource().getPlayerOrException())))
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .executes(context -> reset(context.getSource(), EntityArgument.getPlayers(context, "targets")))))));
    }

    private static int show(CommandSourceStack source, Collection<ServerPlayer> players) {
        int total = 0;
        for (TagKey<Item> tag : CHAPTERS) for (Holder<Item> ignored : BuiltInRegistries.ITEM.getTagOrEmpty(tag)) total++;
        int all = total;
        for (ServerPlayer player : players) {
            int held = player.getData(ModAttachments.UNLOCKS).items().size();
            source.sendSuccess(() -> Component.literal(player.getScoreboardName() + " has unlocked " + held + " of the "
                    + all + " things the quests ask for, for chests"), false);
        }
        return players.size();
    }

    private static int reset(CommandSourceStack source, Collection<ServerPlayer> players) {
        for (ServerPlayer player : players) player.setData(ModAttachments.UNLOCKS, new Held(true, Set.of()));
        source.sendSuccess(() -> Component.literal("Forgot what " + players.size() + " player(s) had unlocked"), true);
        return players.size();
    }
}
