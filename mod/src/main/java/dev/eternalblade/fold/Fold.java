package dev.eternalblade.fold;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.armor.EternalArmor;
import dev.eternalblade.registry.ModAttachments;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.jspecify.annotations.Nullable;

/**
 * The Fold, where Entropy is held: a pocket dimension (data/eternalblade/dimension/fold.json, a void) holding the arena
 * {@link FoldBuilder} lays out, built the first time anyone goes in. The fight's rules are in {@link FoldArena}.
 *
 * <p>Until the Fold Gate is built, commands take players in and out ({@code /eternalblade fold enter}, {@code leave},
 * {@code reset [story]} and {@code info}). Going in remembers where a player was; walking back out through Ada's lock, the field
 * on the arena's south side, takes them there.
 */
public final class Fold {
    public static final ResourceKey<Level> FOLD = EternalArmor.FOLD;
    private static final int COOLDOWN = 60;

    private Fold() {}

    public static boolean is(Level level) {
        return level.dimension().equals(FOLD);
    }

    public static void register(IEventBus bus) {
        bus.addListener(Fold::onRegisterCommands);
        bus.addListener(Fold::onLevelTick);
        bus.addListener(Fold::onChangedDimension);
        bus.addListener(Fold::onRespawn);
        bus.addListener(Fold::onLoggedIn);
    }

    private static @Nullable ServerLevel level(MinecraftServer server) {
        return server.getLevel(FOLD);
    }

    /** Takes a player into the Fold, through Ada's lock, building the arena first if it isn't. */
    public static boolean enter(ServerPlayer player) {
        ServerLevel fold = level(player.level().getServer());
        if (fold == null) {
            player.sendOverlayMessage(Component.translatable("message.eternalblade.fold.missing"));
            return false;
        }
        FoldArena.get(fold).ensureBuilt(fold);
        if (!is(player.level())) player.setData(ModAttachments.FOLD_RETURN, GlobalPos.of(player.level().dimension(), player.blockPosition()));
        Vec3 at = FoldBuilder.ARRIVAL;
        player.teleportTo(fold, at.x, at.y, at.z, Set.of(), FoldBuilder.ARRIVAL_YAW, 0.0F, false);
        player.setPortalCooldown(COOLDOWN);
        fold.playSound(null, at.x, at.y, at.z, SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), SoundSource.PLAYERS, 1.0F, 0.6F);
        FoldArena.get(fold).sendState(fold);
        return true;
    }

    /** A player walked into the field across Ada's lock. */
    public static void walkOut(ServerPlayer player) {
        if (player.isOnPortalCooldown() || player.isPassenger()) return;
        leave(player);
    }

    /** Takes a player out of the Fold to where they came in from, or to their spawn if that's gone. */
    public static void leave(ServerPlayer player) {
        if (!is(player.level())) return;
        MinecraftServer server = player.level().getServer();
        if (player.hasData(ModAttachments.FOLD_RETURN)) {
            GlobalPos back = player.getData(ModAttachments.FOLD_RETURN);
            ServerLevel level = server.getLevel(back.dimension());
            if (level != null && !is(level)) {
                player.teleportTo(level, back.pos().getX() + 0.5, back.pos().getY(), back.pos().getZ() + 0.5, Set.of(),
                        player.getYRot(), player.getXRot(), false);
                player.setPortalCooldown(COOLDOWN);
                level.playSound(null, back.pos(), SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), SoundSource.PLAYERS, 1.0F, 1.2F);
                return;
            }
        }
        player.teleport(TeleportTransition.createDefault(player, TeleportTransition.DO_NOTHING));
        player.setPortalCooldown(COOLDOWN);
    }

    private static void onLevelTick(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel level && is(level)) FoldArena.get(level).tick(level);
    }

    // --- The ending, for whoever was there when Ada walked out, once they're out too

    private static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getFrom().equals(FOLD) && event.getEntity() instanceof ServerPlayer player) deliverEnding(player);
    }

    private static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) deliverEnding(player);
    }

    private static void onLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) deliverEnding(player);
    }

    private static void deliverEnding(ServerPlayer player) {
        ServerLevel fold = level(player.level().getServer());
        if (fold != null) FoldArena.get(fold).deliverEnding(player);
    }

    // --- Commands, for testing until the Fold Gate exists

    private static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal(EternalBlade.MODID)
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("fold")
                        .then(Commands.literal("enter")
                                .executes(context -> enter(List.of(context.getSource().getPlayerOrException())))
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .executes(context -> enter(EntityArgument.getPlayers(context, "targets")))))
                        .then(Commands.literal("leave")
                                .executes(context -> leave(List.of(context.getSource().getPlayerOrException())))
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .executes(context -> leave(EntityArgument.getPlayers(context, "targets")))))
                        .then(Commands.literal("reset").executes(context -> reset(context.getSource(), false))
                                .then(Commands.literal("story").executes(context -> reset(context.getSource(), true))))
                        .then(Commands.literal("info").executes(context -> info(context.getSource())))));
    }

    private static int enter(Collection<ServerPlayer> players) {
        int count = 0;
        for (ServerPlayer player : players) {
            if (enter(player)) count++;
        }
        return count;
    }

    private static int leave(Collection<ServerPlayer> players) {
        int count = 0;
        for (ServerPlayer player : players) {
            if (!is(player.level())) continue;
            leave(player);
            count++;
        }
        return count;
    }

    /** Starts the fight over; with {@code story}, Ada's story too: she's asleep in her sealed cell again. */
    private static int reset(CommandSourceStack source, boolean story) {
        ServerLevel fold = level(source.getServer());
        if (fold == null) {
            source.sendFailure(Component.translatable("message.eternalblade.fold.missing"));
            return 0;
        }
        if (story) {
            FoldArena.get(fold).resetStory(fold);
            source.sendSuccess(() -> Component.literal("The Fold's arena is rebuilt, Entropy waits in it again, shielded, "
                    + "and Ada sleeps in her sealed cell. Entropy has never fallen."), true);
        } else {
            FoldArena.get(fold).reset(fold);
            source.sendSuccess(() -> Component.literal("The Fold's arena is rebuilt, and Entropy waits in it again, shielded."), true);
        }
        return 1;
    }

    private static int info(CommandSourceStack source) {
        ServerLevel fold = level(source.getServer());
        if (fold == null) {
            source.sendFailure(Component.translatable("message.eternalblade.fold.missing"));
            return 0;
        }
        String text = FoldArena.get(fold).describe(fold);
        source.sendSuccess(() -> Component.literal("Fold: " + text), false);
        return 1;
    }
}
