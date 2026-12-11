package dev.eternalblade.fold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.eternalblade.EternalBlade;
import dev.eternalblade.entropy.Entropy;
import dev.eternalblade.entropy.EntropyMonster;
import dev.eternalblade.registry.ModEntities;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jspecify.annotations.Nullable;

/**
 * The fight in the Fold, kept with the Fold itself: whether the arena is built, which Entropy is its own, and its four
 * crystals.
 *
 * <p>While any crystal is lit, Entropy is shielded and nothing hurts it, not even the Blade. A player's hit puts a
 * crystal out (see {@link FoldCrystal}). The first one out starts a window, shorter the more players are in the Fold
 * ({@link #WINDOW}); if any crystal is still lit when it closes, all four light again. Once all four are out the shield
 * falls. When Entropy is down to half its body, it draws on the crystals: they all light again and its shield comes
 * back, once. Its body stops at half until then, so no hit carries it past that point.
 *
 * <p>Every player in the Fold gets the state for the window's bar (see {@link FoldNet.State}).
 */
public final class FoldArena extends SavedData {
    public static final int CRYSTALS = 4, ALL_LIT = (1 << CRYSTALS) - 1;
    /** Ticks the players have, from the first crystal out, to put out the rest: for 1, 2, 3, and 4 or more players. */
    static final int[] WINDOW = {600, 400, 240, 160};
    /** The layout the arena was last built with ({@link FoldBuilder#LAYOUT}); 0 before it's built. */
    private int built;
    /** Counts the arena's resets: a crystal from an earlier one takes itself away. */
    private int generation;
    private @Nullable UUID entropy;
    private int lit = ALL_LIT;
    /** When the window closes, in game time; 0 while there's no window. */
    private long windowEnd;
    private int windowLength;
    /** Whether the crystals have lit again at half Entropy's body. */
    private boolean recharged;
    /** Whether this arena's Entropy has fallen. */
    private boolean defeated;

