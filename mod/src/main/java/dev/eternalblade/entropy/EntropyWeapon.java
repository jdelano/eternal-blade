package dev.eternalblade.entropy;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.armor.EternalShield;
import dev.eternalblade.registry.ModEffects;
import dev.eternalblade.relic.Relic;
import dev.eternalblade.relic.Relics;
import java.util.Locale;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * Entropy's nine weapons, the big attacks of its fight: one each time it loses another tenth of its body, in the order of
 * the chapters whose Relics counter them, the Verdict last. Each is first named on every fighter's screen ({@link #warn}),
 * then strikes every player in the fight and the mobs near it ({@link #strike}). A player wearing the Relic that counters
 * it, or the Eternal Crown (which holds every Relic's perk), is spared and told so; anyone else takes it. The Verdict
 * spares no one: it kills, and the Last Breath Locket brings its wearer back, if it's had its 10 minutes since it last
 * saved them (RelicEvents).
 *
 * <p>What each does to everyone, spared or not, is {@link GreatAttack}'s: a danger to dodge.
 */
public enum EntropyWeapon {
    FLOOD(Relic.TIDEWALKERS_ASTROLABE, 0x3F76E4),
    BLIGHT(Relic.PURITY_CENSER, 0x7A9A2E),
    INFERNO(Relic.EMBER_CORE, 0xFF6A00),
    SHOCKWAVE(Relic.SKYWARD_GYROSCOPE, 0xDDE4F0),
    FALLOUT(Relic.LEADHEART_FILTER, 0x9AD13B),
    TEMPEST(Relic.STORMEYE_ANCHOR, 0x7FB2D9),
    SIPHON(Relic.DYNAMO_HEART, 0xE8C040),
    BLACKOUT(Relic.LUMEN_LENS, 0x6B5BA8),
    VERDICT(Relic.LAST_BREATH_LOCKET, 0xD0202E);

    /** Each bypasses armor and Protection; only its Relic stops it (its {@code relic_immune} tag). */
    public static final ResourceKey<DamageType> BLIGHT_DAMAGE = damage("blight"), INFERNO_DAMAGE = damage("inferno"),
            SHOCKWAVE_DAMAGE = damage("shockwave"), SIPHON_DAMAGE = damage("siphon"), VERDICT_DAMAGE = damage("verdict");
    /** Ticks each lasting one lasts. */
    public static final int FLOOD_TIME = 600, BLIGHT_TIME = 600, INFERNO_TIME = 300, FALLOUT_TIME = 600, TEMPEST_TIME = 400,
            SIPHON_TIME = 300, BLACKOUT_TIME = 600;
    /** The Shockwave's blow, before the fall; it throws its victim about twenty blocks up. */
    public static final float SHOCKWAVE_HIT = 20.0F;
    /** The Verdict's blow: past any health. */
    public static final float VERDICT_HIT = 1.0E9F;

    private final Relic relic;
    private final int color;

    EntropyWeapon(Relic relic, int color) {
        this.relic = relic;
        this.color = color;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public Relic relic() {
        return relic;
    }

    public int color() {
        return color;
    }

    /** Ticks its cloud hangs over the fight: as long as what it does lasts, or a few seconds for a blow. */
    public int cloudTime() {
        return switch (this) {
            case FLOOD -> FLOOD_TIME;
            case BLIGHT -> BLIGHT_TIME;
            case INFERNO -> INFERNO_TIME;
            case SHOCKWAVE -> 100;
            case FALLOUT -> FALLOUT_TIME;
            case TEMPEST -> TEMPEST_TIME;
            case SIPHON -> SIPHON_TIME;
            case BLACKOUT -> BLACKOUT_TIME;
            case VERDICT -> 160;
        };
    }

    public DustParticleOptions dust() {
        return new DustParticleOptions(color, 2.0F);
    }

    /** Its name, as the warning shows it: "The Flood". */
    public Component title() {
        return Component.translatable("weapon." + EternalBlade.MODID + "." + id()).withStyle(style -> style.withColor(color).withBold(true));
    }

    /** Names it on a player's screen, with a line on what it does and which Relic stops it, for {@code ticks}. */
    public void warn(ServerPlayer player, int ticks) {
        player.connection.send(new ClientboundSetTitlesAnimationPacket(5, ticks, 15));
        player.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("weapon." + EternalBlade.MODID + "." + id() + ".warning")));
        player.connection.send(new ClientboundSetTitleTextPacket(title()));
    }

    /** Strikes one creature in the fight: a player, or a mob near it ({@link Entropy}'s {@code unleash} picks them). */
    public void strike(ServerLevel level, Entropy entropy, LivingEntity victim) {
        Vec3 at = victim.getBoundingBox().getCenter();
        if (this != VERDICT && Relics.isWearing(victim, relic)) {
            if (victim instanceof ServerPlayer player) {
                player.sendOverlayMessage(Component.translatable("weapon." + EternalBlade.MODID + "." + id() + ".spared"));
            }
            level.sendParticles(ParticleTypes.END_ROD, at.x, at.y, at.z, 20, 0.5, 0.8, 0.5, 0.05);
            level.playSound(null, at.x, at.y, at.z, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.5F, 1.4F);
            return;
        }
        level.sendParticles(dust(), at.x, at.y, at.z, 30, 0.5, 0.8, 0.5, 0.0);
        switch (this) {
            case FLOOD -> {
                afflict(victim, entropy, ModEffects.FLOOD, FLOOD_TIME);
                victim.setAirSupply(0);
                level.sendParticles(ParticleTypes.SPLASH, at.x, at.y, at.z, 60, 0.6, 1.0, 0.6, 0.2);
                level.playSound(null, at.x, at.y, at.z, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.HOSTILE, 1.5F, 0.7F);
            }
            case BLIGHT -> afflict(victim, entropy, ModEffects.BLIGHT, BLIGHT_TIME);
            case INFERNO -> {
                afflict(victim, entropy, ModEffects.INFERNO, INFERNO_TIME);
                victim.igniteForTicks(INFERNO_TIME);
                level.sendParticles(ParticleTypes.FLAME, at.x, at.y, at.z, 40, 0.5, 1.0, 0.5, 0.1);
            }
            case SHOCKWAVE -> throwUp(level, entropy, victim);
            case FALLOUT -> afflict(victim, entropy, ModEffects.FALLOUT, FALLOUT_TIME);
            case TEMPEST -> afflict(victim, entropy, ModEffects.TEMPEST, TEMPEST_TIME);
            case SIPHON -> afflict(victim, entropy, ModEffects.SIPHON, SIPHON_TIME);
            case BLACKOUT -> afflict(victim, entropy, ModEffects.BLACKOUT, BLACKOUT_TIME);
            case VERDICT -> victim.hurtServer(level, level.damageSources().source(VERDICT_DAMAGE, entropy), VERDICT_HIT);
        }
    }

    private static void afflict(LivingEntity victim, Entropy entropy, Holder<MobEffect> effect, int ticks) {
        victim.addEffect(new MobEffectInstance(effect, ticks), entropy);
    }

    /** The Shockwave: a blow that throws its victim high and away, out of flight. The fall does the rest. */
    private static void throwUp(ServerLevel level, Entropy entropy, LivingEntity victim) {
        if (!victim.hurtServer(level, level.damageSources().source(SHOCKWAVE_DAMAGE, entropy), SHOCKWAVE_HIT)) return;
        Vec3 away = victim.position().subtract(entropy.position()).multiply(1.0, 0.0, 1.0);
        away = away.lengthSqr() < 1.0E-4 ? new Vec3(1.0, 0.0, 0.0) : away.normalize();
        if (victim instanceof Player player && player.getAbilities().flying) {
            player.getAbilities().flying = false;
            player.onUpdateAbilities();
        }
        EternalShield.thrown(victim);
        // Entropy's great attacks bring everyone down unhurt, but not from this.
        Grounding.uncushion(victim);
        victim.setDeltaMovement(away.scale(1.5).add(0.0, 2.0, 0.0));
        victim.hurtMarked = true;
    }

    private static ResourceKey<DamageType> damage(String id) {
        return ResourceKey.create(Registries.DAMAGE_TYPE, EternalBlade.id(id));
    }
}
