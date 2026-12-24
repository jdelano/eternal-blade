package dev.eternalblade.power;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.armor.EternalShield;
import dev.eternalblade.registry.ModEffects;
import dev.eternalblade.relic.Relic;
import dev.eternalblade.relic.Relics;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/**
 * The Dynamo Heart's perk (worn as a Relic, or in the Eternal Crown): wireless power from the wearer's Uplinks, in any
 * dimension. Every tick it draws on their reserve ({@link UplinkReserves}): first to fill the Eternal Armor's shield,
 * if they wear the chestplate, up to {@link EternalShield#RECHARGE_PER_TICK}, then to charge whatever powered gear they
 * wear or hold (armor, the off hand and the
 * selected slot: a MekaSuit, say, or the rest of the Eternal gear and the Blade, which keep their own charge:
 * {@link GearPower}).
 *
 * <p>The commands (game masters only) are for testing: {@code /eternalblade shield fill|empty [players]} and
 * {@code /eternalblade uplink fill|empty|info [players]}.
 */
@EventBusSubscriber(modid = EternalBlade.MODID)
public final class DynamoHeart {
    /** What it charges after the shield: the armor slots and the off hand (the selected slot is added each tick). */
    private static final int[] WORN = {36, 37, 38, 39, Inventory.SLOT_OFFHAND};

    private DynamoHeart() {}

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.isSpectator()) return;
        if (!Relics.isWearing(player, Relic.DYNAMO_HEART)) return;
        UplinkReserves reserves = UplinkReserves.get(player.level().getServer());
        UUID id = player.getUUID();
        long spare = reserves.reserve(id);
        if (spare <= 0) return;
        // The shield first.
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (EternalShield.isChestplate(chest) && !player.hasEffect(ModEffects.DRAINED)) {
            long fe = EternalShield.charge(chest);
            long put = Math.min(Math.min(spare, EternalShield.RECHARGE_PER_TICK), EternalShield.CAPACITY - fe);
            if (put > 0) {
                EternalShield.setCharge(chest, fe + put);
                reserves.take(id, put);
                spare -= put;
            }
        }
        // Then powered gear, worn or in hand.
        int selected = player.getInventory().getSelectedSlot();
        for (int i = 0; i <= WORN.length && spare > 0; i++) {
            int slot = i < WORN.length ? WORN[i] : selected;
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.isEmpty() || EternalShield.isChestplate(stack)) continue;
            ItemAccess access = ItemAccess.forPlayerSlot(player, slot);
            EnergyHandler energy = access.getCapability(Capabilities.Energy.ITEM);
            if (energy == null) continue;
            try (Transaction tx = Transaction.openRoot()) {
                int put = energy.insert((int) Math.min(spare, Integer.MAX_VALUE), tx);
                if (put > 0) {
                    tx.commit();
                    reserves.take(id, put);
                    spare -= put;
                }
            }
        }
    }

    // --- Commands, for testing

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal(EternalBlade.MODID)
                .then(Commands.literal("shield").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .then(players("fill", (source, players) -> shield(source, players, EternalShield.CAPACITY)))
                        .then(players("empty", (source, players) -> shield(source, players, 0))))
                .then(Commands.literal("uplink").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .then(players("fill", (source, players) -> reserve(source, players, UplinkReserves.CAP)))
                        .then(players("empty", (source, players) -> reserve(source, players, 0)))
                        .then(players("info", DynamoHeart::info))));
    }

    private interface Action {
        int run(CommandSourceStack source, Collection<ServerPlayer> players);
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> players(String name, Action action) {
        return Commands.literal(name)
                .executes(context -> action.run(context.getSource(), List.of(context.getSource().getPlayerOrException())))
                .then(Commands.argument("targets", EntityArgument.players())
                        .executes(context -> action.run(context.getSource(), EntityArgument.getPlayers(context, "targets"))));
    }

    private static int shield(CommandSourceStack source, Collection<ServerPlayer> players, long fe) {
        int count = 0;
        for (ServerPlayer player : players) {
            ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
            if (!EternalShield.isChestplate(chest)) continue;
            EternalShield.setCharge(chest, fe);
            count++;
        }
        int done = count;
        source.sendSuccess(() -> Component.literal("Set the shield to " + Power.format(fe) + " on " + done
                + " player(s) wearing the Eternal Chestplate."), true);
        return count;
    }

    private static int reserve(CommandSourceStack source, Collection<ServerPlayer> players, long fe) {
        UplinkReserves reserves = UplinkReserves.get(source.getServer());
        for (ServerPlayer player : players) reserves.set(player.getUUID(), fe);
        source.sendSuccess(() -> Component.literal("Set the Uplink reserve to " + Power.format(fe) + " for "
                + players.size() + " player(s)."), true);
        return players.size();
    }

    private static int info(CommandSourceStack source, Collection<ServerPlayer> players) {
        UplinkReserves reserves = UplinkReserves.get(source.getServer());
        for (ServerPlayer player : players) {
            ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
            String shield = EternalShield.isChestplate(chest)
                    ? Math.round(EternalShield.points(chest)) + " of " + EternalShield.POINTS + " points"
                    : "no Eternal Chestplate on";
            source.sendSuccess(() -> Component.literal(player.getGameProfile().name() + ": reserve "
                    + Power.format(reserves.reserve(player.getUUID())) + " of " + Power.format(UplinkReserves.CAP)
                    + "; shield " + shield + "; Dynamo Heart " + (Relics.isWearing(player, Relic.DYNAMO_HEART) ? "on" : "off")
                    + "; " + (EternalShield.guards(player) ? "guarded by the shield" : "not guarded (needs the full set)")), false);
        }
        return players.size();
    }
}
