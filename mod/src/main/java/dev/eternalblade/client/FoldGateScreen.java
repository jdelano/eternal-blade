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
 * The Fold Gate Controller's screen, in the Gate's colours: the Fold Coordinates' slot, how the Gate stands (what's
 * wrong with its frame and where, the card, charging or open), its charge (or, open, its reserve) as a pale blue bar,
 * and the power coming in.
 */
public class FoldGateScreen extends AbstractContainerScreen<FoldGateMenu> {
    private static final int PANEL = 0xFF16202E, EDGE_LIGHT = 0xFF57758F, EDGE_DARK = 0xFF0B1018, SLOT = 0xFF0E141E,
            SLOT_EDGE = 0xFF2C3A4F, SEAM = 0xFF3C6EAA, BLUE = 0xFF8FD8FF, BLUE_DEEP = 0xFF1E3A5C, TEXT = 0xFFE4F2FF,
            MUTED = 0xFF9DB4C8, WARN = 0xFFFF9A7A;
    private static final int BAR_X = 8, BAR_Y = 70, BAR_W = 160, BAR_H = 10;

    public FoldGateScreen(FoldGateMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 190);
        this.inventoryLabelY = 96;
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
        // The bar: the charge toward opening, or, open, the reserve.
        graphics.fill(x + BAR_X - 1, y + BAR_Y - 1, x + BAR_X + BAR_W + 1, y + BAR_Y + BAR_H + 1, SLOT_EDGE);
        graphics.fill(x + BAR_X, y + BAR_Y, x + BAR_X + BAR_W, y + BAR_Y + BAR_H, BLUE_DEEP);
        int filled = (int) Math.min(BAR_W, BAR_W * (double) menu.stored() / full());
        if (filled > 0) graphics.fill(x + BAR_X, y + BAR_Y, x + BAR_X + filled, y + BAR_Y + BAR_H, BLUE);
    }

    /** What the bar fills toward: the charge and reserve while it's closed, the reserve while it's open. */
    private long full() {
        return menu.open() ? FoldGateBlockEntity.RESERVE : FoldGateBlockEntity.CHARGE + FoldGateBlockEntity.RESERVE;
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.text(font, title, titleLabelX, titleLabelY, TEXT, false);
        graphics.text(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, MUTED, false);
        graphics.text(font, Component.translatable(menu.hasCard() ? "gui.eternalblade.gate.card" : "gui.eternalblade.gate.card.empty"),
                30, FoldGateMenu.CARD_Y + 4, menu.hasCard() ? MUTED : WARN, false);
        boolean trouble = !menu.open() && (!menu.frameWhole() || !menu.hasCard());
        List<FormattedCharSequence> lines = font.split(status(), imageWidth - 16);
        for (int i = 0; i < Math.min(2, lines.size()); i++) graphics.text(font, lines.get(i), 8, 44 + 10 * i, trouble ? WARN : TEXT, false);
        Component bar = Component.translatable(menu.open() ? "gui.eternalblade.gate.reserve" : "gui.eternalblade.gate.charge",
                Power.format(menu.stored()), Power.format(full()));
        graphics.text(font, bar, BAR_X + (BAR_W - font.width(bar)) / 2, BAR_Y + 1, TEXT, true);
        Component power = Component.translatable(menu.open() ? "gui.eternalblade.gate.power.open" : "gui.eternalblade.gate.power",
                Power.format(menu.rate()), Power.format(FoldGateBlockEntity.UPKEEP));
        graphics.text(font, power, 8, 84, MUTED, false);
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
        long rate = menu.rate(), left = FoldGateBlockEntity.CHARGE + FoldGateBlockEntity.RESERVE - menu.stored();
        if (rate <= 0) return Component.translatable("gui.eternalblade.gate.status.no_power");
        return Component.translatable("gui.eternalblade.gate.status.charging", Power.time(left / rate));
    }
}
