package dev.eternalblade.mixin.compat.ftblibrary;

import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * FTB Library 26.1.2.12 marks a few mobs as having no face icon (its quest-book mob icons) with {@code .invisible}
 * files in its own jar, the format it replaced with JSON settings, and then logs an error for each one it finds:
 * "Entity iceandfire:stone_statue is using legacy invisible texture, please update it to use the new system!", and the
 * same for undergarden:gwibling. The icons work as meant, and the files can't be taken away from outside the jar (a
 * resource pack can only add files), so that one message goes to the debug log instead. FTB Library's other errors are
 * left as they are. {@code require = 0} keeps the game starting once FTB Library changes this.
 */
@Pseudo
@Mixin(targets = "dev.ftb.mods.ftblibrary.icon.EntityIconLoader")
public abstract class EntityIconLoaderMixin {
    @Unique
    private static final String eternalblade$LEGACY_MESSAGE = "Entity {} is using legacy invisible texture";

    @Redirect(
            method = "prepare(Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)Ljava/util/Map;",
            at = @At(value = "INVOKE", target = "Lorg/slf4j/Logger;error(Ljava/lang/String;Ljava/lang/Object;)V"),
            require = 0)
    private void eternalblade$quietLegacyIcons(Logger logger, String message, Object entity) {
        if (message.startsWith(eternalblade$LEGACY_MESSAGE)) {
            logger.debug(message, entity);
        } else {
            logger.error(message, entity);
        }
    }
}
