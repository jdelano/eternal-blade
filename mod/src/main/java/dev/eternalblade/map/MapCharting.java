package dev.eternalblade.map;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.registry.ModComponents;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Explorer maps from loot (treasure maps, When Dungeons Arise's maps, the quest book's maps) are charted when a player
 * holds one, not when the loot is rolled.
 *
 * <p>Vanilla searches for the map's structure while the chest is being opened, all in one go on the server thread. In
 * this pack's worlds that search can take seconds, or much longer for a rare structure, and the game freezes until it
 * ends. Here the loot gives a blank map that remembers its search ({@link MapChart}); holding it, or right-clicking it,
 * starts the search, which runs a few milliseconds per tick ({@link ChartSearch}). When it ends, the blank map becomes
 * the same explorer map vanilla would have made, or a plain empty map if there was nothing to find. Right-clicking no
 * longer turns it into a map of wherever the player stands.
 */
public final class MapCharting {
    /**
     * Time spent searching per server tick, across all maps: whatever keeps the average tick under {@link #TARGET_NANOS}
     * (a tick may take 50 ms before the server falls behind), but never less than the minimum or more than the maximum.
     */
    private static final long MIN_BUDGET_NANOS = 5_000_000L;
    private static final long MAX_BUDGET_NANOS = 30_000_000L;
    private static final long TARGET_NANOS = 40_000_000L;

    private static final class Job {
        final ChartSearch search;
        UUID player;

        Job(ChartSearch search, UUID player) {
            this.search = search;
            this.player = player;
        }
    }

    private static final Map<MapChart, Job> JOBS = new LinkedHashMap<>();

    private MapCharting() {}

    public static void register(IEventBus bus) {
        bus.addListener(MapCharting::onRightClickItem);
        bus.addListener(MapCharting::onPlayerTick);
        bus.addListener(MapCharting::onServerTick);
        bus.addListener(MapCharting::onServerStopped);
    }

    /** The blank map the loot gives in place of a charted one. */
    public static ItemStack stamp(ItemStack map, MapChart chart) {
        ItemStack stamped = map.copy();
        stamped.set(ModComponents.MAP_CHART.get(), chart);
        stamped.set(DataComponents.LORE, new ItemLore(List.of(Component.translatable("item.eternalblade.map_chart.hint")
                .withStyle(style -> style.withColor(ChatFormatting.GRAY).withItalic(false)))));
        return stamped;
    }

    private static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        MapChart chart = event.getItemStack().get(ModComponents.MAP_CHART.get());
        if (chart == null) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (event.getEntity() instanceof ServerPlayer player) start(player, chart);
    }

    private static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 10 != 0) return;
        for (InteractionHand hand : InteractionHand.values()) {
            MapChart chart = player.getItemInHand(hand).get(ModComponents.MAP_CHART.get());
            if (chart != null) start(player, chart);
        }
    }

    private static void start(ServerPlayer player, MapChart chart) {
        Job job = JOBS.get(chart);
        if (job != null) {
            job.player = player.getUUID();
            return;
        }
        ServerLevel level = player.level().getServer().getLevel(chart.dimension());
        if (level == null) return;
        JOBS.put(chart, new Job(new ChartSearch(level, chart), player.getUUID()));
        player.sendOverlayMessage(Component.translatable("message.eternalblade.map_charting"));
    }

    private static void onServerTick(ServerTickEvent.Post event) {
        if (JOBS.isEmpty()) return;
        long budget = Math.clamp(TARGET_NANOS - event.getServer().getAverageTickTimeNanos(), MIN_BUDGET_NANOS, MAX_BUDGET_NANOS);
        long deadline = System.nanoTime() + budget;
        for (Map.Entry<MapChart, Job> entry : new ArrayList<>(JOBS.entrySet())) {
            if (entry.getValue().search.step(deadline)) {
                JOBS.remove(entry.getKey());
                finish(event.getServer(), entry.getValue());
            }
            if (System.nanoTime() - deadline > 0) break;
        }
    }

    private static void onServerStopped(ServerStoppedEvent event) {
        JOBS.clear();
    }

    /** Swaps the blank map for the charted one. If its holder left or put it away, it's charted again when next held. */
    private static void finish(MinecraftServer server, Job job) {
        MapChart chart = job.search.chart();
        BlockPos found = job.search.result();
        EternalBlade.LOGGER.info("Charted a map to {}: {} ({})", chart.destination().location(),
                found == null ? "nothing within " + job.search.reachBlocks() + " blocks" : found.toShortString(), job.search.stats());
        ServerPlayer player = server.getPlayerList().getPlayer(job.player);
        if (player == null) return;
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stamped = inventory.getItem(slot);
            if (!chart.equals(stamped.get(ModComponents.MAP_CHART.get()))) continue;

            BlockPos target = found;
            ItemStack result;
            Component message;
            if (target != null) {
                ServerLevel level = job.search.level();
                result = MapItem.create(level, target.getX(), target.getZ(), chart.zoom(), true, true);
                MapItem.renderBiomePreviewMap(level, result);
                MapItemSavedData.addTargetDecoration(result, target, "+", chart.decoration());
                Component itemName = stamped.get(DataComponents.ITEM_NAME);
                if (itemName != null) result.set(DataComponents.ITEM_NAME, itemName);
                Component customName = stamped.get(DataComponents.CUSTOM_NAME);
                if (customName != null) result.set(DataComponents.CUSTOM_NAME, customName);
                message = Component.translatable("message.eternalblade.map_charted", result.getHoverName());
            } else {
                result = new ItemStack(Items.MAP);
                message = Component.translatable("message.eternalblade.map_blank", stamped.getHoverName(), job.search.reachBlocks());
            }

            if (stamped.getCount() > 1) {
                stamped.shrink(1);
                if (!inventory.add(result)) player.drop(result, false);
            } else {
                inventory.setItem(slot, result);
            }
            player.sendOverlayMessage(message);
            return;
        }
    }
}
