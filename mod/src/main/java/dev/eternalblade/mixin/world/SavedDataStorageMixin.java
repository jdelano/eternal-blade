package dev.eternalblade.mixin.world;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.eternalblade.EternalBlade;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.SavedDataStorage;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * One saved-data file that can't be written must not stop the rest from being saved.
 *
 * <p>The game writes a world's saved data (Iron Vault's disks, Lootr's chests, this mod's sites and the rest) as a chain
 * of saves, each waiting for the one before, and vanilla only logs a file it can't write. Utilitarian 0.24.1 rethrows
 * that failure instead, which breaks the chain: every save after it is skipped, silently, for the rest of the session,
 * though each piece of data counts as saved. On Windows a file can be locked for a moment while something else reads it
 * (Simple Backups copying the world, say), and that cost John's family their Tidewalker's Astrolabes: they went into
 * Iron Vault after one such failure and were never written. Here a file that can't be written is logged and the other
 * saves go on, and the file is written again at the next save.
 */
@Mixin(SavedDataStorage.class)
public abstract class SavedDataStorageMixin {
    @Shadow
    @Final
    private Map<SavedDataType<?>, Optional<SavedData>> cache;

    /** Files that couldn't be written, to try again at the next save. Added to from the IO threads. */
    @Unique
    private final Set<SavedDataType<?>> eternalblade$unsaved = ConcurrentHashMap.newKeySet();

    @WrapMethod(method = "tryWrite")
    private void eternalblade$keepSaving(SavedDataType<?> type, CompoundTag tag, Operation<Void> original) {
        try {
            original.call(type, tag);
        } catch (RuntimeException e) {
            EternalBlade.LOGGER.error("Couldn't save {}; the rest of the world's data is still saved, and this is tried again at the next save",
                    type.id(), e);
            eternalblade$unsaved.add(type);
        }
    }

    /** At the start of every save, whatever couldn't be written last time is marked to be written again. */
    @Inject(method = "scheduleSave", at = @At("HEAD"))
    private void eternalblade$retryUnsaved(CallbackInfoReturnable<CompletableFuture<?>> cir) {
        for (Iterator<SavedDataType<?>> it = eternalblade$unsaved.iterator(); it.hasNext(); ) {
            Optional<SavedData> data = cache.get(it.next());
            it.remove();
            if (data != null) data.ifPresent(SavedData::setDirty);
        }
    }
}
