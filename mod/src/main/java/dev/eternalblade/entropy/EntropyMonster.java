package dev.eternalblade.entropy;

import dev.eternalblade.breach.BreachStabilizerBlockEntity;
import dev.eternalblade.item.EternalBladeItem;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/**
 * A creature Entropy made: the stone-split Entropy Zombie, Skeleton and Blaze, the flying Resonator, and Entropy's own
 * body. They're allies: their bolts and arcs pass through one another, and none of them turns on another.
 *
 * <p>They're built to stand up to the Eternal Blade, which kills anything else in one hit: each has a <b>body</b> of
 * tens of thousands of points (a million, for Entropy). Damage, after its armor, comes off the body, and its health
 * follows it. Its max health is its body ({@link #BODY} in each), so its health is the body itself, as Jade and the like
 * show it: vanilla stops max health at 1,024, but AttributeFix, in the pack, lifts that to 1,000,000. Without it, its
 * health shows the share of the body that's left, of whatever max health it has. Stone doesn't mend: nothing heals
 * them.
 *
 * <p>Only the Blade really harms them. Any other hit lands, so it knocks them back and draws them, but does at most
 * {@link #OTHER_HIT}: nothing else can kill a whole one, however hard it hits (MFFS's Exterminating Module shocks for
 * over two billion). Damage that bypasses invulnerability ({@code /kill}) is let through whole.
 *
 * <p>At a Breach ({@link BreachStabilizerBlockEntity}), only a sliver of each gets through the crack: its body is
 * {@link #breachBody()} ({@code BREACH_BODY} in each), a few hits at {@link #OTHER_HIT}, so players can break them
 * before they have the Blade. Their hits are as hard as ever. The ones that came through go for the Stabilizer instead
 * of players: they won't take a player as a target unless that player hits them, and then only for {@link #PROVOKED}
 * ticks. Resonators hunt players there as everywhere. When the Breach closes, they crumble.
 */
public abstract class EntropyMonster extends Monster {
    /** The most any hit but the Blade's does. */
    public static final float OTHER_HIT = 20.0F;
    /** How long a construct at a Breach goes after the player who hit it, in ticks, before it goes back for the Stabilizer. */
    public static final int PROVOKED = 200;
    private static final DustParticleOptions DUST = new DustParticleOptions(0xA664EC, 1.6F);
    /** Its whole body, as it is in the Fold. */
    private final float fullBody;
    /** Its body when unhurt: the whole of it, or at a Breach, the sliver that came through. */
    private float maxBody;
    private float body;
    /** The Breach Stabilizer it came through for, and which opening of it; null outside a Breach. */
    private @Nullable BlockPos breach;
    private long breachId;
    /** Game time until which it goes after the player who last hit it, at a Breach. */
    private long provokedUntil;

    protected EntropyMonster(EntityType<? extends EntropyMonster> type, Level level, float maxBody) {
        super(type, level);
        this.fullBody = maxBody;
        this.maxBody = maxBody;
        this.body = maxBody;
    }

    @Override
    protected boolean considersEntityAsAlly(Entity other) {
        return other instanceof EntropyMonster || super.considersEntityAsAlly(other);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        if (!source.is(EternalBladeItem.DAMAGE_TYPE) && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            damage = Math.min(damage, OTHER_HIT);
        }
        // At a Breach, a player's hit turns it on them for a while; it's set before the hit, so the hurt goal can take them.
        if (breach != null && source.getEntity() instanceof Player player && !player.isCreative() && !player.isSpectator()) {
            provokedUntil = level.getGameTime() + PROVOKED;
        }
        return super.hurtServer(level, source, damage);
    }

    // --- At a Breach

    /** It came through the Breach the Stabilizer at {@code stabilizer} opened, its opening {@code id}: it's only a sliver of itself. */
    public void joinBreach(BlockPos stabilizer, long id) {
        this.breach = stabilizer.immutable();
        this.breachId = id;
        setPersistenceRequired();
        setMaxBody(breachBody());
        setBody(maxBody);
    }

    /** Its body when it comes through a Breach: the crack lets only a sliver through. The whole of it, unless a kind says less. */
    protected float breachBody() {
        return fullBody;
    }

