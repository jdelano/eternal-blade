package dev.eternalblade.registry;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.breach.BreachRift;
import dev.eternalblade.entity.ArcBlade;
import dev.eternalblade.entropy.Entropy;
import dev.eternalblade.entropy.EntropyBlaze;
import dev.eternalblade.entropy.EntropyBolt;
import dev.eternalblade.entropy.EntropySkeleton;
import dev.eternalblade.entropy.EntropyStone;
import dev.eternalblade.entropy.EntropyZombie;
import dev.eternalblade.entropy.ResonantArc;
import dev.eternalblade.entropy.Resonator;
import dev.eternalblade.fold.Ada;
import dev.eternalblade.fold.FoldCrystal;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@EventBusSubscriber(modid = EternalBlade.MODID)
public final class ModEntities {
    public static final DeferredRegister.Entities ENTITIES = DeferredRegister.createEntities(EternalBlade.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<ArcBlade>> ARC_BLADE = ENTITIES.registerEntityType("arc_blade",
            ArcBlade::new, MobCategory.MISC, builder -> builder.sized(0.5F, 0.5F).noSave().noSummon().noLootTable().fireImmune()
                    .clientTrackingRange(8).updateInterval(10));

    // Entropy's creatures. None spawns on its own yet: spawn eggs and /summon only.
    public static final DeferredHolder<EntityType<?>, EntityType<EntropyZombie>> ENTROPY_ZOMBIE = ENTITIES.registerEntityType(
            "entropy_zombie", EntropyZombie::new, MobCategory.MONSTER, builder -> builder.sized(0.6F, 1.95F).eyeHeight(1.74F)
                    .clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<EntropySkeleton>> ENTROPY_SKELETON = ENTITIES.registerEntityType(
            "entropy_skeleton", EntropySkeleton::new, MobCategory.MONSTER, builder -> builder.sized(0.6F, 1.99F).eyeHeight(1.74F)
                    .clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<EntropyBlaze>> ENTROPY_BLAZE = ENTITIES.registerEntityType(
            "entropy_blaze", EntropyBlaze::new, MobCategory.MONSTER, builder -> builder.sized(0.6F, 1.8F).fireImmune()
                    .clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<Resonator>> RESONATOR = ENTITIES.registerEntityType(
            "resonator", Resonator::new, MobCategory.MONSTER, builder -> builder.sized(0.9F, 2.7F).eyeHeight(2.25F).fireImmune()
                    .clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<Entropy>> ENTROPY = ENTITIES.registerEntityType(
            "entropy", Entropy::new, MobCategory.MONSTER, builder -> builder.sized(4.5F, 8.0F).eyeHeight(7.0F).fireImmune()
                    .clientTrackingRange(16));
    public static final DeferredHolder<EntityType<?>, EntityType<EntropyBolt>> ENTROPY_BOLT = ENTITIES.registerEntityType(
            "entropy_bolt", EntropyBolt::new, MobCategory.MISC, builder -> builder.sized(0.3125F, 0.3125F).noLootTable()
                    .clientTrackingRange(4).updateInterval(10));
    public static final DeferredHolder<EntityType<?>, EntityType<ResonantArc>> RESONANT_ARC = ENTITIES.registerEntityType(
            "resonant_arc", ResonantArc::new, MobCategory.MISC, builder -> builder.sized(0.75F, 0.75F).noLootTable().fireImmune()
                    .clientTrackingRange(8).updateInterval(10));

    public static final DeferredHolder<EntityType<?>, EntityType<EntropyStone>> ENTROPY_STONE = ENTITIES.registerEntityType(
            "entropy_stone", EntropyStone::new, MobCategory.MISC, builder -> builder.sized(0.75F, 0.75F).noLootTable().fireImmune()
                    .clientTrackingRange(8).updateInterval(2));

    /** The crack a Breach Stabilizer holds open into the Fold (see dev.eternalblade.breach). */
    public static final DeferredHolder<EntityType<?>, EntityType<BreachRift>> BREACH_RIFT = ENTITIES.registerEntityType(
            "breach_rift", BreachRift::new, MobCategory.MISC, builder -> builder.sized(BreachRift.WIDTH, BreachRift.HEIGHT).noLootTable()
                    .fireImmune().clientTrackingRange(16).updateInterval(Integer.MAX_VALUE));
    /** The Fold's crystals, on its towers: they hold up Entropy's shield (see dev.eternalblade.fold.FoldArena). */
    public static final DeferredHolder<EntityType<?>, EntityType<FoldCrystal>> FOLD_CRYSTAL = ENTITIES.registerEntityType(
            "fold_crystal", FoldCrystal::new, MobCategory.MISC, builder -> builder.sized(2.0F, 2.0F).noLootTable().fireImmune()
                    .clientTrackingRange(16).updateInterval(Integer.MAX_VALUE));
    /** Ada Vane, asleep in her stasis cell in the Fold until it opens (see dev.eternalblade.fold.Ada). */
    public static final DeferredHolder<EntityType<?>, EntityType<Ada>> ADA = ENTITIES.registerEntityType(
            "ada", Ada::new, MobCategory.MISC, builder -> builder.sized(0.6F, 1.8F).eyeHeight(1.62F).noLootTable().fireImmune()
                    .noSummon().clientTrackingRange(10));

    @SubscribeEvent
    public static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(ENTROPY_ZOMBIE.get(), EntropyZombie.createAttributes().build());
        event.put(ENTROPY_SKELETON.get(), EntropySkeleton.createAttributes().build());
        event.put(ENTROPY_BLAZE.get(), EntropyBlaze.createAttributes().build());
        event.put(RESONATOR.get(), Resonator.createAttributes().build());
        event.put(ENTROPY.get(), Entropy.createAttributes().build());
        event.put(ADA.get(), Ada.createAttributes().build());
    }

    private ModEntities() {}
}
