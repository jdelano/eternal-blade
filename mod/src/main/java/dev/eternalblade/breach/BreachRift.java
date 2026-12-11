package dev.eternalblade.breach;

import dev.eternalblade.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The crack a Breach Stabilizer holds open into the Fold (see {@link BreachStabilizerBlockEntity}): three wide and four
 * tall, hanging over the Stabilizer, with Ada's stasis cell seen through it (client.BreachRiftRenderer). Nothing
 * touches it. It isn't saved: it goes when its Breach closes, and the Stabilizer puts it back if it's missing.
 */
public class BreachRift extends Entity {
    public static final float WIDTH = 3.0F, HEIGHT = 4.0F;
    private @Nullable BlockPos stabilizer;
    private long breachId;

    public BreachRift(EntityType<? extends BreachRift> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        setNoGravity(true);
    }

    BreachRift(Level level, BlockPos stabilizer, long breachId, Vec3 at) {
        this(ModEntities.BREACH_RIFT.get(), level);
        this.stabilizer = stabilizer.immutable();
        this.breachId = breachId;
        setPos(at);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder entityData) {}

    @Override
    public void tick() {
        if (level() instanceof ServerLevel level) {
            if (tickCount % 20 == 0 && (stabilizer == null || !BreachStabilizerBlockEntity.holds(level, stabilizer, breachId))) discard();
            return;
        }
        // Light spilling from the crack.
        for (int i = 0; i < 2; i++) {
            level().addParticle(ParticleTypes.REVERSE_PORTAL, getX() + (random.nextDouble() - 0.5) * WIDTH, getY() + random.nextDouble() * HEIGHT,
                    getZ() + (random.nextDouble() - 0.5) * WIDTH, 0.0, -0.05, 0.0);
        }
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        return false;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    public @Nullable ItemStack getPickResult() {
        return null;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {}

    @Override
    protected void readAdditionalSaveData(ValueInput input) {}
}
