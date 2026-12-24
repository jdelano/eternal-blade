package dev.eternalblade.entropy;

import dev.eternalblade.armor.EternalShield;
import dev.eternalblade.fold.Ada;
import dev.eternalblade.fold.Finisher;
import dev.eternalblade.fold.FoldArena;
import dev.eternalblade.fold.FoldNet;
import dev.eternalblade.item.EternalBladeItem;
import dev.eternalblade.registry.ModEffects;
import dev.eternalblade.registry.ModEntities;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

/**
 * Entropy, in the body it built for itself: a hunched stone giant split with violet light, one arm massive and
 * hanging to the ground, the other broken into pieces held together by beams, six stones circling it.
 *
 * <p>Only the Eternal Blade hurts it ({@link EternalBladeItem#DAMAGE_TYPE}, the swing and the Arc Blade alike);
 * anything else rings off it. Its body takes {@link #BODY} damage (see {@link EntropyMonster}), shown on a purple boss
 * bar.
 *
 * <p>Against a team in the Fold it's stronger ({@link #facing}): a bigger body, shorter rests, more constructs, and its
 * attacks turn from one player to another.
 *
 * <p>Its attacks, besides the nine weapons the Relics counter ({@link EntropyWeapon}), one at a time with a breath between:
 * <ul>
 * <li><b>The slam:</b> when a target is in front of it and near the ground, it raises the great arm and brings it
 *     down, hurting and throwing everything near where it lands.</li>
 * <li><b>The barrage:</b> the six circling stones spin faster, then fly off one after another, turning after their
 *     targets ({@link EntropyStone}). They take a while to form again.</li>
 * <li><b>The hand:</b> the broken hand flies out on its beam and grabs a player, then drags them back for a slam. Any
 *     hit by a player on the hand ({@link EntropyHand}) breaks its grip.</li>
 * <li><b>The tower punch:</b> when someone camps on top of one of the arena's towers, the broken hand flies out as a fist
 *     and strikes the tower under them: it shakes, though nothing breaks it, and throws them off, too shaken to fly for a
 *     moment. The fall doesn't hurt.</li>
 * <li><b>The beam:</b> light gathers in the crack in its chest, then pours out in a beam that reaches across the whole
 *     arena and sweeps over it and back, stopped only by blocks. Where it strikes the floor, it runs on along it.</li>
 * <li><b>The call:</b> it calls its constructs through rifts around the players fighting it: a Resonator for each of
 *     them, one or two more against a team, and others.</li>
 * </ul>
 * A hit that doesn't land grabs and throws no one; one the Eternal Armor's shield soaks still lands.
 *
 * <p>In the Fold, four crystals shield it (see {@link FoldArena}): while any is lit, nothing hurts it, not even the
 * Blade, and an arc of light crawls over its body, as over a charged creeper's. Its body stops at half until the
 * crystals have lit again there, and at each tenth until the weapon due there has struck. Each of its weapons leaves a
 * cloud of its color hanging over the fight, and is a danger everyone has to dodge, on foot, while it goes on fighting
 * ({@link GreatAttack}).
 */
public class Entropy extends EntropyMonster {
    public static final float BODY = 1_000_000.0F;
    /** The model is drawn this many times over: about eight blocks tall. */
    public static final float SCALE = 4.0F;

    /** Its attacks, as clients see them for its animations. */
    public static final int NONE = 0, SLAM = 1, BARRAGE = 2, HAND = 3, BEAM = 4, CALL = 5, SHRUG = 6, MAJOR = 7, PUNCH = 8;
    private static final int ATTACKS = 9;
    /** Ticks between one attack's end and the next one's start. */
    private static final int BREATH = 20;

    public static final int SLAM_WINDUP = 20, SLAM_TIME = 34, SLAM_COOLDOWN = 60;
    public static final float SLAM_DAMAGE = 200.0F;
    /** How far ahead the fist lands, and how far from there the blow reaches. */
    private static final double SLAM_AHEAD = 3.0, SLAM_RADIUS = 4.5;

    public static final int STONES = 6;
    public static final int BARRAGE_WINDUP = 20, BARRAGE_GAP = 4, BARRAGE_TIME = BARRAGE_WINDUP + STONES * BARRAGE_GAP,
            BARRAGE_COOLDOWN = 160, STONES_REFORM = 120;

    public static final int HAND_WINDUP = 12, HAND_REACH = 30, HAND_COOLDOWN = 200;
    public static final float HAND_DAMAGE = 150.0F;
    /** Blocks a tick, out and back; while dragging someone; how far it reaches; how close it must come to grab. */
    private static final double HAND_SPEED = 1.6, HAND_DRAG_SPEED = 0.9, HAND_RANGE = 28.0, HAND_GRAB = 1.8;
    private static final int REACHING = 0, DRAGGING = 1, RETURNING = 2;

    /** The tower punch (John's son's idea): what being shaken off does, and ticks before they can fly again. */
    public static final int PUNCH_COOLDOWN = 140, PUNCH_HOLD = 50;
    public static final float PUNCH_DAMAGE = 150.0F;
    /** Blocks a tick, out and back; how far from the tower's middle and how far under its top the fist lands. */
    private static final double PUNCH_SPEED = 2.4, PUNCH_OUT = 3.6, PUNCH_UNDER = 1.2;

    /** Ticks before it, each way across, and in all (over and back). */
    public static final int BEAM_WINDUP = 30, BEAM_SWEEP = 50, BEAM_TIME = BEAM_WINDUP + 2 * BEAM_SWEEP, BEAM_COOLDOWN = 300;
    /** Ticks at the end of the windup when it turns to where the sweep starts, a thin line of light showing the way. */
    public static final int BEAM_SIGHT = 15;
    public static final float BEAM_DAMAGE = 200.0F;
    /** Degrees the beam sweeps, centered on its target; how many a tick its middle follows them round, and up and down. */
    private static final float BEAM_ARC = 120.0F, BEAM_YAW_RATE = 0.4F, BEAM_PITCH_RATE = 1.5F;
    /** Longer than the arena is from corner to corner; and how near it is a hit. */
    public static final double BEAM_RANGE = 128.0, BEAM_REACH = 1.2;
    /** How far over the floor it runs on along it. */
    public static final double BEAM_RUN_HEIGHT = 0.6;
    /** Far off it moves several blocks a tick, so it's traced this many times between one tick and the next. */
    private static final int BEAM_TRACES = 4;

    public static final int CALL_WINDUP = 30, CALL_TIME = 50;
    /**
     * By stage (its first, second and last third): ticks between calls, the Resonators near it that a call brings the
     * number back up to against one player, the others each call brings, and the most of those near it at once.
     */
    private static final int[] CALL_COOLDOWN = {500, 400, 400}, RESONATORS = {1, 1, 2}, CALL_OTHERS = {2, 2, 3}, MOST_OTHERS = {3, 4, 6};
    /**
     * Against a team, a Resonator for each player, up to this many: one each to deal with, so no one can stand still and
     * swing (John's call), but not a crowd on anyone. And by stage, a few more than that (his call too, once four of them
     * had fought it).
     */
    private static final int TEAM_RESONATORS = 6;
    private static final int[] TEAM_MORE = {1, 1, 2};

    public static final int SHRUG_WINDUP = 10, SHRUG_TIME = 22, SHRUG_COOLDOWN = 100;
    public static final float SHRUG_DAMAGE = 100.0F;
    /** The shrug bursts from this high up its body, and reaches this far. */
    private static final double SHRUG_HEIGHT = 5.0, SHRUG_RADIUS = 8.0;

    /**
     * Against a team: each player past the first adds this much of {@link #BODY} to its body, up to {@link #MOST_BODY}
     * times it in all.
     */
    private static final float BODY_PER_PLAYER = 0.5F, MOST_BODY = 4.0F;
    /** Its cooldowns and breaths against 1, 2, 3, and 4 or more players, as a share of what they are against one. */
    private static final float[] TEAM_TEMPO = {1.0F, 0.9F, 0.8F, 0.7F};

    /** Ticks: the warning on everyone's screen before the weapon strikes, and the whole attack. */
    public static final int MAJOR_WARNING = 60, MAJOR_TIME = 80;
    /**
     * Ticks from the end of one weapon's danger to the next one's warning, for everyone to fly again: against one player,
     * and more for each one past the first, up to three, since a team brings it to its next tenth sooner.
     */
    private static final int MAJOR_REST = 40, MAJOR_REST_MORE = 20;
    /** How far its weapons reach (everyone in the fight), and how far off its warnings show. */
    public static final double FIGHT_RANGE = 64.0, WATCH_RANGE = 96.0;
    /** The most mobs one weapon strikes besides the players, the nearest first, so a farm nearby can't fill the sky with the Tempest's lightning. */
    public static final int MOBS_STRUCK = 32;

