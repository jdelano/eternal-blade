package dev.eternalblade.fold;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.eternalblade.EternalBlade;
import dev.eternalblade.armor.EternalArmor;
import dev.eternalblade.breach.BreachStabilizerBlockEntity;
import dev.eternalblade.entropy.Entropy;
import dev.eternalblade.entropy.Grounding;
import dev.eternalblade.registry.ModAttachments;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jspecify.annotations.Nullable;

/**
 * The Fold, where Entropy is held: a pocket dimension (data/eternalblade/dimension/fold.json, a void) holding the arena
 * {@link FoldBuilder} lays out, built the first time anyone goes in. The fight's rules are in {@link FoldArena}.
 *
 * <p>The way in is the Fold Gate ({@link FoldGateBlockEntity}): walking into its field takes a player in, just in front
 * of Ada's lock, the field on the arena's south side. Going in remembers where a player was (in front of the Gate, on
 * the side they came from), and walking back out through Ada's lock takes them there. When a Gate collapses, the Fold
 * throws out everyone who came through it, and with no one left inside, Entropy recovers.
 *
 * <p>The Fold is sealed: every other move into it or out of it that goes through NeoForge's travel event (Mekanism
 * teleporters, Waystones, {@code /home}, a Nether portal built inside) is cancelled. Players in creative or spectator
 * mode pass, for testing. Moves that stay inside (an ender pearl's) are no business of the seal's. The {@link OuterFold},
 * outside the arena's wall, is behind the same seal, and the Gate goes there with the Outer Fold Coordinates in it.
 * Nor does power get in: blocks that share theirs across dimensions can't be set down inside
 * ({@link #NO_POWER_THROUGH}), and Flux Networks' and Powah's wireless charging pass over anyone in there
 * ({@code mixin.compat.fluxnetworks}, {@code mixin.compat.powah}). Only the Uplink reaches through, to the Dynamo Heart.
 * For game masters, commands also take players in and out ({@code /eternalblade fold enter}, {@code outer}, {@code leave},
 * {@code reset [story]} and {@code info}), {@code /eternalblade gate charge} fills the Gates nearby, and
 * {@code /eternalblade breach charge|finish} fills the Breach Stabilizers nearby or finishes their readings.
 */
public final class Fold {
    public static final ResourceKey<Level> FOLD = EternalArmor.FOLD;
    /** Blocks that would bring power through the seal, from networks that share it across dimensions (a data tag). */
    private static final TagKey<Block> NO_POWER_THROUGH = TagKey.create(Registries.BLOCK, EternalBlade.id("no_power_through_the_seal"));
    static final int COOLDOWN = 60;
    /** Set while the Fold moves a player itself, so the seal lets it through. */
    private static boolean passing;

    private Fold() {}

    public static boolean is(Level level) {
        return level.dimension().equals(FOLD);
    }

    /** Whether {@code level} is behind the seal: the Fold itself, or the {@link OuterFold} round it. */
    public static boolean sealed(Level level) {
        return sealed(level.dimension());
    }

    private static boolean sealed(ResourceKey<Level> dimension) {
        return dimension.equals(FOLD) || dimension.equals(OuterFold.OUTER_FOLD);
    }

    public static void register(IEventBus bus) {
        bus.addListener(Fold::onRegisterCommands);
        bus.addListener(Fold::onLevelTick);
        bus.addListener(Fold::onChangedDimension);
        bus.addListener(Fold::onRespawn);
        bus.addListener(Fold::onLoggedIn);
        bus.addListener(Fold::onTravel);
        bus.addListener(OuterFold::onSpawnerMob);
        bus.addListener(OuterFold::onChunkLoad);
        bus.addListener(OuterFold::onServerStopped);
        bus.addListener(Fold::onPlace);
        bus.addListener(Fold::onIncomingDamage);
    }

    private static @Nullable ServerLevel level(MinecraftServer server) {
        return server.getLevel(FOLD);
    }

