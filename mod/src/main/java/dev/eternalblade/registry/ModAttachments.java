package dev.eternalblade.registry;

import dev.eternalblade.EternalBlade;
import com.mojang.serialization.Codec;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, EternalBlade.MODID);

    /**
     * On a player: the Mining Teleporter they last left by, so the one in the mining dimension sends them back to it.
     * See {@link dev.eternalblade.world.MiningDimension}. Only meaningful when the player has it.
     */
    public static final Supplier<AttachmentType<GlobalPos>> MINING_RETURN = ATTACHMENTS.register("mining_return",
            () -> AttachmentType.builder(() -> GlobalPos.of(Level.OVERWORLD, BlockPos.ZERO))
                    .serialize(GlobalPos.MAP_CODEC).copyOnDeath().build());

    /**
     * On a player: where they were when they went into the Fold, so walking back out through Ada's lock takes them
     * there. See {@link dev.eternalblade.fold.Fold}. Only meaningful when the player has it.
     */
    public static final Supplier<AttachmentType<GlobalPos>> FOLD_RETURN = ATTACHMENTS.register("fold_return",
            () -> AttachmentType.builder(() -> GlobalPos.of(Level.OVERWORLD, BlockPos.ZERO))
                    .serialize(GlobalPos.MAP_CODEC).copyOnDeath().build());

    /**
     * On a player in the Fold: the controller of the Fold Gate they came through, so the Fold throws them out when it
     * collapses. See {@link dev.eternalblade.fold.Fold}. Lost on death: they respawn at home.
     */
    public static final Supplier<AttachmentType<GlobalPos>> FOLD_GATE = ATTACHMENTS.register("fold_gate",
            () -> AttachmentType.builder(() -> GlobalPos.of(Level.OVERWORLD, BlockPos.ZERO))
                    .serialize(GlobalPos.MAP_CODEC).build());

    /**
     * On a player: they've been given The Legend of the Meridian and shown its telling, so both happen once, the first
     * time they join. See {@link dev.eternalblade.story.Intro}. Kept through death.
     */
    public static final Supplier<AttachmentType<Boolean>> INTRO_SEEN = ATTACHMENTS.register("intro_seen",
            () -> AttachmentType.builder(() -> false).serialize(Codec.BOOL.fieldOf("seen")).copyOnDeath().build());

    /**
     * On a player: the furthest story chapter they've reached (0 the prologue, 1 to 9, 10 the finale and after), which the
     * quest book sets as each chapter opens. Chests roll for it: see {@link dev.eternalblade.story.Chapters}. Kept
     * through death.
     */
    public static final Supplier<AttachmentType<Integer>> CHAPTER = ATTACHMENTS.register("chapter",
            () -> AttachmentType.builder(() -> 0).serialize(Codec.INT.fieldOf("chapter")).copyOnDeath().build());

    /**
     * On a player: what they've unlocked for chests, the items a chapter's quests ask for that they've held. See
     * {@link dev.eternalblade.story.Unlocks}. Kept through death.
     */
    public static final Supplier<AttachmentType<dev.eternalblade.story.Unlocks.Held>> UNLOCKS = ATTACHMENTS.register("unlocks",
            () -> AttachmentType.builder(() -> dev.eternalblade.story.Unlocks.Held.NONE)
                    .serialize(dev.eternalblade.story.Unlocks.Held.CODEC).copyOnDeath().build());

    /**
     * On a player: the game time their Last Breath Locket can save them again. Kept through death, so dying doesn't bring
     * it back sooner (John's call), and sent to their own game for its timer ({@link dev.eternalblade.client.LocketHud}).
     * See {@link dev.eternalblade.relic.RelicEvents#locketLeft}.
     */
    public static final Supplier<AttachmentType<Long>> LOCKET_READY = ATTACHMENTS.register("locket_ready",
            () -> AttachmentType.builder(() -> 0L).serialize(Codec.LONG.fieldOf("ready")).copyOnDeath()
                    .sync((holder, to) -> holder == to, ByteBufCodecs.VAR_LONG).build());

    private ModAttachments() {}
}