    /** Its body when unhurt, and its max health with it (see the class notes). */
    private void setMaxBody(float value) {
        maxBody = value;
        AttributeInstance maxHealth = getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null) maxHealth.setBaseValue(maxBody);
    }

    /** Gives it a bigger body, unhurt as much as it was: the same share of it is left. It never shrinks. */
    protected void growBody(float whole) {
        if (whole <= maxBody) return;
        float share = body / maxBody;
        setMaxBody(whole);
        setBody(whole * share);
    }

    public @Nullable BlockPos breach() {
        return breach;
    }

    public long breachId() {
        return breachId;
    }

    /** Whether it hunts players even at a Breach, as Resonators do. */
    protected boolean huntsAtBreach() {
        return false;
    }

    /** Whether it's at a Breach and going for the Stabilizer: not a hunter, and not after a player who hit it. */
    public boolean goesForStabilizer() {
        return breach != null && !huntsAtBreach() && level().getGameTime() >= provokedUntil;
    }

    /** At a Breach, a player is a target only for a hunter, or for one that player has just hit. */
    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target instanceof Player && goesForStabilizer()) return;
        super.setTarget(target);
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (breach == null || tickCount % 20 != 0) return;
        if (!BreachStabilizerBlockEntity.holds(level, breach, breachId)) {
            crumble(level);
            return;
        }
        if (getTarget() instanceof Player && goesForStabilizer()) super.setTarget(null);
    }

    /** Falls to dust: the Breach it came through for has closed. */
    public void crumble(ServerLevel level) {
        double y = getY() + getBbHeight() / 2;
        level.sendParticles(DUST, getX(), y, getZ(), 30, getBbWidth() / 2, getBbHeight() / 3, getBbWidth() / 2, 0.0);
        level.sendParticles(ParticleTypes.WHITE_ASH, getX(), y, getZ(), 40, getBbWidth() / 2, getBbHeight() / 3, getBbWidth() / 2, 0.02);
        level.playSound(null, getX(), y, getZ(), SoundEvents.SAND_BREAK, SoundSource.HOSTILE, 1.5F, 0.6F);
        discard();
    }

    /** For walkers at a Breach: make for the Stabilizer while no one they're after is in the way. */
    protected static final class BreachGoal extends Goal {
        private final EntropyMonster mob;
        private int recalc;

        public BreachGoal(EntropyMonster mob) {
            this.mob = mob;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        private boolean far() {
            BlockPos at = mob.breach;
            return at != null && mob.distanceToSqr(at.getX() + 0.5, at.getY(), at.getZ() + 0.5) > 2.5 * 2.5;
        }

        @Override
        public boolean canUse() {
            return mob.goesForStabilizer() && mob.getTarget() == null && far();
        }

        @Override
        public boolean canContinueToUse() {
            return canUse();
        }

        @Override
        public void start() {
            recalc = 0;
        }

        @Override
        public void stop() {
            mob.getNavigation().stop();
        }

        @Override
        public void tick() {
            BlockPos at = mob.breach;
            if (at == null) return;
            mob.getLookControl().setLookAt(at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5);
            if (--recalc <= 0) {
                recalc = 20;
                mob.getNavigation().moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 1.0);
            }
        }
    }

    public float getBody() {
        return body;
    }

    public float getMaxBody() {
        return maxBody;
    }

    /** Takes the damage, after its armor and resistances, from its body rather than its health. */
    @Override
    protected void actuallyHurt(ServerLevel level, DamageSource source, float damage) {
        if (isInvulnerableTo(level, source)) return;
        damage = getDamageAfterMagicAbsorb(source, getDamageAfterArmorAbsorb(source, damage));
        if (damage <= 0.0F) return;
        float health = getHealth();
        // Its body can't be cut past its floor (only /kill goes through it).
        float floor = source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) ? 0.0F : Math.min(body, bodyFloor());
        setBody(Math.max(floor, body - damage));
        getCombatTracker().recordDamage(source, health - getHealth());
        gameEvent(GameEvent.ENTITY_DAMAGE);
    }

    /** The least its body can be cut to for now: 0, but Entropy holds at half until its crystals light again. */
    protected float bodyFloor() {
        return 0.0F;
    }

    private void setBody(float value) {
        body = Mth.clamp(value, 0.0F, maxBody);
        float max = getMaxHealth();
        super.setHealth(body <= 0.0F ? 0.0F : max == maxBody ? body : Math.max(0.01F, max * body / maxBody));
    }

    /** Health set from outside (a command, another mod) sets the body to the same share. */
    @Override
    public void setHealth(float health) {
        super.setHealth(health);
        if (maxBody <= 0.0F) return;
        float max = getMaxHealth();
        body = max == maxBody ? getHealth() : maxBody * getHealth() / max;
    }

    @Override
    public void heal(float amount) {
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putFloat("body", body);
        if (breach == null && maxBody != fullBody) output.putFloat("whole_body", maxBody);
        if (breach != null) {
            output.store("breach", BlockPos.CODEC, breach);
            output.putLong("breach_id", breachId);
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        float share = getHealth() / getMaxHealth();
        breach = input.read("breach", BlockPos.CODEC).orElse(null);
        breachId = input.getLongOr("breach_id", 0);
        // One saved before its max health was its body kept the old 1,024: it takes its body's again.
        setMaxBody(breach != null ? breachBody() : input.getFloatOr("whole_body", fullBody));
        setBody(input.getFloatOr("body", maxBody * share));
    }
}
