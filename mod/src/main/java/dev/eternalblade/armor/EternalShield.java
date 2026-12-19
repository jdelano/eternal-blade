package dev.eternalblade.armor;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.compat.mekanism.SpaceModule;
import dev.eternalblade.registry.ModComponents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * The Eternal Armor's energy shield (DESIGN.md, "The Eternal Armor"). Its charge is FE kept on the chestplate
 * ({@link ModComponents#SHIELD}); only the Dynamo Heart fills it, from the wearer's Uplink reserve
 * ({@link dev.eternalblade.power.DynamoHeart}), and at most {@link #RECHARGE_POINTS} points a second, however much power
 * there is. A full shield is {@link #POINTS} points of damage, {@link #FE_PER_POINT} FE a point (drafts, to be tuned in
 * play).
 *
 * <p>A player in the full set takes every hit on the shield first, in every dimension: each point of damage a hit
 * does, before armor, costs a point of shield, and only what the shield can't cover reaches the armor. Nothing gets
 * past it while it holds: blows, arrows, blasts and fire, and what goes through armor too (falls, drowning, poison,
 * wither, the void, Entropy's weapons and the Verdict). A hit it soaks still lands: it knocks back, and it grabs,
 * throws or paralyzes if it would.
 *
 * <p>Suffocating off Earth ({@code stellaris:oxygen_deprivation}) is the one thing it doesn't take: the air runs out
 * inside the suit, not outside it. The suit breathes through its Space Modules ({@link SpaceModule}), like any MekaSuit.
 *
 * <p>It soaks the hit at the armor step of the damage, so the moment's grace after a hit works as usual: a second hit
 * inside it costs the shield only what it does beyond the first, as it would cost health.
 */
@EventBusSubscriber(modid = EternalBlade.MODID)
public final class EternalShield {
    public static final int POINTS = 1_000;
    public static final long FE_PER_POINT = 5_000_000L;
    /** A full shield: five billion FE. */
    public static final long CAPACITY = POINTS * FE_PER_POINT;
    /**
     * The most the shield recharges a second, in points, whatever feeds the Uplink (John's call): 25, so it runs down
     * while its wearer trades blows with Entropy (whose slam alone is 200 every few seconds) and builds back once they
     * get clear. Without it a creative power source, the Uplink's reserve or the Eternium Generator refilled it faster
     * than anything could empty it.
     */
    public static final int RECHARGE_POINTS = 25;
    /** {@link #RECHARGE_POINTS} a second, in FE a tick: 6.25 million. */
    public static final long RECHARGE_PER_TICK = RECHARGE_POINTS * FE_PER_POINT / 20;
    /** The pale blue of the shield, its bar and its sparks: Ada's color. */
    public static final int COLOR = 0x8FD8FF;
    private static final DustParticleOptions SPARK = new DustParticleOptions(COLOR, 1.2F);

    private EternalShield() {}

    /** The Eternal Chestplate, which carries the shield's charge. */
    public static boolean isChestplate(ItemStack stack) {
        var chest = dev.eternalblade.registry.ModItems.ETERNAL_ARMOR.get(EquipmentSlot.CHEST);
        return chest != null && chest.isBound() && stack.is(chest.get());
    }

    /** The FE in a chestplate's shield. */
    public static long charge(ItemStack chest) {
        return Math.max(0, Math.min(CAPACITY, chest.getOrDefault(ModComponents.SHIELD.get(), 0L)));
    }

    public static void setCharge(ItemStack chest, long fe) {
        long value = Math.max(0, Math.min(CAPACITY, fe));
        if (value != charge(chest)) chest.set(ModComponents.SHIELD.get(), value);
    }

    /** The shield's points left: a point for each {@link #FE_PER_POINT}. */
    public static float points(ItemStack chest) {
        return charge(chest) / (float) FE_PER_POINT;
    }

    /** Whether the shield stands between this player and harm: in the full set, in any dimension. */
    public static boolean guards(Player player) {
        return EternalArmor.wearsFullSet(player);
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !guards(player)) return;
        if (event.getSource().is(SpaceModule.OXYGEN_DEPRIVATION)) return;
        if (charge(player.getItemBySlot(EquipmentSlot.CHEST)) <= 0) return;
        // The armor step, which every hit passes through (a hit that goes through armor has no armor share): the damage
        // arriving there is what's left after the moment's grace, before armor.
        event.getContainer().addModifier(DamageContainer.Reduction.ARMOR, (container, armorReduction) -> {
            float incoming = container.getNewDamage();
            ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
            long fe = charge(chest);
            if (incoming <= 0 || fe <= 0 || !isChestplate(chest)) return armorReduction;
            float absorbed = Math.min(incoming, fe / (float) FE_PER_POINT);
            long left = Math.max(0, fe - (long) Math.ceil(absorbed * (double) FE_PER_POINT));
            setCharge(chest, left);
            soaked(player, absorbed, left == 0);
            // The armor takes its usual share of what got past.
            float past = incoming - absorbed;
            return absorbed + past * (armorReduction / incoming);
        });
    }

    /** Sparks and a ring where the shield took a hit; if that emptied it, it goes down with a crack. */
    private static void soaked(ServerPlayer player, float absorbed, boolean down) {
        ServerLevel level = player.level();
        double x = player.getX(), y = player.getY() + player.getBbHeight() / 2, z = player.getZ();
        int sparks = Math.min(40, 6 + (int) (absorbed / 10));
        level.sendParticles(SPARK, x, y, z, sparks, 0.45, 0.6, 0.45, 0.02);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, x, y, z, sparks / 2, 0.4, 0.6, 0.4, 0.1);
        level.playSound(null, x, y, z, SoundEvents.AMETHYST_BLOCK_HIT, SoundSource.PLAYERS, 1.2F, 1.6F);
        level.playSound(null, x, y, z, SoundEvents.SHIELD_BLOCK.value(), SoundSource.PLAYERS, 0.6F, 1.5F);
        if (down) {
            level.playSound(null, x, y, z, SoundEvents.SHIELD_BREAK.value(), SoundSource.PLAYERS, 1.0F, 0.8F);
            level.playSound(null, x, y, z, SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 1.0F, 1.6F);
            player.sendOverlayMessage(Component.translatable("message.eternalblade.shield.down"));
        }
    }
}
