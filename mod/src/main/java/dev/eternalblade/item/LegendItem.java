package dev.eternalblade.item;

import dev.eternalblade.client.ClientHooks;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * The Legend of the Meridian, the book every player starts with (see {@link dev.eternalblade.story.Intro}). Using it
 * opens it as a book, its pages lang entries ({@code journal.eternalblade.legend.<page>}), as the journals' are;
 * using it while sneaking shows the telling again, the title cards a player sees the first time they join.
 */
public class LegendItem extends JournalItem {
    public LegendItem(Properties properties) {
        super("legend", properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!player.isShiftKeyDown()) return super.use(level, player, hand);
        if (level.isClientSide()) {
            ClientHooks.openIntro();
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResult.SUCCESS;
    }
}
