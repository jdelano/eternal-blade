package dev.eternalblade.client;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.armor.EternalShield;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/**
 * The Eternal Armor's shield on the screen: in the Fold, in the full set, a pale blue bar the width of the armor row,
 * just over it, shows the shield's charge. It pulses once it's below a quarter; empty, only its dark track is left.
 */
@EventBusSubscriber(modid = EternalBlade.MODID, value = Dist.CLIENT)
public final class ShieldHud {
    private static final int WIDTH = 81, ROW = 10;
    private static final int FULL = 0xFF000000 | EternalShield.COLOR, LOW = 0xFFFF6A6A, TRACK = 0xC0101828, EDGE = 0xFF05070C;

    private ShieldHud() {}

    @SubscribeEvent
    public static void onRegisterGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.ARMOR_LEVEL, EternalBlade.id("eternal_shield"), ShieldHud::render);
    }

    private static void render(GuiGraphicsExtractor graphics, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.options.hideGui || mc.gameMode == null || !mc.gameMode.canHurtPlayer()) return;
        if (!EternalShield.guards(player)) return;
        float share = Mth.clamp(EternalShield.charge(player.getItemBySlot(EquipmentSlot.CHEST)) / (float) EternalShield.CAPACITY, 0.0F, 1.0F);
        Gui gui = mc.gui;
        int x = graphics.guiWidth() / 2 - 91;
        int top = graphics.guiHeight() - gui.leftHeight + 1;
        graphics.fill(x, top, x + WIDTH, top + 7, EDGE);
        graphics.fill(x + 1, top + 1, x + WIDTH - 1, top + 6, TRACK);
        int filled = Math.round((WIDTH - 2) * share);
        if (filled > 0) {
            int color = share < 0.25F ? ARGB.srgbLerp((0.25F - share) * 4.0F, FULL, LOW) : FULL;
            if (share < 0.25F && (player.tickCount / 4) % 2 == 0) color = ARGB.srgbLerp(0.45F, color, 0xFFFFFFFF);
            graphics.fill(x + 1, top + 1, x + 1 + filled, top + 6, color);
            graphics.fill(x + 1, top + 1, x + 1 + filled, top + 2, ARGB.srgbLerp(0.5F, color, 0xFFFFFFFF));
        }
        gui.leftHeight += ROW;
    }
}
