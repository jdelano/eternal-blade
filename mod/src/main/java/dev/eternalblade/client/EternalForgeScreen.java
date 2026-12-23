package dev.eternalblade.client;

import dev.eternalblade.forge.EternalForgeBlockEntity;
import dev.eternalblade.forge.EternalForgeMenu;
import dev.eternalblade.power.Power;
import java.text.NumberFormat;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * The Eternal Forge's screen, drawn in the armor's colours: the 3×3 grid on the left, an arrow filling with the craft's
 * charge to the output on the right (showing, faintly, what the grid makes while the output is empty), the Craft
 * button, the charge as a violet bar, the power coming in and the time left.
 */
public class EternalForgeScreen extends AbstractContainerScreen<EternalForgeMenu> {
    private static final int PANEL = 0xFF1C1B26, EDGE_LIGHT = 0xFF4A4C5E, EDGE_DARK = 0xFF0A090E, SLOT = 0xFF0E0D14,
            SLOT_EDGE = 0xFF33344A, BRONZE = 0xFFB0843E, VIOLET = 0xFFA664EC, VIOLET_DEEP = 0xFF30125A,
            TEXT = 0xFFE6DEFF, MUTED = 0xFFA9A3C2;
    private static final int BAR_X = 8, BAR_Y = 92, BAR_W = 160, BAR_H = 10;

    private Button craft;

