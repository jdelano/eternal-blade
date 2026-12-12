package dev.eternalblade.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;

/** Client-only code that common code calls. Only ever loaded on the client. */
public final class ClientHooks {
    private ClientHooks() {}

    public static void openJournal(String journalId) {
        String base = "journal.eternalblade." + journalId + ".";
        List<Component> pages = new ArrayList<>();
        for (int i = 1; Language.getInstance().has(base + i); i++) {
            pages.add(Component.translatable(base + i));
        }
        if (pages.isEmpty()) pages.add(Component.literal("..."));
        Minecraft.getInstance().setScreen(new BookViewScreen(new BookViewScreen.BookAccess(pages)));
    }

    /** The Legend of the Meridian's telling, again: the book used while sneaking (item.LegendItem). */
    public static void openIntro() {
        Minecraft.getInstance().setScreen(new IntroScreen(false));
    }
}
