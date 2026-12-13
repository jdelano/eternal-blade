package dev.eternalblade.breach;

import dev.eternalblade.entropy.Entropy;
import dev.eternalblade.entropy.EntropyMonster;
import dev.eternalblade.power.Power;
import dev.eternalblade.registry.ModBlockEntities;
import dev.eternalblade.registry.ModEntities;
import dev.eternalblade.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jspecify.annotations.Nullable;

/**
 * Ada's Breach Stabilizer (DESIGN.md, "The Breach"): it opens a crack into the Fold, on the pad at Ada's workshop on the
 * Moon ({@link AdaWorkshop}), the one place the Fold is near enough, long enough to take a reading of where the Fold is.
 * All the numbers are drafts, to be tuned in play.
 *
 * <ul>
 * <li><b>Opening:</b> it takes FE on every side, up to {@link #OPEN_COST} and five seconds of upkeep on top. Charged,
 * on Ada's pad, with room over it for the crack, a player uses it twice (the second time to confirm) and the crack
 * opens over it ({@link BreachRift}). Everyone near sees "Hold the Breach", and two boss bars: the reading and the
 * Stabilizer's strength.</li>
 * <li><b>The reading</b> takes {@link #READING} ticks, each with {@link #UPKEEP} FE; while the power is short, it
 * waits.</li>
 * <li><b>The siege:</b> Entropy's constructs climb out of the crack in waves that grow ({@link #WAVE_EVERY}), Resonators
 * among them once a third of the reading is done. Only a sliver of each gets through, a few hits to break (see
 * {@link EntropyMonster}). The walkers go for the Stabilizer, and
 * every construct within {@link #WEAR_REACH} blocks of it wears it down, {@link #WEAR} a second. Blocks put in the
 * crack are unmade.</li>
 * <li><b>The drain:</b> once a second Entropy takes {@link #DRAIN_BLOCK} FE from every machine and battery within
 * {@link #DRAIN_RADIUS} blocks that gives power up, and {@link #DRAIN_ITEM} from every powered thing each player near
 * wears or holds. Only the Dynamo Heart, refilling from the Uplink, keeps up.</li>
 * <li><b>Endings:</b> the reading done, the crack closes, every construct from it crumbles and the Stabilizer prints
 * the Fold Coordinates. Its strength gone, the crack snaps shut and the reading starts over. With no one near for
 * {@link #ABANDON} ticks, or the Stabilizer broken, the crack closes and the reading is lost.</li>
 * </ul>
 */
public class BreachStabilizerBlockEntity extends BlockEntity {
    /** Stellaris's Moon: the only place the Fold is near enough to reach. */
    public static final ResourceKey<Level> MOON = ResourceKey.create(Registries.DIMENSION, Identifier.fromNamespaceAndPath("stellaris", "moon"));
    public static final long OPEN_COST = 1_000_000_000L;
    public static final long UPKEEP = 250_000L;
    public static final long RESERVE = UPKEEP * 100;
    /** Five minutes. */
    public static final int READING = 5 * 60 * 20;
    public static final int STRENGTH = 20_000;
    public static final int WEAR = 10;
    public static final double WEAR_REACH = 4.0;
    /** How near players have to be to see the bars, be drained, and count as holding the Breach. */
    public static final int RADIUS = 32;
    public static final int DRAIN_RADIUS = 16;
    public static final int DRAIN_BLOCK = 2_000_000, DRAIN_ITEM = 1_000_000;
    public static final int FIRST_WAVE = 60, WAVE_EVERY = 600, MAX_ALIVE = 14;
    public static final int ABANDON = 600;
    /** The crack: over the Stabilizer, from {@link #CRACK_LOW} to {@link #CRACK_HIGH} blocks up, a block out each way. */
    public static final int CRACK_LOW = 3, CRACK_HIGH = 6;
    private static final int CONFIRM = 100;
    /** What each player wears or holds that Entropy drains: the armor slots, the off hand (the selected slot is added). */
    private static final int[] WORN = {36, 37, 38, 39, Inventory.SLOT_OFFHAND};
    private static final DustParticleOptions RIFT = new DustParticleOptions(0xA664EC, 1.6F);

