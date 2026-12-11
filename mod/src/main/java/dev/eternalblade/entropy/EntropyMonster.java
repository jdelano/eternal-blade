package dev.eternalblade.entropy;

import dev.eternalblade.item.EternalBladeItem;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * A creature Entropy made: the stone-split Entropy Zombie, Skeleton and Blaze, the flying Resonator, and Entropy's own
 * body. They're allies: their bolts and arcs pass through one another, and none of them turns on another.
 *
 * <p>They're built to stand up to the Eternal Blade, which kills anything else in one hit: each has a <b>body</b> of
 * tens of thousands of points (a million, for Entropy). Vanilla health stops at 1,024, so each keeps its own count:
 * damage, after its armor, comes off the body, and its health shows the share that's left (of 1,024, its max health).
 * Stone doesn't mend: nothing heals them.
 *
 * <p>Only the Blade really harms them. Any other hit lands, so it knocks them back and draws them, but does at most
 * {@link #OTHER_HIT}: nothing else can kill them, however hard it hits (MFFS's Exterminating Module shocks for over two
 * billion). Damage that bypasses invulnerability ({@code /kill}) is let through whole.
 */
public abstract class EntropyMonster extends Monster {
    /** Max health: the most vanilla allows, so the share left shows as finely as it can. */
    public static final double MAX_HEALTH = 1024.0;
    /** The most any hit but the Blade's does. */
    public static final float OTHER_HIT = 20.0F;
    private final float maxBody;
    private float body;

    protected EntropyMonster(EntityType<? extends EntropyMonster> type, Level level, float maxBody) {
        super(type, level);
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
        return super.hurtServer(level, source, damage);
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
        super.setHealth(body <= 0.0F ? 0.0F : Math.max(0.01F, getMaxHealth() * body / maxBody));
    }

    /** Health set from outside (a command, another mod) sets the body to the same share. */
    @Override
    public void setHealth(float health) {
        super.setHealth(health);
        if (maxBody > 0.0F) body = maxBody * getHealth() / getMaxHealth();
    }

    @Override
    public void heal(float amount) {
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putFloat("body", body);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        setBody(input.getFloatOr("body", maxBody * getHealth() / getMaxHealth()));
    }
}
