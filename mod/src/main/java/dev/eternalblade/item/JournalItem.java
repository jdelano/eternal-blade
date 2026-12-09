package dev.eternalblade.item;

import dev.eternalblade.client.ClientHooks;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * An engineer's journal. Using it opens it as a book. Its pages are lang entries,
 * {@code journal.eternalblade.<journal id>.<page>} from page 1 on, so they can be edited (and translated) without
 * touching code.
 */
public class JournalItem extends LoreItem {
    private final String journalId;

    public JournalItem(String journalId, Properties properties) {
        super(properties);
        this.journalId = journalId;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) {
            ClientHooks.openJournal(journalId);
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResult.SUCCESS;
    }
}
