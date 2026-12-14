package dev.eternalblade.compat.stellaris;

import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/**
 * Stellaris's Creative Rocket is an ordinary rocket that comes with a full tank: 3,000 mB, which is three launches at
 * 1,000 mB each, and broken down or landed it comes back as a plain Rocket. In this pack it never needs fuel (John's
 * call; DESIGN.md, "What the Cores make"). A rocket placed from one carries {@link #TAG}; while it does, its tank is
 * kept full, and it comes back as a Creative Rocket, so the lander that brings a player down hands one back too.
 *
 * <p>Hooked into Stellaris's {@code RocketEntity} by {@code mixin.compat.stellaris.RocketEntityMixin}. Stellaris isn't
 * a compile dependency, so its fuel figure (the synced {@code VehicleEntity.FUEL}, which launches check and spend) is
 * looked up by name, once.
 */
public final class CreativeRocket {
    public static final String TAG = "eternalblade.creative_rocket";
    private static final Identifier ITEM = Identifier.fromNamespaceAndPath("stellaris", "creative_rocket");
    private static final Logger LOGGER = LogUtils.getLogger();
    private static @Nullable EntityDataAccessor<Integer> fuel;
    private static boolean lookedUp;

    private CreativeRocket() {}

    /** A rocket just made from {@code stack}, to be placed: marked if the stack is a Creative Rocket. */
    public static void placed(ItemStack stack, @Nullable Entity rocket) {
        if (rocket != null && BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(ITEM)) {
            rocket.addTag(TAG);
        }
    }

    /** Every tick, on the server: a marked rocket's tank back up to {@code capacity}. */
    public static void tick(Entity rocket, int capacity) {
        if (rocket.level().isClientSide() || !rocket.entityTags().contains(TAG)) {
            return;
        }
        EntityDataAccessor<Integer> accessor = fuel(rocket);
        if (accessor != null && rocket.getEntityData().get(accessor) < capacity) {
            rocket.getEntityData().set(accessor, capacity);
        }
    }

    /** The item a rocket turns back into: for a marked one, a Creative Rocket carrying everything the plain one did. */
    public static ItemStack item(Entity rocket, ItemStack stack) {
        if (!rocket.entityTags().contains(TAG)) {
            return stack;
        }
        return BuiltInRegistries.ITEM.getOptional(ITEM).map(stack::transmuteCopy).orElse(stack);
    }

    @SuppressWarnings("unchecked")
    private static @Nullable EntityDataAccessor<Integer> fuel(Entity rocket) {
        if (!lookedUp) {
            lookedUp = true;
            try {
                // A public static field of the rocket's superclass, VehicleEntity; getField finds inherited ones.
                fuel = (EntityDataAccessor<Integer>) rocket.getClass().getField("FUEL").get(null);
            } catch (ReflectiveOperationException | ClassCastException e) {
                LOGGER.warn("Couldn't find Stellaris's rocket fuel, so Creative Rockets will burn fuel like any other", e);
            }
        }
        return fuel;
    }
}
