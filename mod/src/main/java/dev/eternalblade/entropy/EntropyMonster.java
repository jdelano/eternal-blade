package dev.eternalblade.entropy;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/**
 * A creature Entropy made: the stone-split Entropy Zombie, Skeleton and Blaze, the flying Resonator, and Entropy's own
 * body. They're allies: their bolts and arcs pass through one another, and none of them turns on another.
 */
public abstract class EntropyMonster extends Monster {
    protected EntropyMonster(EntityType<? extends EntropyMonster> type, Level level) {
        super(type, level);
    }

    @Override
    protected boolean considersEntityAsAlly(Entity other) {
        return other instanceof EntropyMonster || super.considersEntityAsAlly(other);
    }
}