    /** Takes a player into the Fold (a game master's command), through Ada's lock, building the arena first if it isn't. */
    public static boolean enter(ServerPlayer player) {
        if (!sealed(player.level())) player.setData(ModAttachments.FOLD_RETURN, GlobalPos.of(player.level().dimension(), player.blockPosition()));
        player.removeData(ModAttachments.FOLD_GATE);
        return arrive(player);
    }

    /**
     * A player walked into an open Fold Gate's field at {@code field}: they go in, to the Fold or the Outer Fold,
     * whichever the coordinates in the Gate lead to, and will come back out in front of the Gate, on the side they came
     * from. A field no open Gate holds is a stray, and goes.
     */
    public static void enterThrough(ServerPlayer player, ServerLevel level, BlockPos field) {
        if (player.isOnPortalCooldown() || player.isPassenger()) return;
        FoldGateBlockEntity gate = gateHolding(level, field);
        if (gate == null) {
            level.setBlock(field, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            return;
        }
        FoldGateFrame frame = gate.openFrame();
        Direction normal = frame.normal();
        // The side they came from: the side of the field they're on as they touch it, or behind them, if they're dead on it.
        BlockPos low = frame.at(FoldGateFrame.CONTROLLER_DX, 1);
        Vec3 middle = Vec3.atCenterOf(low);
        double side = (player.getX() - middle.x) * normal.getStepX() + (player.getZ() - middle.z) * normal.getStepZ();
        if (Math.abs(side) < 0.05) side = -(player.getLookAngle().x * normal.getStepX() + player.getLookAngle().z * normal.getStepZ());
        Direction back = side >= 0 ? normal : normal.getOpposite();
        BlockPos out = low.relative(back);
        player.setData(ModAttachments.FOLD_RETURN, GlobalPos.of(level.dimension(), out));
        player.setData(ModAttachments.FOLD_GATE, GlobalPos.of(level.dimension(), gate.getBlockPos()));
        if (gate.leadsOut()) OuterFold.arrive(player);
        else arrive(player);
    }

    /** The open Gate whose field takes in {@code field}, if any: its controller is on the frame round it. */
    private static @Nullable FoldGateBlockEntity gateHolding(ServerLevel level, BlockPos field) {
        for (BlockPos pos : BlockPos.betweenClosed(field.offset(-3, -4, -3), field.offset(3, 4, 3))) {
            if (level.getBlockEntity(pos) instanceof FoldGateBlockEntity gate && gate.openFrame() != null
                    && gate.openFrame().inOpening(field)) {
                return gate;
            }
        }
        return null;
    }

    /** Takes a player to the Fold's arrival spot, in front of Ada's lock, building the arena first if it isn't. */
    private static boolean arrive(ServerPlayer player) {
        ServerLevel fold = level(player.level().getServer());
        if (fold == null) {
            player.sendOverlayMessage(Component.translatable("message.eternalblade.fold.missing"));
            return false;
        }
        FoldArena.get(fold).ensureBuilt(fold);
        Vec3 at = FoldBuilder.ARRIVAL;
        pass(() -> player.teleportTo(fold, at.x, at.y, at.z, Set.of(), FoldBuilder.ARRIVAL_YAW, 0.0F, false));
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

    /** Takes a player out of the Fold, or the Outer Fold, to where they came in from, or to their spawn if that's gone. */
    public static void leave(ServerPlayer player) {
        if (!sealed(player.level())) return;
        MinecraftServer server = player.level().getServer();
        player.removeData(ModAttachments.FOLD_GATE);
        if (player.hasData(ModAttachments.FOLD_RETURN)) {
            GlobalPos back = player.getData(ModAttachments.FOLD_RETURN);
            ServerLevel level = server.getLevel(back.dimension());
            if (level != null && !sealed(level)) {
                pass(() -> player.teleportTo(level, back.pos().getX() + 0.5, back.pos().getY(), back.pos().getZ() + 0.5, Set.of(),
                        player.getYRot(), player.getXRot(), false));
                player.setPortalCooldown(COOLDOWN);
                level.playSound(null, back.pos(), SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), SoundSource.PLAYERS, 1.0F, 1.2F);
                return;
            }
        }
        pass(() -> player.teleport(TeleportTransition.createDefault(player, TeleportTransition.DO_NOTHING)));
        player.setPortalCooldown(COOLDOWN);
    }

    static void pass(Runnable move) {
        passing = true;
        try {
            move.run();
        } finally {
            passing = false;
        }
    }

    // --- The Gate

    /** The players in the Fold and the Outer Fold who came through the Gate at {@code gate}. */
    public static List<ServerPlayer> travelers(MinecraftServer server, GlobalPos gate) {
        List<ServerPlayer> list = new ArrayList<>();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (sealed(player.level()) && gate.equals(player.getExistingDataOrNull(ModAttachments.FOLD_GATE))) list.add(player);
        }
        return list;
    }

