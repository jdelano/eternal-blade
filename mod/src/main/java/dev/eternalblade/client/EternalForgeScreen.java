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
import org.jspecify.annotations.Nullable;

/**
 * The Eternal Forge's screen, drawn in the armor's colours: the input on the left, what it made on the right, the job's
 * charge as a violet bar, the power coming in and the time left, and the Forge button that forges a piece of the Eternal
 * Armor: whichever piece's ingredients are in.
 */
public class EternalForgeScreen extends AbstractContainerScreen<EternalForgeMenu> {
    private static final int PANEL = 0xFF1C1B26, EDGE_LIGHT = 0xFF4A4C5E, EDGE_DARK = 0xFF0A090E, SLOT = 0xFF0E0D14,
            SLOT_EDGE = 0xFF33344A, BRONZE = 0xFFB0843E, VIOLET = 0xFFA664EC, VIOLET_DEEP = 0xFF30125A,
            TEXT = 0xFFE6DEFF, MUTED = 0xFFA9A3C2;
    private static final int BAR_X = 8, BAR_Y = 92, BAR_W = 160, BAR_H = 10;

    private Button forge;

    public EternalForgeScreen(EternalForgeMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 222);
    }

    @Override
    protected void init() {
        super.init();
        forge = addRenderableWidget(Button.builder(Component.translatable("gui.eternalblade.forge.button"),
                        button -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, EternalForgeMenu.BUTTON_FORGE))
                .bounds(leftPos + 84, topPos + 56, 62, 18)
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
        if (forge != null) forge.active = menu.ready() != EternalForgeBlockEntity.Job.NONE && menu.ordered() == EternalForgeBlockEntity.Job.NONE;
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
        // The arrow from the input to what it makes, filling with the job's charge.
        int ax = x + 84, ay = y + 38, aw = 62;
        graphics.fill(ax, ay + 5, ax + aw - 6, ay + 11, VIOLET_DEEP);
        for (int i = 0; i < 8; i++) graphics.fill(ax + aw - 8 + i, ay + i, ax + aw - 7 + i, ay + 16 - i, VIOLET_DEEP);
        long stored = menu.stored(), cost = menu.cost();
        if (cost > 0) {
            int filled = (int) Math.min(aw - 6, (aw - 6) * (double) stored / cost);
            graphics.fill(ax, ay + 5, ax + filled, ay + 11, VIOLET);
        }
        // The charge bar.
        graphics.fill(x + BAR_X - 1, y + BAR_Y - 1, x + BAR_X + BAR_W + 1, y + BAR_Y + BAR_H + 1, SLOT_EDGE);
        graphics.fill(x + BAR_X, y + BAR_Y, x + BAR_X + BAR_W, y + BAR_Y + BAR_H, VIOLET_DEEP);
        if (cost > 0) {
            int filled = (int) Math.min(BAR_W, BAR_W * (double) stored / cost);
            graphics.fill(x + BAR_X, y + BAR_Y, x + BAR_X + filled, y + BAR_Y + BAR_H, VIOLET);
        }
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
        graphics.text(font, relics, 84, 22, menu.mounted() == 9 ? MUTED : 0xFFE07070, false);
    }

    private Component status() {
        if (!menu.formed()) return Component.translatable("gui.eternalblade.forge.status.broken");
        if (menu.mounted() < 9) return Component.translatable("gui.eternalblade.forge.status.relics");
        EternalForgeBlockEntity.Job job = menu.job(), ordered = menu.ordered();
        if (job == EternalForgeBlockEntity.Job.CROWN) return Component.translatable("gui.eternalblade.forge.status.crown");
        if (job.forged()) return Component.translatable("gui.eternalblade.forge.status.armor", Component.translatable(job.piece().getDescriptionId()));
        if (job == EternalForgeBlockEntity.Job.ETERNIUM) return Component.translatable("gui.eternalblade.forge.status.eternium");
        if (ordered.forged()) return Component.translatable("gui.eternalblade.forge.status.waiting", Component.translatable(ordered.piece().getDescriptionId()));
        return Component.translatable("gui.eternalblade.forge.status.idle");
    }

    private Component charge() {
        long cost = menu.cost();
        if (cost <= 0) return Component.translatable("gui.eternalblade.forge.charge.none", billions(menu.stored()));
        return Component.translatable("gui.eternalblade.forge.charge", billions(menu.stored()), billions(cost));
    }

    /** How long the job will take at the power coming in now, or null if nothing is coming in. */
    private @Nullable Component timeLeft() {
        long rate = menu.rate(), cost = menu.cost(), left = cost - menu.stored();
        if (rate <= 0 || cost <= 0 || left <= 0) return null;
        return Component.translatable("gui.eternalblade.forge.time", Power.time(left / rate));
    }

    /** FE in billions, to one decimal place. */
    private static String billions(long fe) {
        return String.format(Locale.ROOT, "%.1f", fe / 1e9);
    }
}