    public EternalForgeScreen(EternalForgeMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 222);
    }

    @Override
    protected void init() {
        super.init();
        craft = addRenderableWidget(Button.builder(Component.translatable("gui.eternalblade.forge.button"),
                        button -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, EternalForgeMenu.BUTTON_CRAFT))
                .bounds(leftPos + 114, topPos + 60, 56, 18)
                .tooltip(Tooltip.create(Component.translatable("gui.eternalblade.forge.button.tooltip")))
                .build());
        updateButton();
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        updateButton();
    }

    private void updateButton() {
        if (craft == null) return;
        // Off once every batch in the grid has its press.
        craft.active = menu.formed() && menu.mounted() == 9 && menu.hasRecipe() && menu.room() && menu.queued() < menu.batches();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractBackground(graphics, mouseX, mouseY, a);
        int x = leftPos, y = topPos;
        graphics.fill(x, y, x + imageWidth, y + imageHeight, EDGE_DARK);
        graphics.fill(x + 1, y + 1, x + imageWidth - 1, y + imageHeight - 1, EDGE_LIGHT);
        graphics.fill(x + 2, y + 2, x + imageWidth - 2, y + imageHeight - 2, PANEL);
        graphics.fill(x + 4, y + 15, x + imageWidth - 4, y + 16, BRONZE);
        for (Slot slot : menu.slots) {
            int sx = x + slot.x - 1, sy = y + slot.y - 1;
            graphics.fill(sx, sy, sx + 18, sy + 18, SLOT_EDGE);
            graphics.fill(sx + 1, sy + 1, sx + 17, sy + 17, SLOT);
        }
        // The output, framed in bronze like a crafting table's result.
        int ox = x + EternalForgeMenu.OUTPUT_X - 5, oy = y + EternalForgeMenu.OUTPUT_Y - 5;
        graphics.fill(ox, oy, ox + 26, oy + 26, BRONZE);
        graphics.fill(ox + 1, oy + 1, ox + 25, oy + 25, SLOT);
        // What the grid makes, faintly, while the output is empty.
        ItemStack preview = menu.preview();
        if (!preview.isEmpty() && !menu.getSlot(EternalForgeBlockEntity.OUTPUT).hasItem()) {
            int px = x + EternalForgeMenu.OUTPUT_X, py = y + EternalForgeMenu.OUTPUT_Y;
            graphics.item(preview, px, py);
            graphics.fill(px, py, px + 16, py + 16, 0xA00E0D14);
            if (preview.getCount() > 1) graphics.itemDecorations(font, preview, px, py);
        }
        // The arrow from the grid to what it makes, filling with the craft's charge.
        int ax = x + 66, ay = y + 38, aw = 50;
        graphics.fill(ax, ay + 5, ax + aw - 6, ay + 11, VIOLET_DEEP);
        for (int i = 0; i < 8; i++) graphics.fill(ax + aw - 8 + i, ay + i, ax + aw - 7 + i, ay + 16 - i, VIOLET_DEEP);
        long stored = menu.stored(), cost = menu.cost();
        if (cost > 0) {
            int filled = (int) Math.min(aw - 6, (aw - 6) * (double) stored / cost);
            graphics.fill(ax, ay + 5, ax + filled, ay + 11, VIOLET);
        }
        // The charge bar: the FE stored, out of what the Forge holds.
        graphics.fill(x + BAR_X - 1, y + BAR_Y - 1, x + BAR_X + BAR_W + 1, y + BAR_Y + BAR_H + 1, SLOT_EDGE);
        graphics.fill(x + BAR_X, y + BAR_Y, x + BAR_X + BAR_W, y + BAR_Y + BAR_H, VIOLET_DEEP);
        int filled = (int) Math.min(BAR_W, BAR_W * (double) stored / capacity());
        graphics.fill(x + BAR_X, y + BAR_Y, x + BAR_X + filled, y + BAR_Y + BAR_H, VIOLET);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.text(font, title, titleLabelX, titleLabelY, TEXT, false);
        graphics.text(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, MUTED, false);
        graphics.text(font, status(), 8, 80, TEXT, false);
        Component charge = charge();
        graphics.text(font, charge, BAR_X + (BAR_W - font.width(charge)) / 2, BAR_Y + 1, TEXT, true);
        graphics.text(font, Component.translatable("gui.eternalblade.forge.power",
                NumberFormat.getIntegerInstance(Locale.ROOT).format(menu.rate())), 8, 106, MUTED, false);
        Component time = timeLeft();
        if (time != null) graphics.text(font, time, 8, 116, MUTED, false);
        Component relics = Component.translatable("gui.eternalblade.forge.relics", menu.mounted());
        graphics.text(font, relics, 66, 22, menu.mounted() == 9 ? MUTED : 0xFFE07070, false);
    }

    private Component status() {
        if (!menu.formed()) return Component.translatable("gui.eternalblade.forge.status.broken");
        if (menu.mounted() < 9) return Component.translatable("gui.eternalblade.forge.status.relics");
        if (!menu.hasRecipe()) return Component.translatable("gui.eternalblade.forge.status.idle");
        Component name = menu.preview().getHoverName();
        if (menu.crafting()) {
            int more = menu.queued() - 1;
            return more > 0 ? Component.translatable("gui.eternalblade.forge.status.forging_more", name, more)
                    : Component.translatable("gui.eternalblade.forge.status.forging", name);
        }
        if (!menu.room()) return Component.translatable("gui.eternalblade.forge.status.waiting", name);
        return Component.translatable("gui.eternalblade.forge.status.ready", name);
    }

    private Component charge() {
        return Component.translatable("gui.eternalblade.forge.charge", billions(menu.stored()), billions(capacity()));
    }

    /** What the Forge holds: its capacity, or the recipe's cost if that's more. */
    private long capacity() {
        return Math.max(EternalForgeBlockEntity.CAPACITY, menu.cost());
    }

    /** How long the craft will take at the power coming in now, or null if it isn't crafting or nothing is coming in. */
    private @Nullable Component timeLeft() {
        long rate = menu.rate(), cost = menu.cost(), left = cost - menu.stored();
        if (!menu.crafting() || rate <= 0 || cost <= 0 || left <= 0) return null;
        return Component.translatable("gui.eternalblade.forge.time", Power.time(left / rate));
    }

    /** FE in billions, to one decimal place. */
    private static String billions(long fe) {
        return String.format(Locale.ROOT, "%.1f", fe / 1e9);
    }
}
