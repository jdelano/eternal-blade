package dev.eternalblade.mixin.world;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.resources.Identifier;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.attachment.AttachmentHolder;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * A world played with a mod that has since left the pack keeps that mod's data on its chunks (and entities), and
 * NeoForge logs an error for each one as it loads ("Encountered unknown or non-serializable data attachment
 * morered:tubes_in_chunk. Skipping." after More Red left), dozens a second while exploring. The data is skipped either
 * way. When the attachment's mod isn't installed, this says so once per mod and sends the rest to the debug log; an
 * unknown attachment from a mod that is installed is still an error. {@code require = 0} keeps the game starting if
 * NeoForge changes the message.
 */
@Mixin(AttachmentHolder.class)
public abstract class AttachmentHolderMixin {
    @Unique
    private static final String eternalblade$UNKNOWN = "Encountered unknown or non-serializable data attachment";
    @Unique
    private static final Set<String> eternalblade$reported = ConcurrentHashMap.newKeySet();

    @Redirect(
            method = "deserializeAttachments",
            at = @At(value = "INVOKE", target = "Lorg/slf4j/Logger;error(Ljava/lang/String;Ljava/lang/Object;)V"),
            require = 0)
    private void eternalblade$quietRemovedMods(Logger logger, String message, Object key) {
        Identifier id = message.startsWith(eternalblade$UNKNOWN) ? Identifier.tryParse(String.valueOf(key)) : null;
        if (id == null || ModList.get().isLoaded(id.getNamespace())) {
            logger.error(message, key);
            return;
        }
        if (eternalblade$reported.add(id.getNamespace())) {
            logger.info("Skipping data saved by {}, which is no longer installed ({}); the rest of its data goes to the debug log", id.getNamespace(), id);
        } else {
            logger.debug(message, key);
        }
    }
}