    /**
     * Points on its model, in the model's own pixels (y down, its front toward -z), from entropy_art.py: where the
     * broken hand hangs and its middle, the end of the forearm it hangs from, the crack in its chest, and the circling
     * stones' orbit.
     */
    public static final Vec3 HAND_REST = new Vec3(-10.5, 18.32, -0.16), HAND_MIDDLE = new Vec3(0.0, 3.0, 0.0),
            FOREARM = new Vec3(-10.0, 16.38, -1.54), CHEST = new Vec3(0.0, 2.2, -7.2);
    public static final float STONE_ORBIT = 15.0F;
    public static final float[] STONE_HEIGHT = {-5.0F, -2.0F, 1.0F, -5.0F, -2.0F, 1.0F};

    private static final EntityDataAccessor<Integer> DATA_ATTACK = SynchedEntityData.defineId(Entropy.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_ATTACK_TICK = SynchedEntityData.defineId(Entropy.class, EntityDataSerializers.INT);
    /** Which of the six stones are thrown, a bit each. */
    private static final EntityDataAccessor<Integer> DATA_STONES = SynchedEntityData.defineId(Entropy.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_HAND_OUT = SynchedEntityData.defineId(Entropy.class, EntityDataSerializers.BOOLEAN);
    /** Where the hand's middle is while it's out, from Entropy's feet, in blocks. */
    private static final EntityDataAccessor<Vector3fc> DATA_HAND = SynchedEntityData.defineId(Entropy.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Vector3fc> DATA_BEAM = SynchedEntityData.defineId(Entropy.class, EntityDataSerializers.VECTOR3);
    /** How far the beam reaches before a block stops it; 0 when it's not shining. */
    private static final EntityDataAccessor<Float> DATA_BEAM_LENGTH = SynchedEntityData.defineId(Entropy.class, EntityDataSerializers.FLOAT);
    /** How far it runs on along the floor from there; 0 if it isn't the floor that stops it. */
    private static final EntityDataAccessor<Float> DATA_BEAM_RUN = SynchedEntityData.defineId(Entropy.class, EntityDataSerializers.FLOAT);
    /** The weapon it's turning on the fight, during {@link #MAJOR}. */
    private static final EntityDataAccessor<Integer> DATA_WEAPON = SynchedEntityData.defineId(Entropy.class, EntityDataSerializers.INT);
    /** Whether its crystals shield it (in the Fold). */
    private static final EntityDataAccessor<Boolean> DATA_SHIELDED = SynchedEntityData.defineId(Entropy.class, EntityDataSerializers.BOOLEAN);
    private static final DustParticleOptions RIFT = new DustParticleOptions(0xA664EC, 2.0F);

    private final ServerBossEvent bossEvent = new ServerBossEvent(Mth.createInsecureUUID(this.random), getDisplayName(),
            BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_10);
    private final EntropyHand hand;
    private final PartEntity<?>[] parts;

    // The fight, on the server.
    private final int[] cooldowns = new int[ATTACKS];
    private int breath;
    private int ringCooldown;
    private int stonesReform;
    private @Nullable LivingEntity foe;
    private Vec3 handAt = Vec3.ZERO;
    private int handPhase;
    private @Nullable LivingEntity held;
    /** The middle of the beam's sweep, which way it goes first (1 or -1), and where it pointed last tick. */
    private float beamYaw, beamPitch, beamSweep, beamWas;
    /** The tower it's punching ({@link FoldArena#towerTop}). */
    private int punched;
    /** How many of its nine weapons it has used: one more each tenth of its body lost ({@link #weaponAt}). */
    private int majorsDone;
    /** The weapon it's fighting with, from its warning until its danger has passed; and ticks until it may use the next. */
    private @Nullable GreatAttack great;
    private int majorRest;

    // The finishing move (fold.Finisher), on the server: who struck the blow, where they were, where it fell and the way
    // it faced, and whether its fall has been rewarded yet.
    private boolean finishing, rewarded;
    private @Nullable UUID hero;
    private Vec3 heroStart = Vec3.ZERO, fellAt = Vec3.ZERO;
    private float fellYaw;

    // Where the hand and the beam were last tick and are this tick, to draw them smoothly between ticks.
    private Vec3 handOffsetO = Vec3.ZERO, handOffsetNow = Vec3.ZERO, beamO = new Vec3(0.0, 0.0, 1.0), beamNow = beamO;
    private boolean handWasOut;

    public Entropy(EntityType<? extends Entropy> type, Level level) {
        super(type, level, BODY);
        this.hand = new EntropyHand(this);
        this.parts = new PartEntity<?>[] {hand};
        // The hand's id follows Entropy's, so the server and clients agree on it.
        setId(ENTITY_COUNTER.getAndAdd(parts.length + 1) + 1);
        this.xpReward = 500;
        bossEvent.setDarkenScreen(true);
        // Players' games play the fight's music while this bar is up in the Fold (client.ThemeMusic).
        bossEvent.setPlayBossMusic(true);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, BODY)
            .add(Attributes.ATTACK_DAMAGE, SLAM_DAMAGE)
            .add(Attributes.MOVEMENT_SPEED, 0.22)
            .add(Attributes.FOLLOW_RANGE, 64.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
            .add(Attributes.STEP_HEIGHT, 2.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_ATTACK, NONE);
        entityData.define(DATA_ATTACK_TICK, 0);
        entityData.define(DATA_STONES, 0);
        entityData.define(DATA_HAND_OUT, false);
        entityData.define(DATA_HAND, new Vector3f());
        entityData.define(DATA_BEAM, new Vector3f(0.0F, 0.0F, 1.0F));
        entityData.define(DATA_BEAM_LENGTH, 0.0F);
        entityData.define(DATA_BEAM_RUN, 0.0F);
        entityData.define(DATA_WEAPON, 0);
        entityData.define(DATA_SHIELDED, false);
    }

    /** The attack under way ({@link #SLAM} and so on), or {@link #NONE}. */
    public int getAttack() {
        return entityData.get(DATA_ATTACK);
    }

    /** Ticks into the attack under way. */
    public int getAttackTick() {
        return entityData.get(DATA_ATTACK_TICK);
    }

    /** Which stones are thrown: bit i for stone i. */
    public int getThrownStones() {
        return entityData.get(DATA_STONES);
    }

    public boolean isHandOut() {
        return entityData.get(DATA_HAND_OUT);
    }

    /** Where the hand's middle is while it's out, from Entropy's feet. */
    public Vec3 getHandOffset() {
        Vector3fc v = entityData.get(DATA_HAND);
        return new Vec3(v.x(), v.y(), v.z());
    }

    /** Where the hand's middle is, between last tick and this one. */
    public Vec3 getHandOffset(float partialTicks) {
        return handOffsetO.lerp(handOffsetNow, partialTicks);
    }

    public Vec3 getBeamDirection() {
        Vector3fc v = entityData.get(DATA_BEAM);
        return new Vec3(v.x(), v.y(), v.z());
    }

    /** Which way the beam points, between last tick and this one. */
    public Vec3 getBeamDirection(float partialTicks) {
        return beamO.lerp(beamNow, partialTicks).normalize();
    }

    public float getBeamLength() {
        return entityData.get(DATA_BEAM_LENGTH);
    }

    /** How far the beam runs on along the floor, {@link #BEAM_RUN_HEIGHT} over where it struck it; 0 if it doesn't. */
    public float getBeamRun() {
        return entityData.get(DATA_BEAM_RUN);
    }

    /** The weapon it's turning on the fight, during {@link #MAJOR}. */
    public EntropyWeapon getWeapon() {
        return EntropyWeapon.values()[Mth.clamp(entityData.get(DATA_WEAPON), 0, EntropyWeapon.values().length - 1)];
    }

    /** Whether its crystals shield it, in the Fold: nothing hurts it then. */
    public boolean isShielded() {
        return entityData.get(DATA_SHIELDED);
    }

    /** Which third of its body it's down to: 1 at first, 3 in the last third. */
    public int stage() {
        float left = getBody() / getMaxBody();
        return left > 2.0F / 3.0F ? 1 : left > 1.0F / 3.0F ? 2 : 3;
    }

    /**
     * It fights faster as it breaks, and against a team: its cooldowns and breaths are this share of what they are against
     * one player in the first stage.
     */
    private float tempo() {
        float team = TEAM_TEMPO[Mth.clamp(prey().size(), 1, TEAM_TEMPO.length) - 1];
        return team * switch (stage()) {
            case 1 -> 1.0F;
            case 2 -> 0.8F;
            default -> 0.6F;
        };
    }

    /** What's left of its body when weapon {@code i} (from 0) is due: one each tenth of its body, the last at a tenth. */
    private float weaponAt(int i) {
        int weapons = EntropyWeapon.values().length;
        return getMaxBody() * (weapons - i) / (weapons + 1);
    }

    /** How many of its weapons it should have used by now. */
    private int majorsDue() {
        int due = 0;
        while (due < EntropyWeapon.values().length && getBody() <= weaponAt(due)) due++;
        return due;
    }

    /**
     * {@code players} are in the Fold with it: its body grows for the most there have been at once, the same share of it
     * left. It doesn't shrink when some of them fall.
     */
    public void facing(int players) {
        growBody(BODY * Math.min(MOST_BODY, 1.0F + BODY_PER_PLAYER * (players - 1)));
    }

    /** The players it's fighting: those near it that it can hurt. */
    private List<Player> prey() {
        return level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(FIGHT_RANGE),
                p -> p.isAlive() && !p.isSpectator() && !p.isCreative());
    }

    /** After an attack, one time in two, it turns on another of the players fighting it, so no one is left alone to hit it. */
    private void turnToAnother() {
        if (random.nextBoolean()) return;
        List<Player> others = prey();
        others.removeIf(p -> p == getTarget() || !canAttack(p));
        if (!others.isEmpty()) setTarget(others.get(random.nextInt(others.size())));
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(2, new FightGoal());
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.6));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 24.0F));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    // --- Its model, in the world

    /** Where a point on its model is, from its feet, in blocks, for a body turned to {@code bodyYaw}. */
    public static Vec3 modelToOffset(Vec3 px, float bodyYaw) {
        // As LivingEntityRenderer draws it: turned by 180 - body yaw, flipped in x and y, scaled, and raised 1.501.
        double x = -px.x / 16.0 * SCALE, y = -(px.y / 16.0 - 1.501) * SCALE, z = px.z / 16.0 * SCALE;
        double a = Math.toRadians(180.0 - bodyYaw), cos = Math.cos(a), sin = Math.sin(a);
        return new Vec3(x * cos + z * sin, y, -x * sin + z * cos);
    }

    /** The other way: the point on its model at {@code offset} from its feet. */
    public static Vec3 offsetToModel(Vec3 offset, float bodyYaw) {
        double a = -Math.toRadians(180.0 - bodyYaw), cos = Math.cos(a), sin = Math.sin(a);
        double x = offset.x * cos + offset.z * sin, z = -offset.x * sin + offset.z * cos;
        return new Vec3(-x / SCALE * 16.0, (-offset.y / SCALE + 1.501) * 16.0, z / SCALE * 16.0);
    }

    /**
     * Where circling stone {@code i} is on the model at {@code time}, the world's game time in ticks: EntropyModel draws
     * it there, and it's thrown from there. Game time, unlike an entity's age, is the same on the server and clients.
     */
    public static Vec3 stoneOnModel(int i, double time) {
        double angle = time * 0.015 + i * Math.PI / 3.0;
        return new Vec3(Math.cos(angle) * STONE_ORBIT, STONE_HEIGHT[i] + Math.sin(time * 0.07 + i) * 1.5, Math.sin(angle) * STONE_ORBIT);
    }

    private Vec3 inWorld(Vec3 px) {
        return position().add(modelToOffset(px, yBodyRot));
    }

    // --- Its body

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        if (isShielded() && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            if (ringCooldown <= 0 && source.getEntity() != null) {
                ringCooldown = 10;
                level.playSound(null, getX(), getY() + 4.0, getZ(), SoundEvents.SHIELD_BLOCK.value(), SoundSource.HOSTILE, 2.0F, 0.5F);
                level.playSound(null, getX(), getY() + 4.0, getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 2.0F, 1.5F);
                if (source.getEntity() instanceof ServerPlayer player) {
                    player.sendOverlayMessage(Component.translatable("message.eternalblade.fold.shielded"));
                }
            }
            return false;
        }
        if (!source.is(EternalBladeItem.DAMAGE_TYPE) && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            if (ringCooldown <= 0 && source.getEntity() != null) {
                ringCooldown = 10;
                level.playSound(null, getX(), getY() + 4.0, getZ(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.6F, 0.5F);
            }
            return false;
        }
        // Held at a tenth of its body, it says so, or it looks as if the Blade had stopped working.
        if (ringCooldown <= 0 && isAlive() && getBody() <= bodyFloor() + 0.5F && source.is(EternalBladeItem.DAMAGE_TYPE)
                && source.getEntity() instanceof ServerPlayer player) {
            ringCooldown = 40;
            player.sendOverlayMessage(Component.translatable("message.eternalblade.entropy.holds"));
        }
        // A Blade hit (an Arc Blade's too) earns its player a Core when it falls: noted before the hit, which may be the last.
        if (source.is(EternalBladeItem.DAMAGE_TYPE) && source.getEntity() instanceof ServerPlayer player
                && FoldArena.in(level) instanceof FoldArena arena) {
            arena.struck(this, player);
        }
        return super.hurtServer(level, source, damage);
    }

    /**
     * Its body holds at each tenth until the weapon due there has struck, so a team that hits hard can't rush it through
     * several at once, or fell it before the last. In the Fold it holds at half, too, until the crystals have lit again.
     */
    @Override
    protected float bodyFloor() {
        FoldArena arena = level() instanceof ServerLevel level ? FoldArena.in(level) : null;
        float weapon = majorsDone < EntropyWeapon.values().length ? weaponAt(majorsDone) : 0.0F;
        return arena == null ? weapon : Math.max(weapon, arena.bodyFloor(this));
    }

    /**
     * Its crystals go dark when it falls in the Fold. Brought down by a player's Blade there, it falls to the finishing
     * move ({@link Finisher}), and what its fall gives comes when the Blade goes into its chest.
     */
    @Override
    public void die(DamageSource source) {
        if (isRemoved() || dead || !(level() instanceof ServerLevel level)) {
            super.die(source);
            return;
        }
        dropGreat();
        FoldArena arena = FoldArena.in(level);
        boolean own = arena != null && arena.owns(this);
        if (own && source.getEntity() instanceof ServerPlayer player && player.level() == level && player.isAlive()) {
            startFinisher(level, arena, player);
        }
        super.die(source);
        if (own) arena.defeat(level, !finishing);
    }

    /** A hit on the hand: lands on Entropy, and if a player struck it while it holds someone, it lets go. */
    boolean hurtHand(ServerLevel level, DamageSource source, float damage) {
        if (held != null && source.getEntity() instanceof Player) {
            held = null;
            handPhase = RETURNING;
            level.playSound(null, handAt.x, handAt.y, handAt.z, SoundEvents.SHIELD_BREAK.value(), SoundSource.HOSTILE, 1.5F, 0.5F);
        }
        return hurtServer(level, source, damage);
    }

    @Override
    public boolean isMultipartEntity() {
        return true;
    }

    @Override
    public PartEntity<?>[] getParts() {
        return parts;
    }

    @Override
    public void setId(int id) {
        super.setId(id);
        if (hand != null) hand.setId(id + 1);
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean canUsePortal(boolean ignorePassenger) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distanceSqr) {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("majors", majorsDone);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        // A body saved before its weapons existed counts the ones it would have used as used.
        majorsDone = input.getIntOr("majors", majorsDue());
        bossEvent.setProgress(getBody() / getMaxBody());
        if (hasCustomName()) bossEvent.setName(getDisplayName());
    }

    @Override
    public void setCustomName(@Nullable Component name) {
        super.setCustomName(name);
        bossEvent.setName(getDisplayName());
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        bossEvent.removePlayer(player);
    }

    /** Keeps the hand's hitbox where the hand is drawn. */
    @Override
    public void aiStep() {
        super.aiStep();
        Vec3 at = isHandOut() ? position().add(getHandOffset()) : inWorld(HAND_REST.add(HAND_MIDDLE));
        hand.xo = hand.getX();
        hand.yo = hand.getY();
        hand.zo = hand.getZ();
        hand.setPos(at.x, at.y - hand.getBbHeight() / 2, at.z);
        if (level().isClientSide()) {
            // The first tick out, it starts from where it is: not from where it was the last time.
            Vec3 offset = getHandOffset();
            handOffsetO = handWasOut ? handOffsetNow : offset;
            handOffsetNow = offset;
            handWasOut = isHandOut();
            beamO = beamNow;
            beamNow = getBeamDirection();
        }
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        FoldArena arena = FoldArena.in(level);
        if (arena != null && arena.isStray(this)) {
            // Left over from before the arena was reset: the Fold holds one Entropy.
            discard();
            return;
        }
        entityData.set(DATA_SHIELDED, arena != null && arena.shields(this));
        if (ringCooldown > 0) ringCooldown--;
        if (breath > 0) breath--;
        for (int i = 0; i < ATTACKS; i++) {
            if (cooldowns[i] > 0) cooldowns[i]--;
        }
        if (stonesReform > 0 && --stonesReform == 0) {
            for (int i = 0; i < STONES; i++) {
                if ((getThrownStones() & 1 << i) == 0) continue;
                Vec3 at = inWorld(stoneOnModel(i, level.getGameTime()));
                level.sendParticles(RIFT, at.x, at.y, at.z, 8, 0.3, 0.3, 0.3, 0.0);
            }
            entityData.set(DATA_STONES, 0);
            playSound(SoundEvents.DEEPSLATE_PLACE, 2.0F, 0.5F);
        }
        // One whose strike never came (nothing left to fight) is off.
        if (great != null && (!great.struck() && getAttack() != MAJOR || !great.tick())) endGreat();
        if (majorRest > 0) majorRest--;
        if (isAlive() && getAttack() != MAJOR && great == null && majorRest <= 0 && majorsDone < majorsDue()) startMajor(level);
        bossEvent.setProgress(getBody() / getMaxBody());
        super.customServerAiStep(level);
    }

    /**
     * Three seconds coming apart, light pouring out of the cracks, before it's gone; or, felled by a player's Blade in
     * the Fold, the finishing move.
     */
    @Override
    protected void tickDeath() {
        deathTime++;
        if (finishing && level() instanceof ServerLevel level) {
            tickFinisher(level);
            return;
        }
        if (level() instanceof ServerLevel level) {
            if (deathTime == 1) {
                endAttack();
                level.playSound(null, getX(), getY() + getBbHeight(), getZ(), SoundEvents.WITHER_DEATH, SoundSource.HOSTILE, 4.0F, 0.6F);
            }
            AABB box = getBoundingBox();
            level.sendParticles(RIFT, getX(), getY() + box.getYsize() / 2, getZ(), 12, box.getXsize() / 2, box.getYsize() / 2, box.getZsize() / 2, 0.0);
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY() + box.getYsize() / 2, getZ(), 8, 1.0, 2.0, 1.0, 0.3);
            if (deathTime % 10 == 0) {
                level.sendParticles(ParticleTypes.EXPLOSION, getRandomX(1.0), getRandomY(), getRandomZ(1.0), 1, 0.0, 0.0, 0.0, 0.0);
                level.playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 2.0F, 0.6F);
            }
            if (deathTime >= 60 && !isRemoved()) {
                level.broadcastEntityEvent(this, (byte) 60);
                remove(Entity.RemovalReason.KILLED);
            }
        }
    }

    // --- The finishing move

    /** Fells it at once, whatever its body, as if {@code player}'s Blade had struck the last blow (/eternalblade fold finish). */
    public void fellBy(ServerPlayer player) {
        if (!(level() instanceof ServerLevel level) || !isAlive()) return;
        setHealth(0.0F);
        die(level.damageSources().source(EternalBladeItem.DAMAGE_TYPE, player));
    }

    /**
     * {@code player}'s Blade brought it down: it turns to face them, its constructs fall apart with it (and its thrown
     * stones and bolts), no one in the Fold comes to harm until the move is over, and every player there sees it.
     */
    private void startFinisher(ServerLevel level, FoldArena arena, ServerPlayer player) {
        endAttack();
        finishing = true;
        hero = player.getUUID();
        heroStart = player.position();
        fellAt = position();
        Vec3 toHero = new Vec3(player.getX() - getX(), 0.0, player.getZ() - getZ());
        fellYaw = toHero.lengthSqr() < 0.01 ? yBodyRot : Finisher.yawOf(toHero);
        setYRot(fellYaw);
        setXRot(0.0F);
        yBodyRot = yBodyRotO = yHeadRot = yHeadRotO = fellYaw;
        setDeltaMovement(Vec3.ZERO);
        arena.startFinisher(level.getGameTime() + Finisher.END);
        List<Entity> gone = new ArrayList<>();
        for (Entity e : level.getAllEntities()) {
            if (e != this && (e instanceof EntropyMonster || e instanceof EntropyStone || e instanceof EntropyBolt)) gone.add(e);
        }
        for (Entity e : gone) {
            if (e instanceof EntropyMonster monster) monster.crumble(level);
            else e.discard();
        }
        player.setNoGravity(true);
        player.resetFallDistance();
        FoldNet.FinishingMove move = new FoldNet.FinishingMove(getId(), player.getId(), heroStart, fellAt, fellYaw, level.getGameTime());
        for (ServerPlayer p : level.players()) PacketDistributor.sendToPlayer(p, move);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.TRIDENT_RIPTIDE_3, SoundSource.PLAYERS, 2.5F, 0.9F);
    }

    /** One tick of the finishing move: the hero carried along their leap, and the light and sound of each beat. */
    private void tickFinisher(ServerLevel level) {
        int t = deathTime;
        ServerPlayer player = hero == null ? null : level.getServer().getPlayerList().getPlayer(hero);
        if (player != null && player.level() != level) player = null;
        if (player != null && t <= Finisher.LANDED) {
            Vec3 at = Finisher.heroAt(heroStart, fellAt, fellYaw, t);
            player.teleportTo(level, at.x, at.y, at.z, Set.of(), fellYaw + 180.0F, Finisher.heroPitch(t), false);
            player.setDeltaMovement(Vec3.ZERO);
            player.resetFallDistance();
        }
        Vec3 chest = Finisher.chest(fellAt, fellYaw, t);
        if (t < Finisher.STRIKE && t % 3 == 0) {
            // It staggers, light leaking from its cracks.
            level.sendParticles(RIFT, getX(), getY() + getBbHeight() * 0.6, getZ(), 6, 1.2, 2.0, 1.2, 0.0);
        }
        if (t == Finisher.HANG) {
            level.playSound(null, chest.x, chest.y + 5.0, chest.z, SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 3.0F, 1.6F);
        }
        if (t == Finisher.STRIKE) {
            level.playSound(null, chest.x, chest.y, chest.z, SoundEvents.TRIDENT_THUNDER, SoundSource.PLAYERS, 4.0F, 0.8F);
            level.playSound(null, chest.x, chest.y, chest.z, SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 2.5F, 0.5F);
            level.playSound(null, getX(), getY() + getBbHeight(), getZ(), SoundEvents.WITHER_DEATH, SoundSource.HOSTILE, 4.0F, 0.6F);
            level.sendParticles(ParticleTypes.END_ROD, chest.x, chest.y, chest.z, 90, 0.3, 0.3, 0.3, 0.4);
            level.sendParticles(RIFT, chest.x, chest.y, chest.z, 60, 0.8, 0.8, 0.8, 0.0);
            level.sendParticles(ParticleTypes.EXPLOSION, chest.x, chest.y, chest.z, 3, 0.5, 0.5, 0.5, 0.0);
            // The stones circling it shatter.
            for (int i = 0; i < STONES; i++) {
                if ((getThrownStones() & 1 << i) != 0) continue;
                Vec3 stone = inWorld(stoneOnModel(i, level.getGameTime()));
                level.sendParticles(RIFT, stone.x, stone.y, stone.z, 10, 0.4, 0.4, 0.4, 0.0);
                level.sendParticles(ParticleTypes.WHITE_ASH, stone.x, stone.y, stone.z, 12, 0.4, 0.4, 0.4, 0.05);
            }
            level.playSound(null, getX(), getY() + 4.0, getZ(), SoundEvents.DEEPSLATE_BREAK, SoundSource.HOSTILE, 3.0F, 0.5F);
            reward(level);
        }
        if (t > Finisher.STRIKE && t < Finisher.FALL_END) {
            // Light pours out where the Blade went in.
            level.sendParticles(ParticleTypes.END_ROD, chest.x, chest.y, chest.z, 4, 0.2, 0.2, 0.2, 0.15);
        }
        if (t == Finisher.FALL_END) {
            // It hits the floor.
            Vec3 middle = Finisher.onBody(fellAt, fellYaw, 0.0, 4.0, t);
            level.playSound(null, middle.x, middle.y, middle.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 4.0F, 0.5F);
            level.playSound(null, middle.x, middle.y, middle.z, SoundEvents.MACE_SMASH_GROUND_HEAVY, SoundSource.HOSTILE, 3.0F, 0.6F);
            for (int i = 0; i <= 8; i++) {
                Vec3 p = Finisher.onBody(fellAt, fellYaw, 0.0, i, t);
                level.sendParticles(ParticleTypes.CLOUD, p.x, fellAt.y + 0.3, p.z, 8, 1.2, 0.2, 1.2, 0.08);
            }
            level.sendParticles(ParticleTypes.EXPLOSION, middle.x, middle.y, middle.z, 4, 2.0, 0.5, 2.0, 0.0);
        }
        if (t == Finisher.DISMOUNT && player != null) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 2.0F, 0.7F);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BREEZE_JUMP, SoundSource.PLAYERS, 1.5F, 1.0F);
        }
        if (t == Finisher.LANDED) freeHero(level);
        if (t >= Finisher.DISSOLVE && t < Finisher.GONE) {
            // It comes apart where it lies, light and ash rising from it.
            for (int i = 0; i < 6; i++) {
                Vec3 p = Finisher.onBody(fellAt, fellYaw, random.nextDouble() * 2.0 - 0.8, random.nextDouble() * 8.0, t);
                level.sendParticles(RIFT, p.x, p.y, p.z, 1, 0.4, 0.3, 0.4, 0.0);
                level.sendParticles(ParticleTypes.WHITE_ASH, p.x, p.y, p.z, 3, 0.5, 0.3, 0.5, 0.02);
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, p.x, p.y, p.z, 1, 0.3, 0.2, 0.3, 0.05);
            }
            if (t % 8 == 0) {
                Vec3 middle = Finisher.onBody(fellAt, fellYaw, 0.0, 4.0, t);
                level.playSound(null, middle.x, middle.y, middle.z, SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.HOSTILE, 2.0F, 0.5F + random.nextFloat() * 0.3F);
            }
        }
        if (t == Finisher.GONE) {
            Vec3 middle = Finisher.onBody(fellAt, fellYaw, 0.0, 4.0, t);
            level.playSound(null, middle.x, middle.y, middle.z, SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 4.0F, 0.5F);
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, middle.x, middle.y, middle.z, 120, 1.5, 0.6, 4.0, 0.2);
        }
        if (t >= Finisher.END && !isRemoved()) remove(Entity.RemovalReason.KILLED);
    }

    /** What its fall gives, once: when the Blade goes in, or if it's gone before that. */
    private void reward(ServerLevel level) {
        if (rewarded) return;
        rewarded = true;
        if (FoldArena.in(level) instanceof FoldArena arena && arena.owns(this)) arena.reward(level);
    }

    /** The hero falls as anyone does again, once they've landed. */
    private void freeHero(ServerLevel level) {
        ServerPlayer player = hero == null ? null : level.getServer().getPlayerList().getPlayer(hero);
        if (player != null) player.setNoGravity(false);
    }

    @Override
    public void remove(Entity.RemovalReason reason) {
        dropGreat();
        if (finishing && level() instanceof ServerLevel level) {
            if (reason.shouldDestroy()) reward(level);
            freeHero(level);
        }
        super.remove(reason);
    }

    // --- Sounds

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.WARDEN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.IRON_GOLEM_DAMAGE;
    }

    /** Its death cry comes from tickDeath: at once, or in a finishing move when the Blade goes in. */
    @Override
    protected @Nullable SoundEvent getDeathSound() {
        return null;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(SoundEvents.RAVAGER_STEP, 1.5F, 0.5F);
    }

    @Override
    protected float getSoundVolume() {
        return 3.0F;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.6F;
    }

    // --- The attacks

    private void startAttack(int attack, LivingEntity target) {
        foe = target;
        getNavigation().stop();
        entityData.set(DATA_ATTACK, attack);
        entityData.set(DATA_ATTACK_TICK, 0);
        switch (attack) {
            case SLAM -> playSound(SoundEvents.RAVAGER_ROAR, 3.0F, 0.5F);
            case BARRAGE -> playSound(SoundEvents.AMETHYST_BLOCK_RESONATE, 3.0F, 0.4F);
            case HAND -> {
                handAt = inWorld(HAND_REST.add(HAND_MIDDLE));
                handPhase = REACHING;
                held = null;
                playSound(SoundEvents.CHAIN_BREAK, 3.0F, 0.5F);
            }
            case PUNCH -> {
                handAt = inWorld(HAND_REST.add(HAND_MIDDLE));
                handPhase = REACHING;
                punched = campedTower();
                playSound(SoundEvents.RAVAGER_ROAR, 3.0F, 0.6F);
                playSound(SoundEvents.CHAIN_BREAK, 3.0F, 0.5F);
            }
            case BEAM -> {
                aimBeam(target, 360.0F, 360.0F);
                beamSweep = random.nextBoolean() ? 1.0F : -1.0F;
                playSound(SoundEvents.WARDEN_SONIC_CHARGE, 3.0F, 0.6F);
            }
            case CALL -> playSound(SoundEvents.WITHER_AMBIENT, 3.0F, 0.5F);
            case SHRUG -> playSound(SoundEvents.WARDEN_SONIC_CHARGE, 3.0F, 1.2F);
            default -> {
            }
        }
    }

    private void endAttack() {
        int attack = getAttack();
        if (attack == NONE) return;
        float tempo = tempo();
        cooldowns[attack] = switch (attack) {
            case SLAM -> Math.round(SLAM_COOLDOWN * tempo);
            case BARRAGE -> Math.round(BARRAGE_COOLDOWN * tempo);
            case HAND -> Math.round(HAND_COOLDOWN * tempo);
            case BEAM -> Math.round(BEAM_COOLDOWN * tempo);
            case SHRUG -> Math.round(SHRUG_COOLDOWN * tempo);
            case PUNCH -> Math.round(PUNCH_COOLDOWN * tempo);
            case CALL -> CALL_COOLDOWN[stage() - 1];
            default -> 0;
        };
        breath = Math.round(BREATH * tempo);
        held = null;
        foe = null;
        entityData.set(DATA_ATTACK, NONE);
        entityData.set(DATA_ATTACK_TICK, 0);
        entityData.set(DATA_HAND_OUT, false);
        entityData.set(DATA_BEAM_LENGTH, 0.0F);
        entityData.set(DATA_BEAM_RUN, 0.0F);
    }

    private void tickAttack(ServerLevel level) {
        int attack = getAttack();
        int tick = getAttackTick() + 1;
        entityData.set(DATA_ATTACK_TICK, tick);
        LivingEntity target = foe != null && foe.isAlive() ? foe : getTarget();
        switch (attack) {
            case SLAM -> {
                if (tick < SLAM_WINDUP && target != null) getLookControl().setLookAt(target, 10.0F, 10.0F);
                if (tick == SLAM_WINDUP) slam(level);
                if (tick >= SLAM_TIME) endAttack();
            }
            case BARRAGE -> {
                if (target != null) getLookControl().setLookAt(target, 30.0F, 30.0F);
                int thrown = tick - BARRAGE_WINDUP;
                if (thrown >= 0 && thrown % BARRAGE_GAP == 0 && thrown / BARRAGE_GAP < STONES) throwStone(level, thrown / BARRAGE_GAP, target);
                if (tick >= BARRAGE_TIME) {
                    stonesReform = STONES_REFORM;
                    endAttack();
                }
            }
            case HAND -> tickHand(level, tick, target);
            case PUNCH -> tickPunch(level, tick);
            case BEAM -> tickBeam(level, tick, target);
            case CALL -> {
                if (tick == CALL_WINDUP && target != null) call(level, target);
                if (tick >= CALL_TIME) endAttack();
            }
            case SHRUG -> {
                Vec3 c = position().add(0.0, SHRUG_HEIGHT, 0.0);
                if (tick < SHRUG_WINDUP) level.sendParticles(RIFT, c.x, c.y, c.z, 6, 2.0, 2.0, 2.0, 0.0);
                if (tick == SHRUG_WINDUP) shrug(level, c);
                if (tick >= SHRUG_TIME) endAttack();
            }
            case MAJOR -> {
                EntropyWeapon weapon = getWeapon();
                if (tick < MAJOR_WARNING) {
                    if (target != null) getLookControl().setLookAt(target, 10.0F, 10.0F);
                    Vec3 chest = inWorld(CHEST);
                    if (tick % 2 == 0) level.sendParticles(weapon.dust(), chest.x, chest.y, chest.z, 10, 3.0, 3.0, 3.0, 0.0);
                }
                if (tick == MAJOR_WARNING) unleash(level, weapon);
                if (tick >= MAJOR_TIME) endAttack();
            }
            default -> endAttack();
        }
    }

    /** The great arm comes down ahead of it: everything near where it lands is hurt and thrown. */
    private void slam(ServerLevel level) {
        float yaw = yBodyRot * Mth.DEG_TO_RAD;
        Vec3 at = new Vec3(getX() - Mth.sin(yaw) * SLAM_AHEAD, getY(), getZ() + Mth.cos(yaw) * SLAM_AHEAD);
        AABB area = new AABB(at.x - SLAM_RADIUS, at.y - 1.0, at.z - SLAM_RADIUS, at.x + SLAM_RADIUS, at.y + 4.0, at.z + SLAM_RADIUS);
        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, area, e -> e.isAlive() && !(e instanceof EntropyMonster))) {
            double dx = victim.getX() - at.x, dz = victim.getZ() - at.z;
            if (dx * dx + dz * dz > SLAM_RADIUS * SLAM_RADIUS) continue;
            if (victim.hurtServer(level, damageSources().mobAttack(this), SLAM_DAMAGE)) {
                EternalShield.thrown(victim);
                victim.knockback(1.6, -dx, -dz);
                victim.setDeltaMovement(victim.getDeltaMovement().add(0.0, 0.7, 0.0));
                victim.hurtMarked = true;
            }
        }
        BlockState ground = level.getBlockState(BlockPos.containing(at.x, at.y - 0.5, at.z));
        if (!ground.isAir()) {
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), at.x, at.y + 0.2, at.z, 120, SLAM_RADIUS / 2, 0.2, SLAM_RADIUS / 2, 0.3);
        }
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, at.x, at.y + 0.5, at.z, 1, 0.0, 0.0, 0.0, 0.0);
        level.sendParticles(RIFT, at.x, at.y + 0.3, at.z, 60, SLAM_RADIUS / 2, 0.3, SLAM_RADIUS / 2, 0.0);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 3.0F, 0.5F);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 2.0F, 0.4F);
    }

    /** The shrug: a burst from its body that hurts and throws off everything within reach of it. */
    private void shrug(ServerLevel level, Vec3 c) {
        AABB area = new AABB(c, c).inflate(SHRUG_RADIUS);
        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, area, e -> e.isAlive() && !(e instanceof EntropyMonster))) {
            Vec3 away = victim.getBoundingBox().getCenter().subtract(c);
            if (away.length() > SHRUG_RADIUS) continue;
            if (victim.hurtServer(level, damageSources().mobAttack(this), SHRUG_DAMAGE)) {
                Vec3 push = away.lengthSqr() < 1.0E-4 ? new Vec3(0.0, 1.0, 0.0) : away.normalize();
                EternalShield.thrown(victim);
                victim.setDeltaMovement(push.scale(2.4).add(0.0, 0.5, 0.0));
                victim.hurtMarked = true;
            }
        }
        level.sendParticles(ParticleTypes.SONIC_BOOM, c.x, c.y, c.z, 1, 0.0, 0.0, 0.0, 0.0);
        level.sendParticles(RIFT, c.x, c.y, c.z, 80, 4.0, 3.0, 4.0, 0.0);
        level.playSound(null, c.x, c.y, c.z, SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 3.0F, 0.6F);
    }

    /** Someone at its body, off the ground, close enough to shrug off. */
    private boolean hugging(Player player) {
        if (!player.isAlive() || player.isSpectator() || player.isCreative() || player.getY() < getY() + 2.5) return false;
        return player.getBoundingBox().getCenter().distanceTo(position().add(0.0, SHRUG_HEIGHT, 0.0)) < SHRUG_RADIUS - 1.0;
    }

    /** Its weapon's danger is over, or cut short: everyone can fly again. */
    private void dropGreat() {
        if (great != null) great.end();
        great = null;
    }

    /** As {@link #dropGreat}, with a rest before the next, so everyone has a while to fly. */
    private void endGreat() {
        dropGreat();
        majorRest = MAJOR_REST + MAJOR_REST_MORE * Mth.clamp(prey().size() - 1, 0, 3);
    }

    /**
     * Stops what it's doing and names its next weapon on everyone's screen; it strikes {@link #MAJOR_WARNING} ticks later.
     * No one flies from here on until it has passed.
     */
    private void startMajor(ServerLevel level) {
        endAttack();
        getNavigation().stop();
        EntropyWeapon weapon = EntropyWeapon.values()[majorsDone];
        entityData.set(DATA_WEAPON, weapon.ordinal());
        entityData.set(DATA_ATTACK, MAJOR);
        entityData.set(DATA_ATTACK_TICK, 0);
        for (ServerPlayer player : level.getPlayers(p -> p.distanceToSqr(this) < WATCH_RANGE * WATCH_RANGE)) {
            weapon.warn(player, MAJOR_WARNING);
        }
        great = new GreatAttack(level, this, weapon, MAJOR_WARNING);
        level.playSound(null, getX(), getY() + 4.0, getZ(), SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.HOSTILE, 4.0F, 0.5F);
    }

    /**
     * Turns {@code weapon} on every player in the fight, and on the mobs near it (John's call: sheep drown in the Flood,
     * cows burn in the Inferno, pets and villagers too), the nearest {@link #MOBS_STRUCK}; never on its own creatures,
     * nor on Ada.
     */
    private void unleash(ServerLevel level, EntropyWeapon weapon) {
        majorsDone++;
        if (great != null) great.strike();
        Vec3 chest = inWorld(CHEST);
        level.sendParticles(weapon.dust(), chest.x, chest.y, chest.z, 200, 8.0, 5.0, 8.0, 0.0);
        if (weapon == EntropyWeapon.SHOCKWAVE) {
            level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY() + 0.5, getZ(), 3, 3.0, 0.2, 3.0, 0.0);
        }
        level.playSound(null, getX(), getY() + 4.0, getZ(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 4.0F, 0.6F);
        for (ServerPlayer player : level.getPlayers(p -> p.isAlive() && !p.isSpectator() && !p.isCreative()
                && p.distanceToSqr(this) < FIGHT_RANGE * FIGHT_RANGE)) {
            weapon.strike(level, this, player);
        }
        List<Mob> mobs = level.getEntitiesOfClass(Mob.class, getBoundingBox().inflate(FIGHT_RANGE), mob -> mob.isAlive()
                && !(mob instanceof EntropyMonster) && !(mob instanceof Ada) && mob.distanceToSqr(this) < FIGHT_RANGE * FIGHT_RANGE);
        mobs.sort(Comparator.comparingDouble(mob -> mob.distanceToSqr(this)));
        for (Mob mob : mobs.subList(0, Math.min(MOBS_STRUCK, mobs.size()))) weapon.strike(level, this, mob);
        // Its cloud hangs over the fight while what it does lasts: each player's game draws it round them.
        FoldNet.Cloud cloud = new FoldNet.Cloud(weapon.ordinal(), weapon.cloudTime());
        for (ServerPlayer player : level.getPlayers(p -> p.distanceToSqr(this) < WATCH_RANGE * WATCH_RANGE)) {
            PacketDistributor.sendToPlayer(player, cloud);
        }
    }

    /** Throws stone {@code i}: the even ones at its target, the odd ones at whoever else is near, if anyone. */
    private void throwStone(ServerLevel level, int i, @Nullable LivingEntity target) {
        LivingEntity aim = target;
        if (i % 2 == 1) {
            List<Player> others = level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(FIGHT_RANGE),
                    p -> p != target && p.isAlive() && !p.isSpectator() && !p.isCreative());
            if (!others.isEmpty()) aim = others.get(random.nextInt(others.size()));
        }
        Vec3 from = inWorld(stoneOnModel(i, level.getGameTime()));
        level.addFreshEntity(new EntropyStone(level, this, from, aim));
        entityData.set(DATA_STONES, getThrownStones() | 1 << i);
        level.playSound(null, from.x, from.y, from.z, SoundEvents.BREEZE_SHOOT, SoundSource.HOSTILE, 2.0F, 0.5F);
    }

    /** The hand: out to its target, back dragging whoever it caught (then a slam), or back empty. */
    private void tickHand(ServerLevel level, int tick, @Nullable LivingEntity target) {
        Vec3 rest = inWorld(HAND_REST.add(HAND_MIDDLE));
        if (tick < HAND_WINDUP) {
            if (target != null) getLookControl().setLookAt(target, 30.0F, 30.0F);
            return;
        }
        entityData.set(DATA_HAND_OUT, true);
        switch (handPhase) {
            case REACHING -> {
                if (target == null || tick - HAND_WINDUP > HAND_REACH || handAt.distanceTo(position()) > HAND_RANGE) {
                    handPhase = RETURNING;
                    break;
                }
                getLookControl().setLookAt(target, 30.0F, 30.0F);
                Vec3 to = target.getBoundingBox().getCenter();
                handAt = step(handAt, to, HAND_SPEED);
                if (handAt.distanceTo(to) < HAND_GRAB) {
                    if (target.hurtServer(level, damageSources().mobAttack(this), HAND_DAMAGE)) {
                        held = target;
                        handPhase = DRAGGING;
                        level.playSound(null, to.x, to.y, to.z, SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.5F, 0.6F);
                    } else {
                        handPhase = RETURNING;
                    }
                }
            }
            case DRAGGING -> {
                LivingEntity caught = held;
                if (caught == null || !caught.isAlive()) {
                    handPhase = RETURNING;
                    break;
                }
                handAt = step(handAt, rest, HAND_DRAG_SPEED);
                Vec3 pull = handAt.subtract(caught.getBoundingBox().getCenter()).scale(0.5);
                if (pull.length() > 1.6) pull = pull.normalize().scale(1.6);
                EternalShield.thrown(caught);
                caught.setDeltaMovement(pull);
                caught.hurtMarked = true;
                caught.resetFallDistance();
                if (handAt.distanceTo(rest) < 1.0) {
                    // Let go right in front of the great arm, and bring it down.
                    endAttack();
                    cooldowns[SLAM] = 0;
                    breath = 0;
                    return;
                }
            }
            default -> {
                handAt = step(handAt, rest, HAND_SPEED);
                if (handAt.distanceTo(rest) < 1.0) {
                    endAttack();
                    return;
                }
            }
        }
        if (tick > 200) {
            endAttack();
            return;
        }
        showHand();
    }

    /** Tells clients where the hand is. */
    private void showHand() {
        Vec3 offset = handAt.subtract(position());
        entityData.set(DATA_HAND, new Vector3f((float) offset.x, (float) offset.y, (float) offset.z));
    }

    /** The tower in its arena that a player has camped on top of; -1 if there's none, or it's not in its arena. */
    private int campedTower() {
        return level() instanceof ServerLevel level && FoldArena.in(level) instanceof FoldArena arena && arena.owns(this)
                ? arena.campedTower(level) : -1;
    }

    /** The tower punch: the hand flies out to the tower as a fist, strikes it just under its top, and comes back. */
    private void tickPunch(ServerLevel level, int tick) {
        FoldArena arena = FoldArena.in(level);
        if (arena == null || punched < 0 || tick > 200) {
            endAttack();
            return;
        }
        Vec3 top = FoldArena.towerTop(punched);
        getLookControl().setLookAt(top.x, top.y, top.z, 30.0F, 30.0F);
        if (tick < HAND_WINDUP) return;
        entityData.set(DATA_HAND_OUT, true);
        if (handPhase == REACHING) {
            Vec3 near = position().subtract(top).multiply(1.0, 0.0, 1.0);
            near = near.lengthSqr() < 1.0E-4 ? new Vec3(1.0, 0.0, 0.0) : near.normalize();
            Vec3 to = top.add(near.scale(PUNCH_OUT)).subtract(0.0, PUNCH_UNDER, 0.0);
            handAt = step(handAt, to, PUNCH_SPEED);
            if (handAt.distanceTo(to) < 0.1) {
                shakeOff(level, arena, to, top);
                handPhase = RETURNING;
            }
        } else {
            Vec3 rest = inWorld(HAND_REST.add(HAND_MIDDLE));
            handAt = step(handAt, rest, PUNCH_SPEED);
            if (handAt.distanceTo(rest) < 1.0) {
                endAttack();
                return;
            }
        }
        showHand();
    }

    /**
     * The fist strikes the tower at {@code at}: it shakes, and everyone on its {@code top} is hurt and thrown off it, out
     * from its middle. They can't fly for a moment, or they'd be straight back up; the fall doesn't hurt them.
     */
    private void shakeOff(ServerLevel level, FoldArena arena, Vec3 at, Vec3 top) {
        arena.shakeTower(level, punched);
        for (ServerPlayer player : arena.onTower(level, punched)) {
            player.hurtServer(level, damageSources().mobAttack(this), PUNCH_DAMAGE);
            if (!player.isAlive()) continue;
            Vec3 out = player.position().subtract(top).multiply(1.0, 0.0, 1.0);
            // Right in the middle, they go the way the fist was going.
            if (out.lengthSqr() < 0.04) out = top.subtract(at).multiply(1.0, 0.0, 1.0);
            player.addEffect(new MobEffectInstance(ModEffects.GROUNDED, PUNCH_HOLD, 0, true, false, true), this);
            Grounding.cushion(player, PUNCH_HOLD + 100);
            EternalShield.thrown(player);
            // Up more than a block at once, or the battlements round the top would hold some of them.
            player.setDeltaMovement(out.normalize().scale(1.2).add(0.0, 1.05, 0.0));
            player.hurtMarked = true;
            player.sendOverlayMessage(Component.translatable("message.eternalblade.entropy.shaken_off"));
        }
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, true, true, at.x, at.y, at.z, 1, 0.0, 0.0, 0.0, 0.0);
        level.sendParticles(RIFT, true, true, at.x, at.y, at.z, 60, 1.5, 1.5, 1.5, 0.0);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 5.0F, 0.5F);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.MACE_SMASH_GROUND_HEAVY, SoundSource.HOSTILE, 5.0F, 0.5F);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.DEEPSLATE_BREAK, SoundSource.HOSTILE, 4.0F, 0.5F);
    }

    private static Vec3 step(Vec3 from, Vec3 to, double speed) {
        Vec3 d = to.subtract(from);
        return d.length() <= speed ? to : from.add(d.normalize().scale(speed));
    }

    /** Points the middle of the beam's sweep at {@code target}, turning at most this many degrees round, and up or down. */
    private void aimBeam(LivingEntity target, float yawRate, float pitchRate) {
        Vec3 d = target.getBoundingBox().getCenter().subtract(inWorld(CHEST));
        float yaw = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90.0F;
        beamYaw += Mth.clamp(Mth.wrapDegrees(yaw - beamYaw), -yawRate, yawRate);
        float pitch = (float) -(Mth.atan2(d.y, d.horizontalDistance()) * Mth.RAD_TO_DEG);
        beamPitch += Mth.clamp(pitch - beamPitch, -pitchRate, pitchRate);
    }

    /** The beam: light gathers in its chest, then sweeps across its target and back, stopped only by blocks. */
    private void tickBeam(ServerLevel level, int tick, @Nullable LivingEntity target) {
        Vec3 chest = inWorld(CHEST);
        if (tick < BEAM_WINDUP) {
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, chest.x, chest.y, chest.z, 6, 1.5, 1.5, 1.5, 0.0);
            if (tick < BEAM_WINDUP - BEAM_SIGHT) {
                if (target != null) {
                    aimBeam(target, 360.0F, 360.0F);
                    getLookControl().setLookAt(target, 30.0F, 30.0F);
                }
                return;
            }
            // Turns to where the sweep starts, and a thin line of light shows the way it will come.
            float start = beamYaw - beamSweep * BEAM_ARC / 2.0F;
            face(Mth.approachDegrees(yBodyRot, start, 10.0F));
            beamWas = start;
            shine(trace(level, inWorld(CHEST), beamPitch, start));
            return;
        }
        if (tick >= BEAM_TIME) {
            endAttack();
            return;
        }
        if (tick == BEAM_WINDUP) playSound(SoundEvents.BEACON_ACTIVATE, 3.0F, 0.5F);
        if (target != null) aimBeam(target, BEAM_YAW_RATE, BEAM_PITCH_RATE);
        // Over, from one end of the sweep to the other, and back.
        float swept = (tick - BEAM_WINDUP) / (float) BEAM_SWEEP;
        float yaw = beamYaw + beamSweep * ((swept > 1.0F ? 2.0F - swept : swept) - 0.5F) * BEAM_ARC;
        face(yaw);
        chest = inWorld(CHEST);
        Ray[] rays = new Ray[BEAM_TRACES];
        AABB area = new AABB(chest, chest);
        for (int i = 0; i < BEAM_TRACES; i++) {
            rays[i] = trace(level, chest, beamPitch, Mth.rotLerp((i + 1) / (float) BEAM_TRACES, beamWas, yaw));
            area = area.minmax(new AABB(chest, rays[i].end())).minmax(new AABB(rays[i].end(), rays[i].last()));
        }
        beamWas = yaw;
        Ray ray = rays[BEAM_TRACES - 1];
        shine(ray);
        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, area.inflate(BEAM_REACH + 1.0),
                e -> e.isAlive() && !(e instanceof EntropyMonster))) {
            Vec3 c = victim.getBoundingBox().getCenter();
            for (Ray r : rays) {
                if (r.distanceTo(c) > BEAM_REACH + victim.getBbWidth() / 2) continue;
                victim.hurtServer(level, damageSources().mobAttack(this), BEAM_DAMAGE);
                break;
            }
        }
        if (ray.stopped()) {
            Vec3 last = ray.last();
            level.sendParticles(RIFT, last.x, last.y, last.z, 4, 0.3, 0.3, 0.3, 0.0);
            if (tick % 3 == 0) level.sendParticles(ParticleTypes.LARGE_SMOKE, last.x, last.y, last.z, 1, 0.2, 0.2, 0.2, 0.0);
        }
        if (ray.runs()) level.sendParticles(RIFT, ray.end().x, ray.end().y + 0.2, ray.end().z, 4, 0.4, 0.2, 0.4, 0.0);
        if (tick % 10 == 0) playSound(SoundEvents.BEACON_AMBIENT, 3.0F, 0.5F);
    }

    /**
     * Where the beam goes: from its chest to the first block in its way; and if that's the floor, on along it (from just
     * over it) to the next, so it crosses the arena at someone on the ground too.
     */
    private record Ray(Vec3 chest, Vec3 end, Vec3 last, boolean runs, boolean stopped) {
        double distanceTo(Vec3 point) {
            double first = fromLine(point, chest, end);
            return runs ? Math.min(first, fromLine(point, end.add(0.0, BEAM_RUN_HEIGHT, 0.0), last)) : first;
        }

        private static double fromLine(Vec3 point, Vec3 a, Vec3 b) {
            Vec3 line = b.subtract(a);
            double along = line.lengthSqr() < 1.0E-6 ? 0.0 : Mth.clamp(point.subtract(a).dot(line) / line.lengthSqr(), 0.0, 1.0);
            return point.distanceTo(a.add(line.scale(along)));
        }
    }

    private Ray trace(ServerLevel level, Vec3 chest, float pitch, float yaw) {
        Vec3 dir = Vec3.directionFromRotation(pitch, yaw);
        BlockHitResult hit = level.clip(new ClipContext(chest, chest.add(dir.scale(BEAM_RANGE)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        Vec3 end = hit.getLocation();
        if (hit.getType() == HitResult.Type.MISS || hit.getDirection() != Direction.UP) {
            return new Ray(chest, end, end, false, hit.getType() != HitResult.Type.MISS);
        }
        Vec3 from = end.add(0.0, BEAM_RUN_HEIGHT, 0.0);
        Vec3 on = Vec3.directionFromRotation(0.0F, yaw).scale(BEAM_RANGE - end.distanceTo(chest));
        BlockHitResult run = level.clip(new ClipContext(from, from.add(on), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        return new Ray(chest, end, run.getLocation(), true, run.getType() != HitResult.Type.MISS);
    }

    /** Shows clients the beam, for them to draw. */
    private void shine(Ray ray) {
        Vec3 dir = ray.end().subtract(ray.chest()).normalize();
        entityData.set(DATA_BEAM, new Vector3f((float) dir.x, (float) dir.y, (float) dir.z));
        entityData.set(DATA_BEAM_LENGTH, (float) ray.end().distanceTo(ray.chest()));
        entityData.set(DATA_BEAM_RUN, ray.runs() ? (float) ray.last().distanceTo(ray.end().add(0.0, BEAM_RUN_HEIGHT, 0.0)) : 0.0F);
    }

    private void face(float yaw) {
        setYRot(yaw);
        yBodyRot = yaw;
        yHeadRot = yaw;
    }

    /**
     * The most Resonators near it at once: against a team one for each player and one more, two in its last third; against
     * one player alone, one, and two in its last third.
     */
    private int mostResonators() {
        int players = prey().size();
        return players < 2 ? RESONATORS[stage() - 1] : Math.min(TEAM_RESONATORS, players) + TEAM_MORE[stage() - 1];
    }

    /** Its constructs near it, alive. */
    private List<EntropyMonster> constructsNear(ServerLevel level) {
        return level.getEntitiesOfClass(EntropyMonster.class, getBoundingBox().inflate(64.0), e -> e != this && e.isAlive());
    }

    /** Whether it's short of constructs to call. */
    private boolean shortOfConstructs(ServerLevel level) {
        List<EntropyMonster> near = constructsNear(level);
        int resonators = (int) near.stream().filter(Resonator.class::isInstance).count();
        return resonators < mostResonators() || near.size() - resonators < MOST_OTHERS[stage() - 1];
    }

    /**
     * Calls its constructs through rifts, more as it breaks, shared out among the players fighting it: first Resonators in
     * the air, for the players none is after yet, then the others, on the ground. For a player flying high those are
     * Blazes, since the rest can't reach them.
     */
    private void call(ServerLevel level, LivingEntity target) {
        List<EntropyMonster> near = constructsNear(level);
        List<Entity> hunted = new ArrayList<>();
        for (EntropyMonster construct : near) {
            if (construct instanceof Resonator && construct.getTarget() != null) hunted.add(construct.getTarget());
        }
        int flying = (int) near.stream().filter(Resonator.class::isInstance).count();
        List<LivingEntity> victims = new ArrayList<>(prey());
        victims.remove(target);
        Collections.shuffle(victims, new Random(random.nextLong()));
        victims.addFirst(target);
        victims.sort(Comparator.comparingInt(victim -> Collections.frequency(hunted, victim)));
        List<EntityType<? extends EntropyMonster>> walkers = List.of(ModEntities.ENTROPY_ZOMBIE.get(), ModEntities.ENTROPY_SKELETON.get(),
                ModEntities.ENTROPY_BLAZE.get());
        int resonators = Math.max(0, mostResonators() - flying);
        int others = Mth.clamp(MOST_OTHERS[stage() - 1] - (near.size() - flying), 0, CALL_OTHERS[stage() - 1]);
        for (int i = 0; i < resonators + others; i++) {
            LivingEntity victim = victims.get(i % victims.size());
            boolean aloft = Grounding.heightOver(level, victim, 8.0) > 4.0;
            EntityType<? extends EntropyMonster> type = i < resonators ? ModEntities.RESONATOR.get()
                    : aloft ? ModEntities.ENTROPY_BLAZE.get() : walkers.get(random.nextInt(walkers.size()));
            boolean flier = aloft || type == ModEntities.RESONATOR.get();
            BlockPos at = riftFor(level, victim, flier);
            if (at == null) continue;
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, at.getX() + 0.5, at.getY() + 1.0, at.getZ() + 0.5, 60, 0.4, 1.0, 0.4, 0.3);
            level.sendParticles(RIFT, at.getX() + 0.5, at.getY() + 1.0, at.getZ() + 0.5, 30, 0.3, 1.0, 0.3, 0.0);
            level.playSound(null, at, SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 2.0F, 0.5F);
            EntropyMonster construct = type.spawn(level, at, EntitySpawnReason.MOB_SUMMONED);
            if (construct != null) construct.setTarget(victim);
        }
    }

    /** A spot six to twelve blocks from the target: open air a few blocks up for a flier, open ground for the rest. */
    private @Nullable BlockPos riftFor(ServerLevel level, LivingEntity target, boolean flier) {
        for (int attempt = 0; attempt < 10; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2.0, r = 6.0 + random.nextDouble() * 6.0;
            BlockPos column = BlockPos.containing(target.getX() + Math.cos(angle) * r, target.getY(), target.getZ() + Math.sin(angle) * r);
            if (flier) {
                BlockPos at = column.above(3 + random.nextInt(4));
                if (level.isEmptyBlock(at) && level.isEmptyBlock(at.above()) && level.isEmptyBlock(at.above(2))) return at;
                continue;
            }
            for (BlockPos at = column.above(6); at.getY() > column.getY() - 16; at = at.below()) {
                if (level.isEmptyBlock(at) && level.isEmptyBlock(at.above())
                        && level.getBlockState(at.below()).isFaceSturdy(level, at.below(), Direction.UP)) {
                    return at;
                }
            }
        }
        return null;
    }

    /** Walks to its target and picks its attacks, one at a time with a breath between. */
    private class FightGoal extends Goal {
        private int repath;

        FightGoal() {
            setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = getTarget();
            return getAttack() != NONE || target != null && target.isAlive() && canAttack(target);
        }

        @Override
        public void stop() {
            endAttack();
            getNavigation().stop();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            ServerLevel level = getServerLevel(Entropy.this);
            if (getAttack() != NONE) {
                tickAttack(level);
                // No breath left means it has just dragged someone in for the slam: they stay its target.
                if (getAttack() == NONE && breath > 0) turnToAnother();
                return;
            }
            LivingEntity target = getTarget();
            if (target == null) return;
            getLookControl().setLookAt(target, 30.0F, 30.0F);
            int attack = breath > 0 ? NONE : choose(level, target);
            if (attack != NONE) {
                startAttack(attack, target);
            } else if (--repath <= 0) {
                repath = 10;
                getNavigation().moveTo(target, 1.0);
            }
        }

        private int choose(ServerLevel level, LivingEntity target) {
            double distance = distanceTo(target);
            boolean seen = getSensing().hasLineOfSight(target);
            // Someone at its body, off the ground: it shrugs them off.
            if (cooldowns[SHRUG] <= 0 && !level.getEntitiesOfClass(Player.class,
                    new AABB(position(), position()).inflate(SHRUG_RADIUS).move(0.0, SHRUG_HEIGHT, 0.0), Entropy.this::hugging).isEmpty()) {
                return SHRUG;
            }
            if (cooldowns[PUNCH] <= 0 && campedTower() >= 0) return PUNCH;
            if (cooldowns[CALL] <= 0 && shortOfConstructs(level)) return CALL;
            double dx = target.getX() - getX(), dz = target.getZ() - getZ(), dy = target.getY() - getY();
            double reach = SLAM_AHEAD + SLAM_RADIUS - 0.5;
            if (cooldowns[SLAM] <= 0 && dx * dx + dz * dz < reach * reach && dy > -3.0 && dy < 6.0) {
                getNavigation().stop();
                return SLAM;
            }
            List<Integer> ready = new ArrayList<>();
            if (seen && cooldowns[BARRAGE] <= 0 && getThrownStones() == 0 && distance > 6.0) ready.add(BARRAGE);
            if (seen && cooldowns[HAND] <= 0 && distance > 5.0 && distance < HAND_RANGE) ready.add(HAND);
            if (seen && cooldowns[BEAM] <= 0 && distance > 8.0 && distance < BEAM_RANGE) ready.add(BEAM);
            return ready.isEmpty() ? NONE : ready.get(random.nextInt(ready.size()));
        }
    }
}
