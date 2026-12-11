package dev.eternalblade.fold;

import dev.eternalblade.registry.ModBlocks;
import dev.eternalblade.registry.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Ada Vane, in her stasis cell in the Fold (see {@link FoldArena}). Until the cell opens she stands asleep in the air,
 * eyes closed, and time doesn't touch her: nothing moves her or hurts her. Once Entropy has fallen and a player offers
 * the cell a Block of Eternium, she wakes, says a few words to whoever is there, and walks out across the arena
 * through her lock, the way home. Where she's gone, the players follow, and the ending plays as they leave.
 */
public class Ada extends PathfinderMob {
    public static final int ASLEEP = 0, WAKING = 1, TALKING = 2, WALKING = 3;
    private static final EntityDataAccessor<Integer> DATA_PHASE = SynchedEntityData.defineId(Ada.class, EntityDataSerializers.INT);
    /** How long she takes to wake, and between lines. */
    private static final int WAKE_TICKS = 50, LINE_TICKS = 90;
    /** Her lines as she wakes ({@code message.eternalblade.ada.<n>}, from 1), and the last, at the lock. */
    private static final int LINES = 4, LAST_LINE = 5;
    /** Her way out: down the middle of the arena to the lock's field, the last point in it. */
    private static final Vec3[] ROUTE = {
            new Vec3(40.5, FoldBuilder.GROUND, 9.5), new Vec3(40.5, FoldBuilder.GROUND, 24.5), new Vec3(40.5, FoldBuilder.GROUND, 40.5),
            new Vec3(40.5, FoldBuilder.GROUND, 56.5), new Vec3(40.5, FoldBuilder.GROUND, 72.5), new Vec3(40.5, FoldBuilder.GROUND, 75.5),
            new Vec3(40.5, FoldBuilder.GROUND, 77.6)};
    /** Ticks without getting closer to the next point before she steps past whatever is in her way. */
    private static final int STUCK_TICKS = 80;
    /** How long she waits at the lock, turned to whoever is following, before she steps through. */
    private static final int PAUSE_TICKS = 60;
    /** Ada's color, for her name when she speaks. */
    public static final int COLOR = 0x8FB8FF;

    /** Which time the arena put her in her cell: one from before a story reset takes herself away. */
    private int generation;
    /** Ticks in the current phase; the line she's on; the point of her route she's heading for. */
    private int phaseTicks, line, waypoint;
    /** On the server, while walking: the closest she has come to her next point, and when she last came closer. */
    private double bestDistance = Double.MAX_VALUE;
    private int lastProgress, pauseUntil;

    public Ada(EntityType<? extends Ada> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        setInvulnerable(true);
        setNoGravity(true);
    }

