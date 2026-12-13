package dev.eternalblade.story;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import dev.eternalblade.EternalBlade;
import dev.eternalblade.registry.ModAttachments;
import java.util.Collection;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * How far each player has got in the story: 0 in the prologue, 1 to 9 for the chapters, 10 for the finale and after.
 * Each chapter's first quest (its journal) and the finale's first quest run {@code /eternalblade chapter reached <n>}
 * as the player, an invisible reward FTB Quests claims for every member of the team, so a player's chapter only ever
 * goes up. Chests roll for it ({@link dev.eternalblade.loot.ChapterLootModifier}).
 *
 * <p>{@code /eternalblade chapter} says which chapter a player is in; {@code set <n> [targets]} sets it outright, for
 * testing.
 */
public final class Chapters {
    public static final int PROLOGUE = 0, FINALE = 10;

    private Chapters() {}

    public static void register(IEventBus bus) {
        bus.addListener(Chapters::onRegisterCommands);
    }

    /** The chapter {@code player} has reached. */
    public static int of(Player player) {
        return player.getData(ModAttachments.CHAPTER);
    }

    /** Records that {@code player} has reached {@code chapter}, if it's further than they'd got. */
    public static void reach(ServerPlayer player, int chapter) {
        if (chapter > of(player)) player.setData(ModAttachments.CHAPTER, chapter);
    }

    private static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal(EternalBlade.MODID)
                .then(Commands.literal("chapter").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .executes(context -> show(context.getSource(), List.of(context.getSource().getPlayerOrException())))
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(context -> show(context.getSource(), EntityArgument.getPlayers(context, "targets"))))
                        .then(Commands.literal("reached")
                                .then(Commands.argument("chapter", IntegerArgumentType.integer(PROLOGUE, FINALE))
                                        .executes(context -> {
                                            reach(context.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(context, "chapter"));
                                            return 1;
                                        })))
                        .then(Commands.literal("set")
                                .then(Commands.argument("chapter", IntegerArgumentType.integer(PROLOGUE, FINALE))
                                        .executes(context -> set(context.getSource(), List.of(context.getSource().getPlayerOrException()),
                                                IntegerArgumentType.getInteger(context, "chapter")))
                                        .then(Commands.argument("targets", EntityArgument.players())
                                                .executes(context -> set(context.getSource(), EntityArgument.getPlayers(context, "targets"),
                                                        IntegerArgumentType.getInteger(context, "chapter"))))))));
    }

    private static int show(CommandSourceStack source, Collection<ServerPlayer> players) {
        for (ServerPlayer player : players) {
            source.sendSuccess(() -> Component.literal(player.getScoreboardName() + " is in chapter " + of(player)
                    + (of(player) == PROLOGUE ? " (the prologue)" : of(player) == FINALE ? " (the finale or after)" : "")), false);
        }
        return players.size();
    }

    private static int set(CommandSourceStack source, Collection<ServerPlayer> players, int chapter) {
        for (ServerPlayer player : players) player.setData(ModAttachments.CHAPTER, chapter);
        source.sendSuccess(() -> Component.literal("Set " + players.size() + " player(s) to chapter " + chapter), true);
        return players.size();
    }
}
