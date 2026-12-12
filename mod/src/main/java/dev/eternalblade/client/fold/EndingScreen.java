package dev.eternalblade.client.fold;

import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.Music;
import dev.eternalblade.client.ThemeMusic;
import net.minecraft.util.FormattedCharSequence;
import org.lwjgl.glfw.GLFW;

/**
 * The ending, once Ada and the player are out of the Fold: the pack's name, then its last words rolling up the screen
 * like the credits, over the dark. Its text is lang entries, {@code ending.eternalblade.<n>} from 1 on, a paragraph
 * each; one starting {@code "# "} is a heading, centered, and one starting {@code "* "} a line centered right under the
 * one before (a name in a list). Holding space or Ctrl speeds it up; Escape ends it. "The Final Homecoming" plays
 * under it (ThemeMusic).
 */
public class EndingScreen extends Screen {
    private static final Identifier VIGNETTE = Identifier.withDefaultNamespace("textures/misc/credits_vignette.png");
    private static final int WIDTH = 256, LINE = 12, TITLE_SCALE = 3, TEXT_TOP = 70;
    private static final int TITLE_COLOR = 0xFFE8D9FF, HEADING_COLOR = 0xFFC9A6FF, TEXT_COLOR = 0xFFFFFFFF;
    private static final float SPEED = 0.5F, FAST = 6.0F;
    /** How far the last line stays in the middle before it ends. */
    private static final int HOLD = 60;
    private static boolean pending;

    private final List<FormattedCharSequence> lines = new ArrayList<>();
    /** The centered lines, and their colors. */
    private final Int2IntMap centered = new Int2IntOpenHashMap();
    private float scroll;
    private boolean fast;

    public EndingScreen() {
        super(Component.translatable("ending.eternalblade.title"));
    }

    /** The server says it's time: it plays as soon as nothing else is on the screen (the world has loaded in). */
    static void queue() {
        pending = true;
    }

    static void tick(Minecraft minecraft) {
        if (!pending || minecraft.level == null || minecraft.player == null || minecraft.screen != null) return;
        pending = false;
        minecraft.setScreen(new EndingScreen());
    }

    @Override
    protected void init() {
        if (!lines.isEmpty()) return;
        Language language = Language.getInstance();
        for (int i = 1; language.has("ending.eternalblade." + i); i++) {
            String text = language.getOrDefault("ending.eternalblade." + i);
            if (text.startsWith("* ")) {
                centered.put(lines.size(), TEXT_COLOR);
                lines.add(Component.literal(text.substring(2)).getVisualOrderText());
                continue;
            }
            if (!lines.isEmpty()) lines.add(FormattedCharSequence.EMPTY);
            if (text.startsWith("# ")) {
                centered.put(lines.size(), HEADING_COLOR);
                lines.add(Component.literal(text.substring(2)).getVisualOrderText());
            } else {
                lines.addAll(font.split(Component.literal(text), WIDTH));
            }
        }
    }

    @Override
    public void tick() {
        if (minecraft.isPaused()) {
            minecraft.getMusicManager().tick();
            minecraft.getSoundManager().tick(false);
        }
        int lastLine = TEXT_TOP + (lines.size() - 1) * LINE;
        if (scroll > height / 2.0F + lastLine + HOLD) onClose();
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_SPACE || event.key() == GLFW.GLFW_KEY_LEFT_CONTROL || event.key() == GLFW.GLFW_KEY_RIGHT_CONTROL) {
            fast = true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_SPACE || event.key() == GLFW.GLFW_KEY_LEFT_CONTROL || event.key() == GLFW.GLFW_KEY_RIGHT_CONTROL) {
            fast = false;
        }
        return super.keyReleased(event);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(null);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        graphics.fill(0, 0, width, height, 0xFF07040D);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractRenderState(graphics, mouseX, mouseY, a);
        graphics.blit(RenderPipelines.VIGNETTE, VIGNETTE, 0, 0, 0.0F, 0.0F, width, height, width, height);
        scroll = Math.max(0.0F, scroll + a * SPEED * (fast ? FAST : 1.0F));
        int top = height;
        graphics.pose().pushMatrix();
        graphics.pose().translate(0.0F, -scroll);
        graphics.nextStratum();

        graphics.pose().pushMatrix();
        graphics.pose().translate(width / 2.0F, top + 10.0F);
        graphics.pose().scale(TITLE_SCALE, TITLE_SCALE);
        graphics.centeredText(font, title, 0, 0, TITLE_COLOR);
        graphics.pose().popMatrix();

        int left = width / 2 - WIDTH / 2;
        int y = top + TEXT_TOP;
        for (int i = 0; i < lines.size(); i++) {
            if (i == lines.size() - 1) {
                // The last line stops in the middle of the screen, and stays there to the end.
                float over = y - scroll - (height / 2.0F - 6.0F);
                if (over < 0.0F) graphics.pose().translate(0.0F, -over);
            }
            if (y - scroll + LINE + 8 > 0 && y - scroll < height) {
                if (centered.containsKey(i)) graphics.centeredText(font, lines.get(i), width / 2, y, centered.get(i));
                else graphics.text(font, lines.get(i), left, y, TEXT_COLOR);
            }
            y += LINE;
        }
        graphics.pose().popMatrix();
    }

    @Override
    public boolean isPauseScreen() {
        return true;
    }

    @Override
    public boolean isAllowedInPortal() {
        return true;
    }

    @Override
    public void removed() {
        minecraft.getMusicManager().stopPlaying(ThemeMusic.ENDING);
    }

    @Override
    public Music getBackgroundMusic() {
        return ThemeMusic.ENDING;
    }
}
