package dev.eternalblade.fold;

import dev.eternalblade.registry.ModBlocks;
import dev.eternalblade.registry.ModEntities;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * One of the four crystals on the Fold's towers that hold up Entropy's shield (see {@link FoldArena}). While it's lit
 * it spins fast, glows and beams its light into Entropy's chest; any hit by a player (a swing, an arrow, the Arc Blade)
 * puts it out. Nothing else touches it, and it can't be moved or broken: the arena decides when it lights again.
 */
public class FoldCrystal extends Entity {
    private static final EntityDataAccessor<Boolean> DATA_LIT = SynchedEntityData.defineId(FoldCrystal.class, EntityDataSerializers.BOOLEAN);
    /** The Entropy its beam reaches, by entity id: -1 for none. */
    private static final EntityDataAccessor<Integer> DATA_TARGET = SynchedEntityData.defineId(FoldCrystal.class, EntityDataSerializers.INT);

    /** Tells clients its tower is shaking ({@link FoldArena#shakeTower}), and for how many ticks it does. */
    static final byte SHAKE = 61;
    public static final int SHAKE_TIME = 40;

    /** Which of the arena's four it is, and which of its resets put it here. */
    private int index, generation;
    /** On clients: how far it has turned, in ticks of a lit crystal's spin, this tick and the last. */
    public float spin, spinO;
    /** On clients: ticks its tower goes on shaking. */
    public int shake;

    public FoldCrystal(EntityType<? extends FoldCrystal> type, Level level) {
        super(type, level);
        this.blocksBuilding = true;
        this.spin = this.random.nextInt(1000);
        this.spinO = this.spin;
        setNoGravity(true);
    }

    FoldCrystal(Level level, int index, int generation, Vec3 at) {
        this(ModEntities.FOLD_CRYSTAL.get(), level);
        this.index = index;
        this.generation = generation;
        setPos(at);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder entityData) {
        entityData.define(DATA_LIT, true);
        entityData.define(DATA_TARGET, -1);
    }

    public int index() {
        return index;
    }

    public boolean isLit() {
        return entityData.get(DATA_LIT);
    }

    /** The Entropy its beam reaches, if it's lit and Entropy is here. */
    public @Nullable Entity beamTarget() {
        int id = entityData.get(DATA_TARGET);
        return id < 0 || !isLit() ? null : level().getEntity(id);
    }

    @Override
    public void tick() {
        if (level() instanceof ServerLevel level) {
            FoldArena arena = FoldArena.in(level);
            if (arena == null || arena.generation() != generation) {
                // Left over from before the arena was reset (or taken out of the Fold).
                discard();
                return;
            }
            boolean lit = arena.isLit(index);
            entityData.set(DATA_LIT, lit);
            Entity entropy = arena.entropy(level);
            entityData.set(DATA_TARGET, lit && entropy != null ? entropy.getId() : -1);
        } else {
            spinO = spin;
            spin += isLit() ? 1.0F : 0.15F;
            if (shake > 0) {
                shake--;
                crumble();
            }
            if (isLit() && random.nextInt(3) == 0) {
                level().addParticle(ParticleTypes.REVERSE_PORTAL, getRandomX(0.8), getY() + 1.0 + random.nextDouble(), getRandomZ(0.8),
                        0.0, 0.05, 0.0);
            }
        }
    }

    /** Dust and chips off its tower's sides, all the way down, for everyone in the arena to see. */
    private void crumble() {
        BlockParticleOption chip = new BlockParticleOption(ParticleTypes.BLOCK, ModBlocks.FOLD_BRICKS.get().defaultBlockState());
        for (int i = 0; i < 10; i++) {
            double angle = random.nextDouble() * Math.PI * 2.0, out = 3.1 + random.nextDouble() * 0.8;
            level().addAlwaysVisibleParticle(i < 8 ? chip : ParticleTypes.WHITE_ASH, true, getX() + Math.cos(angle) * out,
                    getY() - random.nextDouble() * 22.0, getZ() + Math.sin(angle) * out, 0.0, 0.0, 0.0);
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == SHAKE) shake = SHAKE_TIME;
        else super.handleEntityEvent(id);
    }

    @Override
    protected Entity.MovementEmission getMovementEmission() {
        return Entity.MovementEmission.NONE;
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean hurtClient(DamageSource source) {
        return isLit() && !isInvulnerableToBase(source) && source.getEntity() instanceof Player;
    }

    /** A player's hit puts it out, if it's lit; nothing else does anything. */
    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        if (isInvulnerableToBase(source) || !(source.getEntity() instanceof Player player) || !isLit()) return false;
        FoldArena arena = FoldArena.in(level);
        if (arena == null) return false;
        arena.putOut(level, this, player);
        return true;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return super.shouldRenderAtSqrDistance(distance) || isLit();
    }

    @Override
    public @Nullable ItemStack getPickResult() {
        return null;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        output.putInt("index", index);
        output.putInt("generation", generation);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        index = input.getIntOr("index", 0);
        generation = input.getIntOr("generation", 0);
    }
}