    Ada(Level level, int generation) {
        this(ModEntities.ADA.get(), level);
        this.generation = generation;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_PHASE, ASLEEP);
    }

    public int phase() {
        return entityData.get(DATA_PHASE);
    }

    /** Whether she's still in stasis, or not yet awake: her eyes are closed. */
    public boolean eyesClosed() {
        return phase() == ASLEEP || phase() == WAKING && phaseTicks < WAKE_TICKS / 2;
    }

    int generation() {
        return generation;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        if (DATA_PHASE.equals(accessor) && level().isClientSide()) phaseTicks = 0;
    }

    private void setPhase(int phase) {
        entityData.set(DATA_PHASE, phase);
        phaseTicks = 0;
    }

    /** The cell has opened: she wakes. */
    void wake() {
        if (phase() != ASLEEP) return;
        setPhase(WAKING);
    }

    @Override
    public void tick() {
        if (level() instanceof ServerLevel level) {
            FoldArena arena = FoldArena.in(level);
            if (arena == null || arena.isStray(this)) {
                discard();
                return;
            }
        }
        // Both sides count, so her eyes open on clients when they do on the server.
        phaseTicks++;
        if (phase() == ASLEEP) {
            setDeltaMovement(Vec3.ZERO);
            Vec3 at = FoldBuilder.ADA_AT;
            if (position().distanceToSqr(at) > 1.0E-4) setPos(at);
            setYRot(0.0F);
            setYHeadRot(0.0F);
            setYBodyRot(0.0F);
            setXRot(0.0F);
        }
        super.tick();
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        switch (phase()) {
            case WAKING -> {
                if (phaseTicks == 1) {
                    setNoGravity(false);
                    level.playSound(null, getX(), getY() + 1.0, getZ(), SoundEvents.BEACON_DEACTIVATE, SoundSource.NEUTRAL, 1.5F, 1.2F);
                }
                if (phaseTicks == WAKE_TICKS / 2) {
                    level.playSound(null, getX(), getY() + 1.0, getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 1.5F, 1.0F);
                    level.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 1.0, getZ(), 20, 0.3, 0.6, 0.3, 0.02);
                }
                lookAtNearest(level);
                if (phaseTicks >= WAKE_TICKS) {
                    setPhase(TALKING);
                    line = 0;
                }
            }
            case TALKING -> {
                lookAtNearest(level);
                if (phaseTicks == 1 || phaseTicks % LINE_TICKS == 0) {
                    line++;
                    if (line > LINES) {
                        setPhase(WALKING);
                        waypoint = 0;
                        bestDistance = Double.MAX_VALUE;
                        lastProgress = 0;
                    } else {
                        say(level, line);
                    }
                }
            }
            case WALKING -> walk(level);
            default -> { }
        }
    }

    /** Down the route to the lock, a moment there for whoever is following, and through it. */
    private void walk(ServerLevel level) {
        if (waypoint >= ROUTE.length || inLock(level)) {
            stepThrough(level);
            return;
        }
        if (phaseTicks < pauseUntil) {
            lookAtNearest(level);
            return;
        }
        Vec3 next = ROUTE[waypoint];
        boolean last = waypoint == ROUTE.length - 1;
        double distance = Math.hypot(getX() - next.x, getZ() - next.z);
        if (distance < (last ? 0.3 : 1.0)) {
            waypoint++;
            bestDistance = Double.MAX_VALUE;
            lastProgress = phaseTicks;
            if (waypoint == ROUTE.length - 1) {
                say(level, LAST_LINE);
                pauseUntil = phaseTicks + PAUSE_TICKS;
                lastProgress = pauseUntil;
                return;
            }
            if (waypoint >= ROUTE.length) return;
            // On to the next point in the same stride, so she doesn't stop at each one.
            next = ROUTE[waypoint];
            last = waypoint == ROUTE.length - 1;
            distance = Math.hypot(getX() - next.x, getZ() - next.z);
        }
        if (distance < bestDistance - 0.25) {
            bestDistance = distance;
            lastProgress = phaseTicks;
        } else if (phaseTicks - lastProgress > STUCK_TICKS) {
            // Something's in her way (a pillar a player left, say): she steps past it.
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY() + 1.0, getZ(), 30, 0.3, 0.8, 0.3, 0.05);
            snapTo(next.x, next.y, next.z, getYRot(), 0.0F);
            lastProgress = phaseTicks;
            return;
        }
        // Straight on to the next point, every tick: her way down the middle of the arena is a straight line on a flat
        // floor, so she needs no path, and following one made her stop and start. What a player puts in her way she
        // steps past (above); players themselves don't block her.
        getMoveControl().setWantedPosition(next.x, next.y, next.z, last ? 0.8 : 0.85);
    }

    private boolean inLock(ServerLevel level) {
        return level.getBlockState(blockPosition()).is(ModBlocks.FOLD_PORTAL.get());
    }

    /** Through her lock and out of the Fold. */
    private void stepThrough(ServerLevel level) {
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY() + 1.0, getZ(), 60, 0.4, 1.0, 0.4, 0.1);
        level.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 1.0, getZ(), 20, 0.3, 0.8, 0.3, 0.05);
        level.playSound(null, getX(), getY() + 1.0, getZ(), SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), SoundSource.NEUTRAL, 1.0F, 1.2F);
        FoldArena arena = FoldArena.in(level);
        if (arena != null) arena.adaLeft(level);
        discard();
    }

    private void lookAtNearest(ServerLevel level) {
        Player player = level.getNearestPlayer(this, 16.0);
        if (player != null) getLookControl().setLookAt(player, 30.0F, 30.0F);
    }

    /** Line {@code n} of what she says, to everyone in the Fold, as chat. */
    private void say(ServerLevel level, int n) {
        Component message = Component.translatable("chat.type.text", name(), Component.translatable("message.eternalblade.ada." + n));
        for (ServerPlayer player : level.players()) player.sendSystemMessage(message);
        level.playSound(null, getX(), getY() + 1.6, getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.NEUTRAL, 0.6F, 1.4F);
    }

    /** Her name, in her color. */
    public static MutableComponent name() {
        return Component.translatable("entity.eternalblade.ada").withColor(COLOR);
    }

    // --- Time doesn't touch her: nothing hurts her or moves her

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        // Only /kill and the void take her away; the arena then puts her back while her cell is sealed.
        return (source.is(DamageTypes.GENERIC_KILL) || source.is(DamageTypes.FELL_OUT_OF_WORLD)) && super.hurtServer(level, source, damage);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void pushEntities() {
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distSqr) {
        return false;
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    public boolean isInvulnerable() {
        return true;
    }

    @Override
    public @Nullable ItemStack getPickResult() {
        return null;
    }

    @Override
    protected Entity.MovementEmission getMovementEmission() {
        return phase() == ASLEEP ? Entity.MovementEmission.NONE : super.getMovementEmission();
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("generation", generation);
        output.putInt("phase", phase());
        output.putInt("phase_ticks", phaseTicks);
        output.putInt("line", line);
        output.putInt("waypoint", waypoint);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        generation = input.getIntOr("generation", 0);
        entityData.set(DATA_PHASE, input.getIntOr("phase", ASLEEP));
        phaseTicks = input.getIntOr("phase_ticks", 0);
        line = input.getIntOr("line", 0);
        waypoint = input.getIntOr("waypoint", 0);
        setNoGravity(phase() == ASLEEP);
    }
}
