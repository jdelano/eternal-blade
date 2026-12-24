package dev.eternalblade.client.fold;

import dev.eternalblade.entropy.EntropyWeapon;
import dev.eternalblade.fold.FoldNet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The cloud each of Entropy's weapons leaves hanging over the fight while what it does lasts, like a radioactive cloud:
 * motes of its colour drifting in the air, and its own particles among them (rain for the Flood, spores for the
 * Blight, flames for the Inferno, and so on). Each player's game draws it only round that player, about twenty blocks
 * every way, so a cloud costs the same however big the fight is, and nothing goes over the network but the start.
 */
final class WeaponClouds {
    private static final double REACH = 20.0;
    /** Motes and the weapon's own particles a tick, at full strength. */
    private static final int MOTES = 10, OWN = 3;
    private static @Nullable EntropyWeapon weapon;
    private static @Nullable ClientLevel level;
    private static int left, total;
    private static DustParticleOptions small, big;

    private WeaponClouds() {}

    static void start(FoldNet.Cloud cloud) {
        EntropyWeapon[] weapons = EntropyWeapon.values();
        weapon = weapons[Mth.clamp(cloud.weapon(), 0, weapons.length - 1)];
        level = Minecraft.getInstance().level;
        left = total = cloud.ticks();
        small = new DustParticleOptions(weapon.color(), 1.2F);
        big = new DustParticleOptions(weapon.color(), 2.6F);
    }

    static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (weapon == null || left <= 0 || mc.player == null || mc.isPaused()) return;
        if (mc.level != level) {
            // They've left the fight's dimension: the cloud stays behind.
            weapon = null;
            return;
        }
        left--;
        // It gathers over half a second and thins out over its last two.
        float strength = Math.min(1.0F, left / 40.0F) * Math.min(1.0F, (total - left) / 10.0F);
        // While there's a danger to dodge, its marks have to show through.
        if (HazardClient.active()) strength *= 0.25F;
        RandomSource random = mc.level.getRandom();
        Vec3 c = mc.player.position();
        int motes = Mth.floor(MOTES * strength + random.nextFloat());
        for (int i = 0; i < motes; i++) {
            Vec3 at = around(random, c);
            mc.level.addParticle(random.nextInt(3) == 0 ? big : small, at.x, at.y, at.z, 0.0, 0.0, 0.0);
        }
        int own = Mth.floor(OWN * strength + random.nextFloat());
        for (int i = 0; i < own; i++) own(mc.level, random, around(random, c));
    }

    /** A spot in the cloud round {@code c}: mostly low, thinning out upward. */
    private static Vec3 around(RandomSource random, Vec3 c) {
        double up = random.nextDouble();
        return new Vec3(c.x + (random.nextDouble() * 2.0 - 1.0) * REACH, c.y - 1.0 + up * up * 10.0,
                c.z + (random.nextDouble() * 2.0 - 1.0) * REACH);
    }

    private static void own(ClientLevel level, RandomSource random, Vec3 at) {
        EntropyWeapon w = weapon;
        if (w == null) return;
        double sx = (random.nextDouble() - 0.5) * 0.05, sz = (random.nextDouble() - 0.5) * 0.05;
        switch (w) {
            case FLOOD -> add(level, random.nextBoolean() ? ParticleTypes.FALLING_WATER : ParticleTypes.SPLASH, at.add(0.0, 4.0, 0.0), 0.0, 0.0, 0.0);
            case BLIGHT -> add(level, ParticleTypes.SNEEZE, at, sx, 0.01, sz);
            case INFERNO -> add(level, random.nextInt(5) == 0 ? ParticleTypes.LAVA : ParticleTypes.SMALL_FLAME, at, sx, 0.03, sz);
            case SHOCKWAVE -> add(level, ParticleTypes.CLOUD, at, sx * 4.0, 0.02, sz * 4.0);
            case FALLOUT -> add(level, ParticleTypes.WHITE_ASH, at, 0.0, 0.0, 0.0);
            case TEMPEST -> add(level, random.nextInt(3) == 0 ? ParticleTypes.ELECTRIC_SPARK : ParticleTypes.FALLING_WATER,
                    at.add(0.0, 3.0, 0.0), sx * 6.0, 0.0, sz * 6.0);
            case SIPHON -> add(level, random.nextBoolean() ? ParticleTypes.ELECTRIC_SPARK : ParticleTypes.ENCHANT, at, sx, 0.05, sz);
            case BLACKOUT -> add(level, random.nextInt(5) == 0 ? ParticleTypes.LARGE_SMOKE : ParticleTypes.SMOKE, at, sx, 0.0, sz);
            case VERDICT -> add(level, random.nextBoolean() ? ParticleTypes.CRIMSON_SPORE : ParticleTypes.ASH, at, sx, 0.0, sz);
        }
    }

    private static void add(ClientLevel level, SimpleParticleType type, Vec3 at, double dx, double dy, double dz) {
        level.addParticle(type, at.x, at.y, at.z, dx, dy, dz);
    }
}
