package dev.eternalblade.map;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Vanilla's preview for explorer maps ({@code MapItem.renderBiomePreviewMap}: the orange outlines of water), drawn a
 * little each tick.
 *
 * <p>Vanilla looks up the biome under each of the map's 16,384 pixels at once. For land nobody has loaded, each lookup
 * works the biome out from the world's noise, which in this pack's worlds adds up to a second or more of work in one
 * tick. Here the map is handed over straight away, its red X already on it, and the outlines appear over the next few
 * seconds.
 */
public final class MapPreviews {
    private static final long BUDGET_NANOS = 15_000_000L;
    private static final int SIZE = 128;
    private static final List<Preview> PREVIEWS = new ArrayList<>();

    private MapPreviews() {}

    public static void register(IEventBus bus) {
        bus.addListener(MapPreviews::onServerTick);
        bus.addListener(MapPreviews::onServerStopped);
    }

    /** Draws the preview on a map from {@link MapItem#create}, a little each tick from now on. */
    public static void render(ServerLevel level, ItemStack map) {
        MapItemSavedData data = MapItem.getSavedData(map, level);
        if (data != null && data.dimension == level.dimension()) PREVIEWS.add(new Preview(level, data));
    }

    private static void onServerTick(ServerTickEvent.Post event) {
        if (PREVIEWS.isEmpty()) return;
        long deadline = System.nanoTime() + BUDGET_NANOS;
        for (Iterator<Preview> it = PREVIEWS.iterator(); it.hasNext() && System.nanoTime() - deadline <= 0; ) {
            Preview preview = it.next();
            if (preview.sample(deadline)) {
                preview.paint();
                it.remove();
            }
        }
    }

    private static void onServerStopped(ServerStoppedEvent event) {
        PREVIEWS.clear();
    }

    private static final class Preview {
        private final ServerLevel level;
        private final MapItemSavedData data;
        private final int scale;
        private final int startX;
        private final int startZ;
        private final boolean[] watery = new boolean[SIZE * SIZE];
        private int next;

        Preview(ServerLevel level, MapItemSavedData data) {
            this.level = level;
            this.data = data;
            this.scale = 1 << data.scale;
            this.startX = data.centerX / scale - SIZE / 2;
            this.startZ = data.centerZ / scale - SIZE / 2;
        }

        /** Looks up biomes until done (true) or past the deadline (false). */
        boolean sample(long deadline) {
            BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
            while (next < watery.length) {
                int row = next / SIZE;
                int column = next % SIZE;
                watery[next++] = level.getBiome(pos.set((startX + column) * scale, 0, (startZ + row) * scale))
                        .is(BiomeTags.WATER_ON_MAP_OUTLINES);
                if ((next & 15) == 0 && System.nanoTime() - deadline > 0) break;
            }
            return next >= watery.length;
        }

        private boolean watery(int x, int z) {
            return watery[z * SIZE + x];
        }

        /** Vanilla's colouring, from the biomes looked up. */
        void paint() {
            for (int mx = 1; mx < SIZE - 1; mx++) {
                for (int mz = 1; mz < SIZE - 1; mz++) {
                    int waterCount = 0;
                    for (int dx = -1; dx < 2; dx++) {
                        for (int dz = -1; dz < 2; dz++) {
                            if ((dx != 0 || dz != 0) && watery(mx + dx, mz + dz)) waterCount++;
                        }
                    }
                    MapColor.Brightness brightness = MapColor.Brightness.LOWEST;
                    MapColor color = MapColor.NONE;
                    if (watery(mx, mz)) {
                        color = MapColor.COLOR_ORANGE;
                        if (waterCount > 7 && mz % 2 == 0) {
                            switch ((mx + (int) (Mth.sin(mz + 0.0F) * 7.0F)) / 8 % 5) {
                                case 0, 4 -> brightness = MapColor.Brightness.LOW;
                                case 1, 3 -> brightness = MapColor.Brightness.NORMAL;
                                case 2 -> brightness = MapColor.Brightness.HIGH;
                                default -> {}
                            }
                        } else if (waterCount > 7) {
                            color = MapColor.NONE;
                        } else if (waterCount > 5) {
                            brightness = MapColor.Brightness.NORMAL;
                        } else if (waterCount > 1) {
                            brightness = MapColor.Brightness.LOW;
                        }
                    } else if (waterCount > 0) {
                        color = MapColor.COLOR_BROWN;
                        brightness = waterCount > 3 ? MapColor.Brightness.NORMAL : MapColor.Brightness.LOWEST;
                    }
                    if (color != MapColor.NONE) data.setColor(mx, mz, color.getPackedId(brightness));
                }
            }
        }
    }
}
