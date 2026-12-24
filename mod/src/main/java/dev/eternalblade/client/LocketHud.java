package dev.eternalblade.client;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.fold.Fold;
import dev.eternalblade.relic.Relic;
import dev.eternalblade.relic.RelicEvents;
import dev.eternalblade.relic.Relics;
import java.util.Locale;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/**
 * The Last Breath Locket's timer on the screen (John's call): once it has saved its wearer, a gold bar just over the food
 * fills back up over its 10 minutes, with the Locket and the time left beside it. It shows whether they have it on or
 * not, since the time runs on through a death. Once it's full it chimes and says "Ready" for a few seconds; in the
 * Fold, where the Verdict is coming, it goes on saying so to anyone who has it (or the Crown) on.
 */
@EventBusSubscriber(modid = EternalBlade.MODID, value = Dist.CLIENT)
public final class LocketHud {
    private static final int GOLD = 0xFFE8B838, READY = 0xFF8CF08C, READY_TIME = 100;
    private static final Identifier LOCKET = EternalBlade.id("hud/locket");
    /** Ticks left at the last tick, and ticks it goes on saying it's ready. */
    private static int before, ready;

    private LocketHud() {}

    /** Over the food and a mount's hearts, under the air bubbles. */
    @SubscribeEvent
    public static void onRegisterGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.VEHICLE_HEALTH, EternalBlade.id("locket"), LocketHud::render);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Player player = Minecraft.getInstance().player;
        int left = player == null ? 0 : RelicEvents.locketLeft(player);
        if (ready > 0) ready--;
        // Only once it has run down: just after a respawn it's 0 for a moment, until the server has sent it.
        if (player != null && left == 0 && before > 0 && before <= 40 && wears(player)) {
            ready = READY_TIME;
            player.level().playLocalSound(player, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.2F);
        }
        before = left;
    }

    private static boolean wears(Player player) {
        return Relics.isWearing(player, Relic.LAST_BREATH_LOCKET);
    }

    private static void render(GuiGraphicsExtractor graphics, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.options.hideGui || mc.gameMode == null || !mc.gameMode.canHurtPlayer()) return;
        int left = RelicEvents.locketLeft(player);
        if (left == 0 && ready == 0 && !(Fold.is(player.level()) && wears(player))) return;
        Gui gui = mc.gui;
        int x = graphics.guiWidth() / 2 + 91 - ShieldHud.WIDTH;
        int top = graphics.guiHeight() - gui.rightHeight + 1;
        graphics.fill(x, top, x + ShieldHud.WIDTH, top + 7, ShieldHud.EDGE);
        graphics.fill(x + 1, top + 1, x + ShieldHud.WIDTH - 1, top + 6, ShieldHud.TRACK);
        int filled = Mth.floor((ShieldHud.WIDTH - 2) * (1.0F - left / (float) RelicEvents.LOCKET_COOLDOWN));
        // Dimmer until it's ready.
        int color = left > 0 ? ARGB.srgbLerp(0.35F, GOLD, 0xFF000000) : GOLD;
        if (filled > 0) {
            graphics.fill(x + 1, top + 1, x + 1 + filled, top + 6, color);
            graphics.fill(x + 1, top + 1, x + 1 + filled, top + 2, ARGB.srgbLerp(0.5F, color, 0xFFFFFFFF));
        }
        int seconds = Mth.positiveCeilDiv(left, 20);
        Component label = left > 0 ? Component.literal(String.format(Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60))
                : Component.translatable("hud.eternalblade.locket_ready");
        int beside = x + ShieldHud.WIDTH + 2;
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, LOCKET, beside, top - 1, ShieldHud.ICON, ShieldHud.ICON);
        graphics.text(mc.font, label, beside + ShieldHud.ICON + 2, top, left > 0 ? GOLD : READY);
        gui.rightHeight += ShieldHud.ROW;
    }
}
