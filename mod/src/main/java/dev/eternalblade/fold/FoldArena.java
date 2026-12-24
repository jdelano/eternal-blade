package dev.eternalblade.fold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.eternalblade.EternalBlade;
import dev.eternalblade.entropy.Entropy;
import dev.eternalblade.entropy.EntropyMonster;
import dev.eternalblade.registry.ModEntities;
import dev.eternalblade.registry.ModItems;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.AABB;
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
 * <p>While Entropy stands, the towers' tops burn anyone who stays on them ({@link TowerTops}).
 *
 * <p>Every player in the Fold gets the state for the window's bar (see {@link FoldNet.State}).
 *
 * <p>The arena also keeps Ada ({@link Ada}) in her cell. The first time Entropy falls, every player in the Fold gets a
 * trophy of it (if Jonn's Trophies is in the game). While Entropy is down, a Block of Eternium opens her cell; she wakes
 * and walks out through her lock. Everyone who was in the Fold for that is owed the ending: it plays, and her last
 * page comes with it, once they're out of the Fold after her. All that happens once; the cell stays open and empty.
 *
 * <p>Every time Entropy falls, each player who hit it with the Blade in that fight gets one of its Cores (a player who
 * isn't on, or is dead, gets theirs when they next come on or respawn, and so with the trophy). With the first of them
 * comes the way out past the arena's wall, the Outer Fold Coordinates ({@link OuterFold}). Once Ada is out, it can be
 * fought again: the surge that opens a Fold
 * Gate pulls its pieces back together ({@link #reform}). If that Gate collapses with no one left fighting, it falls
 * apart again, with no Cores ({@link #fallApart}).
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
    /** Whether Entropy has ever fallen here: the trophy is given the first time. */
    private boolean won;
    /** Ada's cell: {@link #SEALED}, {@link #OPEN} (she's awake and on her way out) or {@link #EMPTY}. */
    private int cell;
    public static final int SEALED = 0, OPEN = 1, EMPTY = 2;
    private @Nullable UUID ada;
    /** Counts the times Ada was put in her cell: an Ada from an earlier one takes herself away. */
    private int adaGeneration;
    /** The players owed the ending and Ada's last page, for when they're out of the Fold after her. */
    private final Set<UUID> owed = new LinkedHashSet<>();
    /** The players who have hit this Entropy with the Blade: each gets a Core when it falls. */
    private final Set<UUID> strikers = new LinkedHashSet<>();
    /** Cores owed to players who weren't on, or were dead, when Entropy fell, for when they come on or respawn. */
    private final Map<UUID, Integer> coresOwed = new LinkedHashMap<>();
    /** The players Entropy has left the Outer Fold Coordinates: it does once for each, with their first Core. */
    private final Set<UUID> charted = new LinkedHashSet<>();
    /** The players owed the trophy: everyone here for the first fall, until they're on and alive to be given it. */
    private final Set<UUID> trophyOwed = new LinkedHashSet<>();
    /** Game time until which the finishing move plays ({@link Finisher}): no one in the Fold comes to harm. Not saved. */
    private long finisherUntil;
    private final TowerTops tops = new TowerTops();

    /** What's owed for Entropy's falls, saved among the arena's own fields (a codec takes only sixteen at once). */
    private record Rewards(List<UUID> strikers, Map<UUID, Integer> coresOwed, List<UUID> charted, List<UUID> trophyOwed) {
        static final MapCodec<Rewards> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                UUIDUtil.CODEC.listOf().optionalFieldOf("strikers", List.of()).forGetter(Rewards::strikers),
                Codec.unboundedMap(UUIDUtil.STRING_CODEC, Codec.INT).optionalFieldOf("cores_owed", Map.of()).forGetter(Rewards::coresOwed),
                UUIDUtil.CODEC.listOf().optionalFieldOf("charted", List.of()).forGetter(Rewards::charted),
                UUIDUtil.CODEC.listOf().optionalFieldOf("trophy_owed", List.of()).forGetter(Rewards::trophyOwed)
        ).apply(instance, Rewards::new));
    }

    private static final Codec<FoldArena> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.optionalFieldOf("built", 0).forGetter(a -> a.built),
            Codec.INT.optionalFieldOf("generation", 0).forGetter(a -> a.generation),
            UUIDUtil.CODEC.optionalFieldOf("entropy").forGetter(a -> Optional.ofNullable(a.entropy)),
            Codec.INT.optionalFieldOf("lit", ALL_LIT).forGetter(a -> a.lit),
            Codec.LONG.optionalFieldOf("window_end", 0L).forGetter(a -> a.windowEnd),
            Codec.INT.optionalFieldOf("window_length", 0).forGetter(a -> a.windowLength),
            Codec.BOOL.optionalFieldOf("recharged", false).forGetter(a -> a.recharged),
            Codec.BOOL.optionalFieldOf("defeated", false).forGetter(a -> a.defeated),
            Codec.BOOL.optionalFieldOf("won", false).forGetter(a -> a.won),
            Codec.INT.optionalFieldOf("cell", SEALED).forGetter(a -> a.cell),
            UUIDUtil.CODEC.optionalFieldOf("ada").forGetter(a -> Optional.ofNullable(a.ada)),
            Codec.INT.optionalFieldOf("ada_generation", 0).forGetter(a -> a.adaGeneration),
            UUIDUtil.CODEC.listOf().optionalFieldOf("owed", List.of()).forGetter(a -> List.copyOf(a.owed)),
            Rewards.CODEC.forGetter(a -> new Rewards(List.copyOf(a.strikers), Map.copyOf(a.coresOwed), List.copyOf(a.charted), List.copyOf(a.trophyOwed)))
    ).apply(instance, FoldArena::new));
    private static final SavedDataType<FoldArena> TYPE = new SavedDataType<>(EternalBlade.id("fold_arena"), FoldArena::new, CODEC);

    private FoldArena() {
    }

    private FoldArena(int built, int generation, Optional<UUID> entropy, int lit, long windowEnd, int windowLength, boolean recharged,
                      boolean defeated, boolean won, int cell, Optional<UUID> ada, int adaGeneration, List<UUID> owed,
                      Rewards rewards) {
        this.built = built;
        this.generation = generation;
        this.entropy = entropy.orElse(null);
        this.lit = lit;
        this.windowEnd = windowEnd;
        this.windowLength = windowLength;
        this.recharged = recharged;
        this.defeated = defeated;
        this.won = won;
        this.cell = cell;
        this.ada = ada.orElse(null);
        this.adaGeneration = adaGeneration;
        this.owed.addAll(owed);
        this.strikers.addAll(rewards.strikers());
        this.coresOwed.putAll(rewards.coresOwed());
        this.charted.addAll(rewards.charted());
        this.trophyOwed.addAll(rewards.trophyOwed());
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

    /** Builds the arena if it isn't built in the current layout, with its Entropy, crystals and Ada the first time. */
    void ensureBuilt(ServerLevel level) {
        if (built >= FoldBuilder.LAYOUT) return;
        boolean first = built == 0;
        FoldBuilder.build(level, cell != SEALED);
        built = FoldBuilder.LAYOUT;
        setDirty();
        if (first) {
            populate(level);
            putAdaInHerCell(level);
        }
    }

    /**
     * Builds the arena afresh and starts the fight over: a new Entropy, the crystals lit, no window. Ada's story stays
     * where it is, as it will for a rematch.
     */
    void reset(ServerLevel level) {
        if (rewardDue()) reward(level);
        FoldBuilder.build(level, cell != SEALED);
        built = FoldBuilder.LAYOUT;
        List<Entity> old = new ArrayList<>();
        for (Entity e : level.getAllEntities()) {
            if (e instanceof EntropyMonster || e instanceof FoldCrystal) old.add(e);
        }
        old.forEach(Entity::discard);
        populate(level);
    }

    /**
     * A Fold Gate collapsed with no one left fighting in here: Entropy recovers, as {@link #reset} starts the fight over.
     * Once it has fallen, it stays fallen, and in a rematch it falls apart instead ({@link #fallApart}). Returns whether
     * it recovered.
     */
    boolean recover(ServerLevel level) {
        if (built == 0 || defeated || won) return false;
        reset(level);
        return true;
    }

    /**
     * A Fold Gate opened: once Ada is out and Entropy has fallen, the surge pulls its pieces back together, and the fight
     * starts over for more Cores. Returns whether it did.
     */
    boolean reform(ServerLevel level) {
        if (built == 0 || !defeated || cell != EMPTY) return false;
        reset(level);
        return true;
    }

    /**
     * A Fold Gate collapsed with no one left fighting a rematch: Entropy falls apart again, its constructs with it, and
     * no one gets a Core. Returns whether it did.
     */
    boolean fallApart(ServerLevel level) {
        if (built == 0 || defeated || !won) return false;
        List<Entity> gone = new ArrayList<>();
        for (Entity e : level.getAllEntities()) {
            if (e instanceof EntropyMonster || e instanceof FoldCrystal) gone.add(e);
        }
        gone.forEach(Entity::discard);
        entropy = null;
        defeated = true;
        lit = 0;
        windowEnd = 0;
        windowLength = 0;
        strikers.clear();
        setDirty();
        sendState(level);
        return true;
    }

    /** {@link #reset}, and Ada's story too: she's asleep in her sealed cell again, and Entropy has never fallen. */
    void resetStory(ServerLevel level) {
        cell = SEALED;
        won = false;
        // Nothing's due for a fall that never was.
        defeated = false;
        trophyOwed.clear();
        owed.clear();
        charted.clear();
        reset(level);
        putAdaInHerCell(level);
    }

    private void populate(ServerLevel level) {
        generation++;
        lit = ALL_LIT;
        windowEnd = 0;
        windowLength = 0;
        recharged = false;
        defeated = false;
        strikers.clear();
        tops.clear();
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

    /** The finishing move plays until {@code until}, in game time: no one in the Fold comes to harm meanwhile. */
    public void startFinisher(long until) {
        finisherUntil = until;
    }

    /** Whether the finishing move is playing. */
    public boolean inFinisher(ServerLevel level) {
        return level.getGameTime() < finisherUntil;
    }

    /** Keeps the camera of the finishing move inside the arena, a block in from its walls and under its ceiling. */
    public static Vec3 insideArena(Vec3 at) {
        return new Vec3(Mth.clamp(at.x, 2.0, FoldBuilder.SIZE - 2.0), Mth.clamp(at.y, FoldBuilder.GROUND + 1.0, FoldBuilder.CEILING - 4.0),
                Mth.clamp(at.z, 2.0, FoldBuilder.SIZE - 2.0));
    }

    /** The middle of the arena's floor, where Entropy waits. */
    public static Vec3 middle() {
        return FoldBuilder.ENTROPY_AT;
    }

    /** How far {@code at} is from the arena's nearest wall, along the ground; less than 0 outside it. */
    public static double roomAt(Vec3 at) {
        return Math.min(Math.min(at.x, FoldBuilder.SIZE - at.x), Math.min(at.z, FoldBuilder.SIZE - at.z));
    }

    /** The tower a player has camped on top of the longest, a second at least; -1 if no one has. */
    public int campedTower(ServerLevel level) {
        return tops.camped(level);
    }

    /** The players on tower {@code tower}'s top. */
    public List<ServerPlayer> onTower(ServerLevel level, int tower) {
        return tops.on(level, tower);
    }

    /** The middle of tower {@code tower}'s top. */
    public static Vec3 towerTop(int tower) {
        return FoldBuilder.towerTop(tower);
    }

    /** Tower {@code tower} shakes: its crystal rattles and dust pours down its sides, but nothing breaks it. */
    public void shakeTower(ServerLevel level, int tower) {
        for (FoldCrystal crystal : level.getEntitiesOfClass(FoldCrystal.class, new AABB(BlockPos.containing(towerTop(tower))).inflate(4.0))) {
            level.broadcastEntityEvent(crystal, FoldCrystal.SHAKE);
        }
    }

    /** {@code player} hit the arena's Entropy with the Blade: they get a Core when it falls. */
    public void struck(Entropy e, ServerPlayer player) {
        if (owns(e) && !defeated && strikers.add(player.getUUID())) setDirty();
    }

    /** Every tick of the Fold. */
    void tick(ServerLevel level) {
        if (built == 0 || level.players().isEmpty()) return;
        long now = level.getGameTime();
        // The world closed in the middle of the finishing move, before the Blade went in: what it gives comes now.
        if (rewardDue() && !inFinisher(level)) reward(level);
        Entropy e = entropy(level);
        if (!defeated && e != null && e.isAlive()) {
            e.facing(level.getPlayers(p -> !p.isSpectator()).size());
            tops.tick(level, e);
        }
        if (!defeated && !recharged && e != null && e.isAlive() && e.getBody() <= e.getMaxBody() / 2.0F) {
            recharged = true;
            relight(level, Component.translatable("message.eternalblade.fold.recharge"));
        }
        if (windowEnd != 0 && now >= windowEnd) {
            relight(level, Component.translatable("message.eternalblade.fold.relit"));
        }
        if (now % 10 == 0) sendState(level);
        if (now % 40 == 0) keepAda(level);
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

    /**
     * The arena's Entropy fell: its crystals go dark for good. With {@code rewardNow}, its rewards come at once
     * ({@link #reward}); a finishing move gives them when the Blade goes in.
     */
    public void defeat(ServerLevel level, boolean rewardNow) {
        defeated = true;
        lit = 0;
        windowEnd = 0;
        if (!won) oweTrophy(level);
        setDirty();
        sendState(level);
        if (rewardNow) reward(level);
    }

    /** Whether Entropy has fallen and what that gives hasn't been given: {@link #reward} leaves neither of these. */
    private boolean rewardDue() {
        return defeated && (!won || !strikers.isEmpty());
    }

    private void oweTrophy(ServerLevel level) {
        for (ServerPlayer player : level.getPlayers(p -> !p.isSpectator())) trophyOwed.add(player.getUUID());
    }

    /**
     * What Entropy's fall gives: everyone who hit it with the Blade gets a Core. The first time, everyone here gets its
     * trophy; and while Ada's cell is sealed, it will take its key now. Anyone who isn't on, or is dead, gets theirs when
     * they're back ({@link #deliverRewards}).
     */
    public void reward(ServerLevel level) {
        for (UUID id : strikers) coresOwed.merge(id, 1, Integer::sum);
        strikers.clear();
        if (!won) {
            won = true;
            oweTrophy(level);
        }
        setDirty();
        for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) deliverRewards(player);
        if (cell == SEALED) {
            Vec3 at = FoldBuilder.ADA_AT.add(0.0, 1.0, 0.0);
            level.sendParticles(ParticleTypes.END_ROD, at.x, at.y, at.z, 60, 1.5, 1.5, 1.5, 0.05);
            level.playSound(null, at.x, at.y, at.z, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 3.0F, 1.4F);
            tell(level, Component.translatable("message.eternalblade.ada.ready"));
        }
    }

    // --- Ada

    /** Ada, if she's here and loaded. */
    public @Nullable Ada ada(ServerLevel level) {
        return ada != null && level.getEntity(ada) instanceof Ada a ? a : null;
    }

    /** Whether {@code a} is left over: from before a story reset, or after she's gone. */
    boolean isStray(Ada a) {
        return cell == EMPTY || a.generation() != adaGeneration || ada != null && !a.getUUID().equals(ada);
    }

    public int cell() {
        return cell;
    }

    /** Puts a new Ada asleep in her cell, in place of any other. */
    private Ada putAdaInHerCell(ServerLevel level) {
        adaGeneration++;
        Ada a = new Ada(level, adaGeneration);
        Vec3 at = FoldBuilder.ADA_AT;
        a.snapTo(at.x, at.y, at.z, 0.0F, 0.0F);
        level.addFreshEntity(a);
        ada = a.getUUID();
        setDirty();
        return a;
    }

    /**
     * A player offers Ada's cell a Block of Eternium. Returns whether it took it: only once Entropy is down, and only
     * while the cell is sealed.
     */
    public boolean offerKey(ServerLevel level, ServerPlayer player) {
        if (cell != SEALED) return false;
        if (!defeated) {
            player.sendOverlayMessage(Component.translatable("message.eternalblade.ada.not_yet"));
            level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_HIT, SoundSource.BLOCKS, 1.0F, 0.5F);
            return false;
        }
        FoldBuilder.openCell(level);
        cell = OPEN;
        for (ServerPlayer p : level.players()) owed.add(p.getUUID());
        Ada a = ada(level);
        if (a == null) a = putAdaInHerCell(level);
        a.wake();
        setDirty();
        return true;
    }

    /** Ada stepped through her lock: the cell is empty for good, and the ending waits for everyone here. */
    void adaLeft(ServerLevel level) {
        cell = EMPTY;
        ada = null;
        for (ServerPlayer p : level.players()) owed.add(p.getUUID());
        setDirty();
        tell(level, Component.translatable("message.eternalblade.ada.gone"));
        for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) deliverEnding(player);
    }

    /**
     * If {@code player} is owed the ending, alive, and out of the Fold after Ada: it plays, and her last page is theirs. A
     * dead player's waits until they respawn.
     */
    void deliverEnding(ServerPlayer player) {
        if (cell != EMPTY || !player.isAlive() || Fold.is(player.level()) || !owed.remove(player.getUUID())) return;
        setDirty();
        give(player, new ItemStack(ModItems.FINAL_JOURNAL.get()));
        PacketDistributor.sendToPlayer(player, FoldNet.Ending.INSTANCE);
    }

    /**
     * Gives {@code player} any Cores, and the trophy, they're owed. A dead player's wait until they respawn: what they're
     * given before goes with the body.
     */
    void deliverRewards(ServerPlayer player) {
        if (!player.isAlive()) return;
        Integer cores = coresOwed.remove(player.getUUID());
        if (cores != null) {
            setDirty();
            giveCores(player, cores);
        }
        // Not between the killing blow and the Blade going in.
        if (won && trophyOwed.remove(player.getUUID())) {
            setDirty();
            ItemStack trophy = entropyTrophy();
            if (!trophy.isEmpty()) give(player, trophy);
        }
    }

    /** Gives a player their Cores and, with the first they're ever given, the way to the Outer Fold. */
    private void giveCores(ServerPlayer player, int count) {
        for (int left = count; left > 0; left -= 64) give(player, new ItemStack(ModItems.ENTROPYS_CORE.get(), Math.min(64, left)));
        player.sendSystemMessage(Component.translatable("message.eternalblade.fold.core", count));
        player.level().playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.0F, 0.6F);
        if (!charted.add(player.getUUID())) return;
        setDirty();
        give(player, new ItemStack(ModItems.OUTER_FOLD_COORDINATES.get()));
        player.sendSystemMessage(Component.translatable("message.eternalblade.fold.outer_coordinates"));
    }

    /** Puts Ada back if she's gone missing while the cell is sealed; and if she has while she's out, she's gone. */
    private void keepAda(ServerLevel level) {
        if (cell == EMPTY || ada(level) != null) return;
        for (int cx = 0; cx * 16 < FoldBuilder.SIZE; cx++) {
            for (int cz = 0; cz * 16 < FoldBuilder.SIZE; cz++) {
                if (!level.areEntitiesLoaded(ChunkPos.pack(cx, cz))) return;
            }
        }
        if (cell == SEALED) putAdaInHerCell(level);
        else adaLeft(level);
    }

    /** A trophy of Entropy, from Jonn's Trophies; empty without it. */
    private static ItemStack entropyTrophy() {
        Optional<Item> item = BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath("trophymanager", "trophy"));
        if (item.isEmpty()) return ItemStack.EMPTY;
        CompoundTag entity = new CompoundTag();
        entity.putString("entityType", BuiltInRegistries.ENTITY_TYPE.getKey(ModEntities.ENTROPY.get()).toString());
        CompoundTag data = new CompoundTag();
        data.putString("TrophyType", "entity");
        data.put("TrophyEntity", entity);
        data.putFloat("Scale", TROPHY_SCALE);
        data.putDouble("OffsetY", 0.5);
        data.putString("Subject", ModEntities.ENTROPY.get().getDescriptionId());
        ItemStack stack = new ItemStack(item.get());
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(data));
        return stack;
    }

    /** Entropy, eight blocks tall, as a trophy a block and a bit tall. */
    private static final float TROPHY_SCALE = 0.15F;

    private static void give(ServerPlayer player, ItemStack stack) {
        if (!player.getInventory().add(stack)) player.drop(stack, false);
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
        FoldNet.State state = new FoldNet.State(defeated ? 0 : lit, remaining, windowLength, !defeated, recharged && !defeated);
        for (ServerPlayer player : level.players()) PacketDistributor.sendToPlayer(player, state);
    }

    String describe(ServerLevel level) {
        Entropy e = entropy(level);
        return "layout " + built + ", crystals lit " + Integer.bitCount(lit) + "/4, window "
                + (windowEnd == 0 ? "none" : (windowEnd - level.getGameTime()) / 20 + "s left of " + windowLength / 20 + "s")
                + ", recharged " + recharged + ", defeated " + defeated + ", ever won " + won
                + ", Ada's cell " + (cell == SEALED ? "sealed" : cell == OPEN ? "open, Ada on her way out" : "empty")
                + ", owed the ending " + owed.size()
                + ", Blade hits from " + strikers.size() + " player(s), Cores owed " + coresOwed.values().stream().mapToInt(Integer::intValue).sum()
                + ", trophies owed " + trophyOwed.size()
                + ", Entropy " + (e == null ? (entropy == null ? "none" : "not loaded") : (int) e.getBody() + "/" + (int) e.getMaxBody());
    }
}