    /**
     * The Gate at {@code gate} closed: the Fold throws out everyone who came through it. If it led to Entropy (it
     * didn't {@code leadOut} to the Outer Fold) and no one is left fighting in there, Entropy recovers.
     */
    static void gateClosed(MinecraftServer server, GlobalPos gate, FoldGateBlockEntity.Reason reason, boolean leadOut) {
        List<ServerPlayer> out = travelers(server, gate);
        for (ServerPlayer player : out) {
            player.sendSystemMessage(reason.message());
            player.sendSystemMessage(Component.translatable("message.eternalblade.gate.thrown_out"));
            leave(player);
        }
        ServerLevel fold = level(server);
        if (leadOut || fold == null) return;
        boolean anyone = fold.players().stream().anyMatch(p -> !p.isSpectator() && !p.isCreative());
        if (anyone) return;
        FoldArena arena = FoldArena.get(fold);
        String what = arena.recover(fold) ? "entropy_recovers" : arena.fallApart(fold) ? "entropy_falls_apart" : null;
        if (what != null) {
            for (ServerPlayer player : out) player.sendSystemMessage(Component.translatable("message.eternalblade.gate." + what));
        }
    }

    /**
     * A Fold Gate opened to the Fold: once Ada is out and Entropy has fallen, the surge pulls Entropy back together for
     * a rematch. Returns whether it did.
     */
    static boolean gateOpened(MinecraftServer server) {
        ServerLevel fold = level(server);
        return fold != null && FoldArena.get(fold).reform(fold);
    }

    // --- The seal

