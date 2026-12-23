package dev.eternalblade.client;

import dev.eternalblade.fold.FoldGateBlockEntity;
import dev.eternalblade.fold.FoldGateMenu;
import dev.eternalblade.power.Power;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/**
 * The Fold Gate Controller's screen, in the Gate's colours: the Fold Coordinates' slot; how the Gate stands (what's
 * wrong with its frame and where, the card, charging or open); two bars, each with its numbers over it: the FE it holds
 * against what it needs (90.4B to open, or, open, its 400M reserve), and the FE a tick coming in against the 4M a tick
 * it takes to stay open (amber while that's short); and under them, when it opens or how long it holds.
 */
public class FoldGateScreen extends AbstractContainerScreen<FoldGateMenu> {
    private static final int PANEL = 0xFF16202E, EDGE_LIGHT = 0xFF57758F, EDGE_DARK = 0xFF0B1018, SLOT = 0xFF0E141E,
            SLOT_EDGE = 0xFF2C3A4F, SEAM = 0xFF3C6EAA, BLUE = 0xFF8FD8FF, BLUE_DEEP = 0xFF1E3A5C, SHORT = 0xFFFFB347,
            SHORT_DEEP = 0xFF4A3414, TEXT = 0xFFE4F2FF, MUTED = 0xFF9DB4C8, WARN = 0xFFFF9A7A;
    private static final int BAR_X = 8, BAR_W = FoldGateMenu.WIDTH - 16, BAR_H = 8;
    /** Where each bar's label and the bar itself sit. */
    private static final int HELD_Y = 66, RATE_Y = 92, NOTE_Y = 116;

    public FoldGateScreen(FoldGateMenu menu, Inventory inventory, Component title) {
        // Tall enough for the inventory and the hotbar under it, with the margin a chest's screen has.
        super(menu, inventory, title, FoldGateMenu.WIDTH, FoldGateMenu.INVENTORY_Y + 82);
        this.inventoryLabelX = FoldGateMenu.INVENTORY_X;
        this.inventoryLabelY = FoldGateMenu.INVENTORY_Y - 12;
    }

    /** What the FE held is measured against: the charge and reserve while it's closed, the reserve while it's open. */
    private long needed() {
        return menu.open() ? FoldGateBlockEntity.RESERVE : FoldGateBlockEntity.CHARGE + FoldGateBlockEntity.RESERVE;
    }

    /** Whether the power coming in keeps it open (or, closed, would). */
    private boolean enough() {
        return menu.rate() >= FoldGateBlockEntity.UPKEEP;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractBackground(graphics, mouseX, mouseY, a);
        int x = leftPos, y = topPos;
        graphics.fill(x, y, x + imageWidth, y + imageHeight, EDGE_DARK);
        graphics.fill(x + 1, y + 1, x + imageWidth - 1, y + imageHeight - 1, EDGE_LIGHT);
        graphics.fill(x + 2, y + 2, x + imageWidth - 2, y + imageHeight - 2, PANEL);
        graphics.fill(x + 4, y + 15, x + imageWidth - 4, y + 16, SEAM);
        for (Slot slot : menu.slots) {
            int sx = x + slot.x - 1, sy = y + slot.y - 1;
            graphics.fill(sx, sy, sx + 18, sy + 18, SLOT_EDGE);
            graphics.fill(sx + 1, sy + 1, sx + 17, sy + 17, SLOT);
        }
        // The card's slot gets the seam's blue round it.
        int cx = x + FoldGateMenu.CARD_X - 2, cy = y + FoldGateMenu.CARD_Y - 2;
        graphics.fill(cx, cy, cx + 20, cy + 1, SEAM);
        graphics.fill(cx, cy + 19, cx + 20, cy + 20, SEAM);
        graphics.fill(cx, cy, cx + 1, cy + 20, SEAM);
        graphics.fill(cx + 19, cy, cx + 20, cy + 20, SEAM);
        boolean low = menu.open() && menu.stored() < FoldGateBlockEntity.RESERVE / 2;
        bar(graphics, y + HELD_Y + 10, menu.stored() / (double) needed(), low ? SHORT : BLUE, low ? SHORT_DEEP : BLUE_DEEP);
        bar(graphics, y + RATE_Y + 10, menu.rate() / (double) FoldGateBlockEntity.UPKEEP, enough() ? BLUE : SHORT,
                enough() ? BLUE_DEEP : SHORT_DEEP);
    }

