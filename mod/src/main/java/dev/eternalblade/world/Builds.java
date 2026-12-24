package dev.eternalblade.world;

import dev.eternalblade.EternalBlade;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/**
 * Builds the story's structures: if something goes wrong partway (another mod's block, say), it tries again, over what's
 * there. If it still can't, the world's operators are told, and how to put it right, and the game goes on.
 */
public final class Builds {
    private static final int TRIES = 3;

    private Builds() {}

    /**
     * Runs {@code build}, a few times if need be; returns whether it worked. {@code what} is the structure's name and
     * {@code fix} what an operator can do without it, a sentence each way: "the town of Ashford", "/… here builds …".
     */
    public static boolean run(ServerLevel level, String what, BlockPos at, String fix, Runnable build) {
        for (int i = 1; i <= TRIES; i++) {
            try {
                build.run();
                return true;
            } catch (RuntimeException e) {
                EternalBlade.LOGGER.error("Couldn't build {} at {} (try {} of {})", what, at.toShortString(), i, TRIES, e);
            }
        }
        Component message = Component.literal("Eternal Blade couldn't build " + what + " at " + at.toShortString()
                + " (the game's log says why). " + fix);
        for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
            if (level.getServer().getPlayerList().isOp(player.nameAndId())) player.sendSystemMessage(message);
        }
        return false;
    }
}