    /** Nothing that shares its power across dimensions can be set down behind the seal, but in creative mode, for testing. */
    private static void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof Level level) || !sealed(level) || !event.getPlacedBlock().is(NO_POWER_THROUGH)) return;
        if (event.getEntity() instanceof Player player) {
            if (player.hasInfiniteMaterials()) return;
            if (!level.isClientSide()) player.sendOverlayMessage(Component.translatable("message.eternalblade.fold.no_power"));
        }
        event.setCanceled(true);
    }

    /** Every move in or out through the seal but its own is cancelled, except a player's in creative or spectator mode. */
    private static void onTravel(EntityTravelToDimensionEvent event) {
        if (passing) return;
        Entity entity = event.getEntity();
        ResourceKey<Level> from = entity.level().dimension(), to = event.getDimension();
        // The game asks about a teleport inside one dimension too (an ender pearl's, say): that goes through no seal.
        if (from.equals(to) || !sealed(from) && !sealed(to)) return;
        if (entity instanceof Player player && (player.isCreative() || player.isSpectator())) return;
        event.setCanceled(true);
        if (entity instanceof ServerPlayer player) player.sendOverlayMessage(Component.translatable("message.eternalblade.fold.sealed"));
    }

    /**
     * The seal's second line. Whatever moved a player out of the Fold or the Outer Fold without asking first (or without
     * minding the answer), the game still says so afterwards, and then they're put back where players arrive. Dying and
     * respawning isn't such a move, so whoever dies goes home as ever. Returns whether it's bringing them back.
     */
    private static boolean bringBack(ServerPlayer player, ResourceKey<Level> from, ResourceKey<Level> to) {
        if (passing || !sealed(from) || from.equals(to) || player.isCreative() || player.isSpectator()) return false;
        EternalBlade.LOGGER.info("{} left {} for {} without the Fold Gate; bringing them back", player.getScoreboardName(), from.identifier(),
                to.identifier());
        MinecraftServer server = player.level().getServer();
        // Once the move that took them out is over with.
        server.schedule(new TickTask(server.getTickCount(), () -> {
            if (player.isRemoved() || !player.isAlive() || sealed(player.level())) return;
            if (from.equals(FOLD)) arrive(player);
            else OuterFold.arrive(player);
            player.sendSystemMessage(Component.translatable("message.eternalblade.fold.sealed"));
        }));
        return true;
    }

    /** While the finishing move plays (Finisher), no player in the Fold comes to harm: nothing should end it early. */
    private static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof Player player && player.level() instanceof ServerLevel level && is(level)
                && FoldArena.get(level).inFinisher(level)) {
            event.setCanceled(true);
        }
    }

    private static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (is(level)) FoldArena.get(level).tick(level);
        else if (OuterFold.is(level)) OuterFold.tick(level);
    }

    // --- The ending, for whoever was there when Ada walked out, once they're out too

    private static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || bringBack(player, event.getFrom(), event.getTo())) return;
        if (event.getFrom().equals(FOLD)) deliverEnding(player);
    }

    private static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) deliverOwed(player);
    }

    private static void onLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        Grounding.letDown(player);
        deliverOwed(player);
    }

    /** The ending, the Cores and the trophy a player missed while they weren't on, or were dead. */
    private static void deliverOwed(ServerPlayer player) {
        deliverEnding(player);
        ServerLevel fold = level(player.level().getServer());
        if (fold != null) FoldArena.get(fold).deliverRewards(player);
    }

    private static void deliverEnding(ServerPlayer player) {
        ServerLevel fold = level(player.level().getServer());
        if (fold != null) FoldArena.get(fold).deliverEnding(player);
    }

    // --- Commands, for game masters and testing

    private static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal(EternalBlade.MODID)
                .then(Commands.literal("fold").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .then(Commands.literal("enter")
                                .executes(context -> enter(List.of(context.getSource().getPlayerOrException())))
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .executes(context -> enter(EntityArgument.getPlayers(context, "targets")))))
                        .then(Commands.literal("outer")
                                .executes(context -> enterOuter(List.of(context.getSource().getPlayerOrException())))
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .executes(context -> enterOuter(EntityArgument.getPlayers(context, "targets")))))
                        .then(Commands.literal("leave")
                                .executes(context -> leave(List.of(context.getSource().getPlayerOrException())))
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .executes(context -> leave(EntityArgument.getPlayers(context, "targets")))))
                        .then(Commands.literal("reset").executes(context -> reset(context.getSource(), false))
                                .then(Commands.literal("story").executes(context -> reset(context.getSource(), true))))
                        .then(Commands.literal("info").executes(context -> info(context.getSource())))
                        .then(Commands.literal("finish").executes(context -> finish(context.getSource())))
                        .then(Commands.literal("wake").executes(context -> wake(context.getSource())))
                        .then(Commands.literal("ending")
                                .executes(context -> ending(List.of(context.getSource().getPlayerOrException())))
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .executes(context -> ending(EntityArgument.getPlayers(context, "targets"))))))
                .then(Commands.literal("gate").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .then(Commands.literal("charge").executes(context -> chargeGates(context.getSource()))))
                .then(Commands.literal("breach").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .then(Commands.literal("charge").executes(context -> stabilizers(context.getSource(), false)))
                        .then(Commands.literal("finish").executes(context -> stabilizers(context.getSource(), true)))));
    }

    private static int enter(Collection<ServerPlayer> players) {
        int count = 0;
        for (ServerPlayer player : players) {
            if (enter(player)) count++;
        }
        return count;
    }

    private static int enterOuter(Collection<ServerPlayer> players) {
        int count = 0;
        for (ServerPlayer player : players) {
            if (OuterFold.enter(player)) count++;
        }
        return count;
    }

    /** Opens Ada's cell, as a Block of Eternium would: only once Entropy is down, and only while it's sealed. */
    private static int wake(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ServerLevel fold = level(source.getServer());
        if (fold == null) {
            source.sendFailure(Component.translatable("message.eternalblade.fold.missing"));
            return 0;
        }
        return FoldArena.get(fold).offerKey(fold, player) ? 1 : 0;
    }

    /** Plays the ending for them now, as if they had just brought Ada home, to see it again. */
    private static int ending(Collection<ServerPlayer> players) {
        for (ServerPlayer player : players) PacketDistributor.sendToPlayer(player, FoldNet.Ending.INSTANCE);
        return players.size();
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
            FoldArena arena = FoldArena.get(fold);
            arena.reset(fold);
            String ada = arena.cell() == FoldArena.SEALED ? ""
                    : " Ada's story stays where it is (" + (arena.cell() == FoldArena.OPEN ? "her cell is open" : "she's gone")
                    + "): /eternalblade fold reset story puts her back asleep in her sealed cell.";
            source.sendSuccess(() -> Component.literal("The Fold's arena is rebuilt, and Entropy waits in it again, shielded." + ada), true);
        }
        return 1;
    }

    /** Fills every Fold Gate Controller within 16 blocks of the command's source, so one with its frame and card opens. */
    private static int chargeGates(CommandSourceStack source) {
        ServerLevel level = source.getLevel();
        BlockPos at = BlockPos.containing(source.getPosition());
        int count = 0;
        for (BlockPos pos : BlockPos.betweenClosed(at.offset(-16, -8, -16), at.offset(16, 8, 16))) {
            if (level.getBlockEntity(pos) instanceof FoldGateBlockEntity gate) {
                gate.fill();
                count++;
            }
        }
        int found = count;
        if (found == 0) source.sendFailure(Component.literal("No Fold Gate Controller within 16 blocks."));
        else source.sendSuccess(() -> Component.literal("Charged " + found + " Fold Gate" + (found == 1 ? "" : "s") + "."), true);
        return found;
    }

    /**
     * Fills every Breach Stabilizer within 16 blocks of the command's source, so it can open a crack (or, open, has
     * power for its reading); with {@code finish}, finishes the reading of each that's open instead.
     */
    private static int stabilizers(CommandSourceStack source, boolean finish) {
        ServerLevel level = source.getLevel();
        BlockPos at = BlockPos.containing(source.getPosition());
        int count = 0;
        for (BlockPos pos : BlockPos.betweenClosed(at.offset(-16, -8, -16), at.offset(16, 8, 16))) {
            if (level.getBlockEntity(pos) instanceof BreachStabilizerBlockEntity stabilizer) {
                if (finish) stabilizer.finishReading();
                else stabilizer.fill();
                count++;
            }
        }
        int found = count;
        if (found == 0) source.sendFailure(Component.literal("No Breach Stabilizer within 16 blocks."));
        else source.sendSuccess(() -> Component.literal((finish ? "Finished the reading of " : "Charged ") + found + " Breach Stabilizer"
                + (found == 1 ? "" : "s") + "."), true);
        return found;
    }

    /**
     * Fells the arena's Entropy at once, whatever its body, as if the Blade of whoever runs it had struck the last blow:
     * the finishing move plays with them as the hero. Its fall counts as any fall does.
     */
    private static int finish(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        if (!(player.level() instanceof ServerLevel fold) || !is(fold)) {
            source.sendFailure(Component.literal("You have to be in the Fold, with Entropy standing there, to finish it."));
            return 0;
        }
        Entropy entropy = FoldArena.get(fold).entropy(fold);
        if (entropy == null || !entropy.isAlive()) {
            source.sendFailure(Component.literal("There's no Entropy standing in the arena to finish: /eternalblade fold reset brings it back."));
            return 0;
        }
        entropy.fellBy(player);
        source.sendSuccess(() -> Component.literal("Entropy falls to " + player.getName().getString() + "'s Blade."), true);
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