    private void bar(GuiGraphicsExtractor graphics, int top, double share, int color, int track) {
        int x = leftPos + BAR_X;
        graphics.fill(x - 1, top - 1, x + BAR_W + 1, top + BAR_H + 1, SLOT_EDGE);
        graphics.fill(x, top, x + BAR_W, top + BAR_H, track);
        int filled = (int) Math.round(BAR_W * Math.max(0.0, Math.min(1.0, share)));
        if (filled > 0) {
            graphics.fill(x, top, x + filled, top + BAR_H, color);
            graphics.fill(x, top, x + filled, top + 1, 0x60FFFFFF);
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.text(font, title, titleLabelX, titleLabelY, TEXT, false);
        graphics.text(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, MUTED, false);
        graphics.text(font, menu.hasCard() ? menu.getSlot(0).getItem().getHoverName() : Component.translatable("gui.eternalblade.gate.card.empty"),
                30, FoldGateMenu.CARD_Y + 4, menu.hasCard() ? MUTED : WARN, false);
        boolean trouble = !menu.open() && (!menu.frameWhole() || !menu.hasCard());
        List<FormattedCharSequence> lines = font.split(status(), imageWidth - 16);
        for (int i = 0; i < Math.min(2, lines.size()); i++) graphics.text(font, lines.get(i), 8, 42 + 10 * i, trouble ? WARN : TEXT, false);
        graphics.text(font, Component.translatable(menu.open() ? "gui.eternalblade.gate.held.open" : "gui.eternalblade.gate.held",
                amount(menu.stored()), amount(needed())), BAR_X, HELD_Y, TEXT, false);
        graphics.text(font, Component.translatable("gui.eternalblade.gate.rate", amount(menu.rate()), amount(FoldGateBlockEntity.UPKEEP)),
                BAR_X, RATE_Y, enough() ? TEXT : SHORT, false);
        graphics.text(font, note(), BAR_X, NOTE_Y, MUTED, false);
    }

    /** An FE amount as people read it, without its unit: 45.2B, 3.2M. */
    private static String amount(long fe) {
        String text = Power.format(fe);
        return text.endsWith(" FE") ? text.substring(0, text.length() - 3) : text;
    }

    private Component status() {
        if (menu.open()) return Component.translatable("gui.eternalblade.gate.status.open");
        if (!menu.frameWhole()) {
            if (menu.problems() == 0) return Component.translatable("gui.eternalblade.gate.status.frame.unknown");
            BlockPos at = menu.firstProblem();
            return Component.translatable("gui.eternalblade.gate.status.frame", menu.problems(),
                    Component.translatable("message.eternalblade.gate.part." + (menu.problemInOpening() ? "opening" : "frame")),
                    at.getX(), at.getY(), at.getZ());
        }
        if (!menu.hasCard()) return Component.translatable("gui.eternalblade.gate.status.card");
        return Component.translatable("gui.eternalblade.gate.status.charging");
    }

    /** Under the bars: when it opens at the power coming in now, or, open, whether that power holds it. */
    private Component note() {
        long rate = menu.rate();
        if (menu.open()) {
            if (enough()) return Component.translatable("gui.eternalblade.gate.note.holding");
            long deficit = FoldGateBlockEntity.UPKEEP - rate;
            return Component.translatable("gui.eternalblade.gate.note.failing", Power.time(menu.stored() / deficit));
        }
        if (rate <= 0) return Component.translatable("gui.eternalblade.gate.note.none");
        long left = needed() - menu.stored();
        if (left <= 0) return Component.translatable("gui.eternalblade.gate.note.ready");
        return Component.translatable("gui.eternalblade.gate.note.opens", Power.time(left / rate));
    }
}
