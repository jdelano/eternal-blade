package dev.eternalblade.mixin.compat.extendedae;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * ExtendedAE 1.1.2 wraps the block-atlas sprite in try-with-resources in {@code putVertex}, so every vertex it
 * builds closes the sprite and frees the texture's image. Mekanism builds every dynamic model while models bake,
 * which happens before the atlas is uploaded, so the Assembler Matrix Glass textures reach the upload already
 * freed. Linux drivers ignore that; Apple's driver crashes the game on start. The sprite belongs to the atlas,
 * so the fix is to never close it here. {@code require = 0} keeps the game starting once ExtendedAE fixes it.
 */
@Pseudo
@Mixin(targets = "com.glodblock.github.extendedae.client.model.AssemblerGlassBakedModel")
public abstract class AssemblerGlassBakedModelMixin {
    @Redirect(
            method = "putVertex",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;close()V"),
            require = 0)
    private void eternalblade$keepAtlasSprite(TextureAtlasSprite sprite) {
        // Deliberately empty: the atlas owns this sprite and closes it on reload.
    }
}
