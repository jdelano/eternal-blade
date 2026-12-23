package dev.eternalblade.mixin.world;

import net.minecraft.world.level.BaseSpawner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Lets a spawner in the Outer Fold be told to wait (fold/OuterFold). */
@Mixin(BaseSpawner.class)
public interface BaseSpawnerAccessor {
    @Accessor("spawnDelay")
    void eternalblade$setSpawnDelay(int ticks);
}