    public enum Outcome {DONE, FAILED, LOST, BROKEN}

    private final Energy energy = new Energy();
    private long stored;
    private boolean open;
    private long breachId;
    private int progress;
    private float strength = STRENGTH;
    private int wave, nextWave, alone;
    private long received, rate;
    // Not saved: a Breach reloaded open is closed (see tick).
    private boolean live;
    private boolean powered = true;
    private @Nullable UUID rift;
    private @Nullable ServerBossEvent readingBar, strengthBar;
    private @Nullable UUID confirmer;
    private long confirmUntil;

    public BreachStabilizerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BREACH_STABILIZER.get(), pos, state);
    }

    public EnergyHandler energy() {
        return energy;
    }

    public boolean isOpen() {
        return open;
    }

    /** Whether the Stabilizer at {@code pos} holds open the Breach {@code id}: what its constructs and its crack check. */
    public static boolean holds(Level level, BlockPos pos, long id) {
        return level.isLoaded(pos) && level.getBlockEntity(pos) instanceof BreachStabilizerBlockEntity s && s.open && s.live && s.breachId == id;
    }

    private long capacity() {
        return open ? RESERVE : OPEN_COST + RESERVE;
    }

    private Vec3 crackMiddle() {
        return Vec3.atBottomCenterOf(getBlockPos()).add(0.0, CRACK_LOW, 0.0);
    }

    // --- Using it

    /** A player used it: its state, or, charged and ready, a warning; used again within five seconds, the Breach opens. */
    public void use(ServerLevel level, ServerPlayer player) {
        if (open) {
            player.sendSystemMessage(Component.translatable("message.eternalblade.breach.status.open",
                    progress * 100 / READING, Math.round(strength * 100 / STRENGTH)));
            return;
        }
        Component problem = problem(level);
        if (problem != null) {
            player.sendSystemMessage(problem);
            return;
        }
        long now = level.getGameTime();
        if (player.getUUID().equals(confirmer) && now <= confirmUntil) {
            confirmer = null;
            openBreach(level);
            return;
        }
        confirmer = player.getUUID();
        confirmUntil = now + CONFIRM;
        player.sendSystemMessage(Component.translatable("message.eternalblade.breach.confirm").withStyle(ChatFormatting.GOLD));
    }

    /** What keeps it from opening a crack now, if anything. */
    private @Nullable Component problem(ServerLevel level) {
        if (!level.dimension().equals(MOON)) return Component.translatable("message.eternalblade.breach.not_moon");
        if (!AdaWorkshop.atPad(level, getBlockPos())) return AdaWorkshop.offPad(level, getBlockPos());
        if (stored < OPEN_COST + RESERVE) {
            Component charge = Component.translatable("message.eternalblade.breach.status.charging",
                    Component.literal(Power.format(stored)).withStyle(ChatFormatting.AQUA), Component.literal(Power.format(OPEN_COST + RESERVE)),
                    Component.literal(Power.format(rate)).withStyle(ChatFormatting.AQUA));
            if (rate <= 0) return charge;
            return charge.copy().append(" ").append(Component.translatable("message.eternalblade.gate.status.time",
                    Power.time((OPEN_COST + RESERVE - stored) / rate)));
        }
        BlockPos pos = getBlockPos();
        for (BlockPos at : BlockPos.betweenClosed(pos.offset(-1, 1, -1), pos.offset(1, CRACK_HIGH, 1))) {
            BlockState state = level.getBlockState(at);
            if (!state.isAir() && !state.canBeReplaced()) {
                return Component.translatable("message.eternalblade.breach.blocked", at.getX(), at.getY(), at.getZ());
            }
        }
        return null;
    }

    private void openBreach(ServerLevel level) {
        stored -= OPEN_COST;
        open = true;
        live = true;
        breachId = Math.max(1, level.getGameTime());
        progress = 0;
        strength = STRENGTH;
        wave = 0;
        nextWave = FIRST_WAVE;
        alone = 0;
        powered = true;
        setChanged();
        setActive(level, true);
        BlockPos pos = getBlockPos();
        for (BlockPos at : BlockPos.betweenClosed(pos.offset(-1, 1, -1), pos.offset(1, CRACK_HIGH, 1))) {
            if (!level.getBlockState(at).isAir()) level.destroyBlock(at, false);
        }
        placeRift(level);
        Vec3 crack = crackMiddle().add(0.0, BreachRift.HEIGHT / 2, 0.0);
        level.playSound(null, crack.x, crack.y, crack.z, SoundEvents.END_PORTAL_SPAWN, SoundSource.HOSTILE, 3.0F, 0.6F);
        level.playSound(null, crack.x, crack.y, crack.z, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 2.0F, 0.7F);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, crack.x, crack.y, crack.z, 200, 1.2, 1.8, 1.2, 0.4);
        for (ServerPlayer player : near(level)) {
            title(player, Component.translatable("message.eternalblade.breach.title").withStyle(s -> s.withColor(0xB57BFF).withBold(true)),
                    Component.translatable("message.eternalblade.breach.subtitle"), 100);
            player.sendSystemMessage(Component.translatable("message.eternalblade.breach.opened").withStyle(ChatFormatting.LIGHT_PURPLE));
        }
        updateBars(level);
    }

    private void placeRift(ServerLevel level) {
        BreachRift crack = new BreachRift(level, getBlockPos(), breachId, crackMiddle());
        level.addFreshEntity(crack);
        rift = crack.getUUID();
    }

    private void setActive(ServerLevel level, boolean active) {
        BlockState state = getBlockState();
        if (state.hasProperty(BreachStabilizerBlock.ACTIVE) && state.getValue(BreachStabilizerBlock.ACTIVE) != active) {
            level.setBlock(getBlockPos(), state.setValue(BreachStabilizerBlock.ACTIVE, active), Block.UPDATE_ALL);
        }
    }

    // --- The siege

    public static void serverTick(Level level, BlockPos pos, BlockState state, BreachStabilizerBlockEntity stabilizer) {
        if (level instanceof ServerLevel server) stabilizer.tick(server);
    }

    private void tick(ServerLevel level) {
        boolean second = level.getGameTime() % 20 == 0;
        if (second) {
            rate = received / 20;
            received = 0;
        }
        if (!open) return;
        if (!live) {
            // Reloaded with its crack open: the Breach closed while the world was away.
            end(level, Outcome.LOST, true);
            return;
        }
        if (level.getGameTime() % 5 == 0) unmakeCrack(level);
        powered = stored >= UPKEEP;
        if (powered) {
            stored -= UPKEEP;
            progress++;
            setChanged();
        }
        if (--nextWave <= 0) {
            spawnWave(level);
            nextWave = WAVE_EVERY;
        }
        if (second) {
            List<ServerPlayer> near = near(level);
            alone = near.isEmpty() ? alone + 20 : 0;
            wear(level);
            drain(level, near);
            if (rift == null || level.getEntity(rift) == null) placeRift(level);
            updateBars(level);
        }
        if (progress >= READING) end(level, Outcome.DONE, false);
        else if (strength <= 0) end(level, Outcome.FAILED, false);
        else if (alone >= ABANDON) end(level, Outcome.LOST, false);
    }

    /** Players near enough to hold the Breach (and be drained by it). */
    private List<ServerPlayer> near(ServerLevel level) {
        Vec3 middle = Vec3.atCenterOf(getBlockPos());
        List<ServerPlayer> list = new ArrayList<>();
        for (ServerPlayer player : level.players()) {
            if (!player.isSpectator() && player.position().distanceToSqr(middle) <= RADIUS * RADIUS) list.add(player);
        }
        return list;
    }

    /** Whatever is put in the crack is unmade. */
    private void unmakeCrack(ServerLevel level) {
        BlockPos pos = getBlockPos();
        for (BlockPos at : BlockPos.betweenClosed(pos.offset(-1, CRACK_LOW, -1), pos.offset(1, CRACK_HIGH, 1))) {
            BlockState state = level.getBlockState(at);
            if (state.isAir() || state.getDestroySpeed(level, at) < 0) continue;
            level.sendParticles(RIFT, at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5, 12, 0.3, 0.3, 0.3, 0.0);
            level.destroyBlock(at, false);
        }
    }

    /** The next wave climbs out of the crack: more each time; Resonators once a third of the reading is done. */
    private void spawnWave(ServerLevel level) {
        wave++;
        int alive = constructs(level, 64).size();
        List<EntityType<? extends EntropyMonster>> called = new ArrayList<>();
        int resonators = progress >= READING * 2 / 3 ? 2 : progress >= READING / 3 ? 1 : 0;
        for (int i = 0; i < resonators; i++) called.add(ModEntities.RESONATOR.get());
        List<EntityType<? extends EntropyMonster>> walkers = List.of(ModEntities.ENTROPY_ZOMBIE.get(),
                ModEntities.ENTROPY_SKELETON.get(), ModEntities.ENTROPY_BLAZE.get());
        for (int i = 0; i < Math.min(2 + wave, 8); i++) called.add(walkers.get(level.getRandom().nextInt(walkers.size())));
        Vec3 crack = crackMiddle();
        for (EntityType<? extends EntropyMonster> type : called) {
            if (alive++ >= MAX_ALIVE) break;
            double x = crack.x + (level.getRandom().nextDouble() - 0.5) * 2.4, z = crack.z + (level.getRandom().nextDouble() - 0.5) * 2.4;
            EntropyMonster construct = type.create(level, EntitySpawnReason.MOB_SUMMONED);
            if (construct == null) continue;
            construct.snapTo(x, crack.y, z, level.getRandom().nextFloat() * 360.0F, 0.0F);
            construct.joinBreach(getBlockPos(), breachId);
            level.addFreshEntity(construct);
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, x, crack.y + 1.0, z, 40, 0.4, 1.0, 0.4, 0.3);
            level.sendParticles(RIFT, x, crack.y + 1.0, z, 20, 0.3, 1.0, 0.3, 0.0);
        }
        level.playSound(null, crack.x, crack.y + 2.0, crack.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 2.5F, 0.5F);
        level.playSound(null, crack.x, crack.y + 2.0, crack.z, SoundEvents.WITHER_AMBIENT, SoundSource.HOSTILE, 2.0F, 0.6F);
    }

    /** The constructs that came through this Breach, within {@code range} blocks. */
    private List<EntropyMonster> constructs(ServerLevel level, double range) {
        BlockPos pos = getBlockPos();
        return level.getEntitiesOfClass(EntropyMonster.class, new AABB(pos).inflate(range),
                m -> pos.equals(m.breach()) && m.breachId() == breachId);
    }

    /** Every construct within reach of it wears it down, whether or not it can touch it. */
    private void wear(ServerLevel level) {
        Vec3 middle = Vec3.atCenterOf(getBlockPos());
        int count = 0;
        for (EntropyMonster m : level.getEntitiesOfClass(EntropyMonster.class, new AABB(getBlockPos()).inflate(WEAR_REACH + 2.0),
                m -> m.isAlive() && !(m instanceof Entropy))) {
            if (m.position().add(0.0, m.getBbHeight() / 2, 0.0).distanceTo(middle) > WEAR_REACH + m.getBbWidth() / 2) continue;
            count++;
            m.swing(InteractionHand.MAIN_HAND);
            m.getLookControl().setLookAt(middle.x, middle.y, middle.z);
        }
        if (count == 0) return;
        strength = Math.max(0, strength - WEAR * count);
        setChanged();
        level.sendParticles(RIFT, middle.x, middle.y, middle.z, 6 * count, 0.4, 0.4, 0.4, 0.0);
        level.playSound(null, getBlockPos(), SoundEvents.DEEPSLATE_BRICKS_HIT, SoundSource.BLOCKS, 1.0F, 0.6F);
    }

    /** Entropy drinks the power from every machine near the crack, and from what the players near wear and hold. */
    private void drain(ServerLevel level, List<ServerPlayer> near) {
        BlockPos pos = getBlockPos();
        for (int cx = (pos.getX() - DRAIN_RADIUS) >> 4; cx <= (pos.getX() + DRAIN_RADIUS) >> 4; cx++) {
            for (int cz = (pos.getZ() - DRAIN_RADIUS) >> 4; cz <= (pos.getZ() + DRAIN_RADIUS) >> 4; cz++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) continue;
                for (BlockPos at : List.copyOf(chunk.getBlockEntitiesPos())) {
                    if (at.equals(pos) || !at.closerThan(pos, DRAIN_RADIUS)) continue;
                    EnergyHandler handler = level.getCapability(Capabilities.Energy.BLOCK, at, null);
                    if (handler != null && take(handler, DRAIN_BLOCK) > 0) {
                        level.sendParticles(RIFT, at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5, 3, 0.3, 0.3, 0.3, 0.0);
                    }
                }
            }
        }
        for (ServerPlayer player : near) {
            if (player.isCreative()) continue;
            int selected = player.getInventory().getSelectedSlot();
            for (int i = 0; i <= WORN.length; i++) {
                int slot = i < WORN.length ? WORN[i] : selected;
                if (player.getInventory().getItem(slot).isEmpty()) continue;
                EnergyHandler handler = ItemAccess.forPlayerSlot(player, slot).getCapability(Capabilities.Energy.ITEM);
                if (handler != null) take(handler, DRAIN_ITEM);
            }
        }
    }

    private static int take(EnergyHandler handler, int amount) {
        try (Transaction tx = Transaction.openRoot()) {
            int got = handler.extract(amount, tx);
            if (got > 0) tx.commit();
            return got;
        }
    }

    // --- The bars

    private void updateBars(ServerLevel level) {
        if (readingBar == null) {
            readingBar = new ServerBossEvent(UUID.randomUUID(), Component.empty(), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_10);
            strengthBar = new ServerBossEvent(UUID.randomUUID(), Component.translatable("message.eternalblade.breach.bar.strength"),
                    BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.PROGRESS);
        }
        int percent = progress * 100 / READING;
        readingBar.setName(Component.translatable(powered ? "message.eternalblade.breach.bar.reading" : "message.eternalblade.breach.bar.unpowered", percent));
        readingBar.setProgress(Math.min(1.0F, progress / (float) READING));
        strengthBar.setProgress(Math.max(0.0F, strength / STRENGTH));
        strengthBar.setColor(strength < STRENGTH / 4.0F ? BossEvent.BossBarColor.RED : BossEvent.BossBarColor.BLUE);
        List<ServerPlayer> near = near(level);
        for (ServerBossEvent bar : new ServerBossEvent[] {readingBar, strengthBar}) {
            for (ServerPlayer player : List.copyOf(bar.getPlayers())) {
                if (!near.contains(player)) bar.removePlayer(player);
            }
            for (ServerPlayer player : near) bar.addPlayer(player);
        }
    }

    private void removeBars() {
        if (readingBar != null) readingBar.removeAllPlayers();
        if (strengthBar != null) strengthBar.removeAllPlayers();
        readingBar = null;
        strengthBar = null;
    }

    private static void title(ServerPlayer player, Component title, Component subtitle, int ticks) {
        player.connection.send(new ClientboundSetTitlesAnimationPacket(10, ticks, 20));
        player.connection.send(new ClientboundSetSubtitleTextPacket(subtitle));
        player.connection.send(new ClientboundSetTitleTextPacket(title));
    }

    // --- Endings

    /** The crack closes, and everything that came through it crumbles. {@code quiet}: no one is told. */
    private void end(ServerLevel level, Outcome outcome, boolean quiet) {
        List<ServerPlayer> near = near(level);
        open = false;
        live = false;
        progress = 0;
        strength = STRENGTH;
        setChanged();
        if (outcome != Outcome.BROKEN) setActive(level, false);
        removeBars();
        if (rift != null) {
            Entity crack = level.getEntity(rift);
            if (crack != null) crack.discard();
            rift = null;
        }
        for (EntropyMonster construct : constructs(level, 96)) construct.crumble(level);
        Vec3 crack = crackMiddle().add(0.0, BreachRift.HEIGHT / 2, 0.0);
        level.sendParticles(RIFT, crack.x, crack.y, crack.z, 80, 1.0, 1.6, 1.0, 0.0);
        level.playSound(null, crack.x, crack.y, crack.z, SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), SoundSource.HOSTILE, 3.0F, 0.5F);
        if (quiet) return;
        switch (outcome) {
            case DONE -> {
                BlockPos pos = getBlockPos();
                ItemEntity card = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5,
                        new ItemStack(ModItems.FOLD_COORDINATES.get()), 0.0, 0.2, 0.0);
                card.setDefaultPickUpDelay();
                level.addFreshEntity(card);
                level.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 2.0F, 1.2F);
                level.playSound(null, pos, SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.BLOCKS, 1.5F, 0.8F);
                for (ServerPlayer player : near) {
                    title(player, Component.translatable("message.eternalblade.breach.done.title").withStyle(ChatFormatting.AQUA),
                            Component.translatable("message.eternalblade.breach.done.subtitle"), 80);
                }
                // The reading unseals the hatch to Ada's bunker, beside her burnt-out prototype.
                if (AdaWorkshop.unsealHatch(level)) {
                    for (ServerPlayer player : near) player.sendSystemMessage(Component.translatable("message.eternalblade.breach.hatch"));
                }
            }
            case FAILED -> {
                level.playSound(null, getBlockPos(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 1.5F, 0.8F);
                for (ServerPlayer player : near) {
                    title(player, Component.translatable("message.eternalblade.breach.failed.title").withStyle(ChatFormatting.RED),
                            Component.translatable("message.eternalblade.breach.failed.subtitle"), 80);
                }
            }
            case LOST, BROKEN -> {
                for (ServerPlayer player : near) {
                    player.sendSystemMessage(Component.translatable("message.eternalblade.breach." + (outcome == Outcome.LOST ? "lost" : "broken")));
                }
            }
        }
    }

    /** The Stabilizer is being broken: an open crack snaps shut. */
    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (open && level instanceof ServerLevel server) end(server, Outcome.BROKEN, false);
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        removeBars();
    }

    // --- For testing

    /** Fills it, so it can open a crack (or, open, so the reading has power). */
    public void fill() {
        stored = capacity();
        setChanged();
    }

    /** Finishes the reading now, as though the five minutes were up. */
    public void finishReading() {
        if (open) progress = READING;
    }

    // --- Power

    /** It takes FE up to what it holds the most of now, in a 64-bit count. Nothing can be taken back out. */
    private final class Energy extends SnapshotJournal<Long> implements EnergyHandler {
        @Override
        public long getAmountAsLong() {
            return stored;
        }

        @Override
        public long getCapacityAsLong() {
            return Math.max(stored, capacity());
        }

        @Override
        public int insert(int amount, TransactionContext transaction) {
            TransferPreconditions.checkNonNegative(amount);
            int accepted = (int) Math.min(amount, Math.max(0, capacity() - stored));
            if (accepted > 0) {
                updateSnapshots(transaction);
                stored += accepted;
            }
            return accepted;
        }

        @Override
        public int extract(int amount, TransactionContext transaction) {
            TransferPreconditions.checkNonNegative(amount);
            return 0;
        }

        @Override
        protected Long createSnapshot() {
            return stored;
        }

        @Override
        protected void revertToSnapshot(Long snapshot) {
            stored = snapshot;
        }

        @Override
        protected void onRootCommit(Long originalState) {
            if (stored != originalState) {
                received += stored - originalState;
                setChanged();
            }
        }
    }

    // --- Saving

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putLong("stored", stored);
        output.putBoolean("open", open);
        output.putLong("breach_id", breachId);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        stored = Math.max(0, input.getLongOr("stored", 0));
        open = input.getBooleanOr("open", false);
        breachId = input.getLongOr("breach_id", 0);
    }
}