    private static final Codec<FoldArena> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.optionalFieldOf("built", 0).forGetter(a -> a.built),
            Codec.INT.optionalFieldOf("generation", 0).forGetter(a -> a.generation),
            UUIDUtil.CODEC.optionalFieldOf("entropy").forGetter(a -> Optional.ofNullable(a.entropy)),
            Codec.INT.optionalFieldOf("lit", ALL_LIT).forGetter(a -> a.lit),
            Codec.LONG.optionalFieldOf("window_end", 0L).forGetter(a -> a.windowEnd),
            Codec.INT.optionalFieldOf("window_length", 0).forGetter(a -> a.windowLength),
            Codec.BOOL.optionalFieldOf("recharged", false).forGetter(a -> a.recharged),
            Codec.BOOL.optionalFieldOf("defeated", false).forGetter(a -> a.defeated)
    ).apply(instance, FoldArena::new));
    private static final SavedDataType<FoldArena> TYPE = new SavedDataType<>(EternalBlade.id("fold_arena"), FoldArena::new, CODEC);

    private FoldArena() {
    }

    private FoldArena(int built, int generation, Optional<UUID> entropy, int lit, long windowEnd, int windowLength, boolean recharged,
                      boolean defeated) {
        this.built = built;
        this.generation = generation;
        this.entropy = entropy.orElse(null);
        this.lit = lit;
        this.windowEnd = windowEnd;
        this.windowLength = windowLength;
        this.recharged = recharged;
        this.defeated = defeated;
    }

    /** The Fold's arena; {@code level} must be the Fold. */
    static FoldArena get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(TYPE);
    }

    /** The arena, if {@code level} is the Fold. */
    public static @Nullable FoldArena in(ServerLevel level) {
        return Fold.is(level) ? get(level) : null;
    }

    public boolean isLit(int crystal) {
        return (lit & 1 << crystal) != 0;
    }

    int generation() {
        return generation;
    }

    /** The arena's own Entropy, if it's here and loaded. */
    public @Nullable Entropy entropy(ServerLevel level) {
        return entropy != null && level.getEntity(entropy) instanceof Entropy e ? e : null;
    }

    /** Whether {@code e} is the arena's own Entropy. Any other in the Fold is left over from before a reset. */
    public boolean owns(Entropy e) {
        return e.getUUID().equals(entropy);
    }

    /** Whether {@code e} is an Entropy left over from before a reset: the arena has its own, and it isn't this one. */
    public boolean isStray(Entropy e) {
        return entropy != null && !owns(e);
    }

    /** Whether the crystals shield {@code e}: it's the arena's Entropy and any crystal is lit. */
    public boolean shields(Entropy e) {
        return owns(e) && lit != 0 && !defeated;
    }

    /** The least {@code e}'s body can come down to for now: half, until the crystals have lit again there. */
    public float bodyFloor(Entropy e) {
        return owns(e) && !recharged && !defeated ? e.getMaxBody() / 2.0F : 0.0F;
    }

    // --- Building and resetting

    /** Builds the arena if it isn't built in the current layout, with its Entropy and crystals the first time. */
    void ensureBuilt(ServerLevel level) {
        if (built >= FoldBuilder.LAYOUT) return;
        boolean first = built == 0;
        FoldBuilder.build(level);
        built = FoldBuilder.LAYOUT;
        setDirty();
        if (first) populate(level);
    }

    /** Builds the arena afresh and starts the fight over: a new Entropy, the crystals lit, no window. */
    void reset(ServerLevel level) {
        FoldBuilder.build(level);
        built = FoldBuilder.LAYOUT;
        List<Entity> old = new ArrayList<>();
        for (Entity e : level.getAllEntities()) {
            if (e instanceof EntropyMonster || e instanceof FoldCrystal) old.add(e);
        }
        old.forEach(Entity::discard);
        populate(level);
    }

    private void populate(ServerLevel level) {
        generation++;
        lit = ALL_LIT;
        windowEnd = 0;
        windowLength = 0;
        recharged = false;
        defeated = false;
        for (int i = 0; i < CRYSTALS; i++) {
            FoldCrystal crystal = new FoldCrystal(level, i, generation, FoldBuilder.crystalAt(i));
            level.addFreshEntity(crystal);
        }
        Entropy e = ModEntities.ENTROPY.get().create(level, EntitySpawnReason.EVENT);
        if (e != null) {
            Vec3 at = FoldBuilder.ENTROPY_AT;
            e.snapTo(at.x, at.y, at.z, 0.0F, 0.0F);
            level.addFreshEntity(e);
            entropy = e.getUUID();
        }
        setDirty();
        sendState(level);
    }

    // --- The fight

    /** A player's hit put out a lit crystal. */
    void putOut(ServerLevel level, FoldCrystal crystal, Player by) {
        if (!isLit(crystal.index()) || defeated) return;
        lit &= ~(1 << crystal.index());
        setDirty();
        Vec3 at = crystal.position().add(0.0, 1.0, 0.0);
        level.sendParticles(ParticleTypes.END_ROD, at.x, at.y, at.z, 30, 0.4, 0.4, 0.4, 0.15);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, at.x, at.y, at.z, 40, 0.5, 0.5, 0.5, 0.2);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 3.0F, 0.8F);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.HOSTILE, 3.0F, 0.5F);
        int left = Integer.bitCount(lit);
        if (left == 0) {
            windowEnd = 0;
            Entropy e = entropy(level);
            if (e != null) {
                level.playSound(null, e.getX(), e.getY() + 4.0, e.getZ(), SoundEvents.SHIELD_BREAK.value(), SoundSource.HOSTILE, 4.0F, 0.5F);
                level.playSound(null, e.getX(), e.getY() + 4.0, e.getZ(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 4.0F, 0.6F);
                level.sendParticles(ParticleTypes.END_ROD, e.getX(), e.getY() + 4.0, e.getZ(), 80, 2.5, 4.0, 2.5, 0.1);
            }
            tell(level, Component.translatable("message.eternalblade.fold.shield_down"));
        } else if (windowEnd == 0) {
            windowLength = WINDOW[Mth.clamp(fighters(level).size(), 1, WINDOW.length) - 1];
            windowEnd = level.getGameTime() + windowLength;
            tell(level, Component.translatable("message.eternalblade.fold.window", windowLength / 20, left));
        } else {
            tell(level, Component.translatable("message.eternalblade.fold.crystal_out", left));
        }
        sendState(level);
    }

    /** Every tick of the Fold. */
    void tick(ServerLevel level) {
        if (built == 0 || level.players().isEmpty()) return;
        long now = level.getGameTime();
        Entropy e = entropy(level);
        if (!defeated && !recharged && e != null && e.isAlive() && e.getBody() <= e.getMaxBody() / 2.0F) {
            recharged = true;
            relight(level, Component.translatable("message.eternalblade.fold.recharge"));
        }
        if (windowEnd != 0 && now >= windowEnd) {
            relight(level, Component.translatable("message.eternalblade.fold.relit"));
        }
        if (now % 10 == 0) sendState(level);
    }

    /** All four crystals light again, and the shield is whole. */
    private void relight(ServerLevel level, Component message) {
        lit = ALL_LIT;
        windowEnd = 0;
        windowLength = 0;
        setDirty();
        for (int i = 0; i < CRYSTALS; i++) {
            Vec3 at = FoldBuilder.crystalAt(i).add(0.0, 1.0, 0.0);
            level.sendParticles(ParticleTypes.END_ROD, at.x, at.y, at.z, 20, 0.4, 0.4, 0.4, 0.1);
            level.playSound(null, at.x, at.y, at.z, SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 3.0F, 0.8F);
        }
        Entropy e = entropy(level);
        if (e != null) level.playSound(null, e.getX(), e.getY() + 4.0, e.getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 4.0F, 0.5F);
        tell(level, message);
        sendState(level);
    }

    /** The arena's Entropy fell: its crystals go dark for good. */
    public void defeat(ServerLevel level) {
        defeated = true;
        lit = 0;
        windowEnd = 0;
        setDirty();
        sendState(level);
    }

    /** The players in the Fold who count for the window: everyone but spectators. */
    private static List<ServerPlayer> fighters(ServerLevel level) {
        List<ServerPlayer> players = level.getPlayers(p -> !p.isSpectator());
        return players.isEmpty() ? level.players() : players;
    }

    private static void tell(ServerLevel level, Component message) {
        for (ServerPlayer player : level.players()) player.sendOverlayMessage(message);
    }

    /** Sends every player in the Fold the crystals and the window, for its bar. */
    void sendState(ServerLevel level) {
        int remaining = windowEnd == 0 ? 0 : (int) Math.max(0, windowEnd - level.getGameTime());
        FoldNet.State state = new FoldNet.State(defeated ? 0 : lit, remaining, windowLength);
        for (ServerPlayer player : level.players()) PacketDistributor.sendToPlayer(player, state);
    }

    String describe(ServerLevel level) {
        Entropy e = entropy(level);
        return "layout " + built + ", crystals lit " + Integer.bitCount(lit) + "/4, window "
                + (windowEnd == 0 ? "none" : (windowEnd - level.getGameTime()) / 20 + "s left of " + windowLength / 20 + "s")
                + ", recharged " + recharged + ", defeated " + defeated
                + ", Entropy " + (e == null ? (entropy == null ? "none" : "not loaded") : (int) e.getBody() + "/" + (int) e.getMaxBody());
    }
}
