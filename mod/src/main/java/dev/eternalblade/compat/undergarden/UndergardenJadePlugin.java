package dev.eternalblade.compat.undergarden;

import java.util.List;
import java.util.function.Predicate;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.registries.DeferredItem;
import quek.undergarden.Undergarden;
import quek.undergarden.entity.animal.MysteriousPot;
import quek.undergarden.registry.UGBlocks;
import quek.undergarden.registry.UGItems;
import quek.undergarden.registry.UGTags;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.harvest.SimpleToolTier;
import snownee.jade.api.harvest.ToolTier;
import snownee.jade.api.harvest.ToolType;

/**
 * The Undergarden 0.9.8's own Jade plugin, on Jade's current API. Theirs was written for an older Jade: it builds on
 * two harvest classes ({@code ToolHandler}, {@code SimpleToolHandler}) that Jade 26.1 no longer has, so the class
 * can't even load. The pack switches it off in {@code config/jade/disabled_plugins.json}, and this does its two jobs:
 * <ul>
 *     <li>A Mysterious Pot that's lying still passes for the Depthrock Pot it imitates, so Jade doesn't give it away.</li>
 *     <li>Blocks that only a forgotten tool can mine (dreadrock and its kin, rogdoric ancient root) show the forgotten
 *     tool that mines them, where Jade would otherwise show no tool at all.</li>
 * </ul>
 * Jade loads it only with The Undergarden present ({@link WailaPlugin}'s value is the mod it needs).
 */
@WailaPlugin("undergarden")
public class UndergardenJadePlugin implements IWailaPlugin {
    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.addRayTraceCallback((hit, accessor, original) -> {
            if (accessor instanceof EntityAccessor entityAccessor
                    && entityAccessor.getEntity() instanceof MysteriousPot pot && !pot.isActive()) {
                return registration.blockAccessor()
                        .level(entityAccessor.getLevel())
                        .hit(new BlockHitResult(hit.getLocation(), pot.getNearestViewDirection(), pot.blockPosition(), false))
                        .blockState(UGBlocks.DEPTHROCK_POT.get().defaultBlockState())
                        .build();
            }
            return accessor;
        });

        registration.addHarvestPlugin(registry -> {
            // As The Undergarden's own: a tool type of its own, undergarden:forgotten, which skips blocks that break
            // instantly.
            ToolType forgotten = registry.type(Undergarden.prefix("forgotten"), true);
            for (DeferredItem<? extends Item> tool : List.of(UGItems.FORGOTTEN_PICKAXE, UGItems.FORGOTTEN_AXE,
                    UGItems.FORGOTTEN_SHOVEL, UGItems.FORGOTTEN_HOE)) {
                ItemStack stack = new ItemStack(tool.get());
                Predicate<BlockState> mines = SimpleToolTier.isEffectiveTool(stack);
                forgotten.addTier(ToolTier.of(BuiltInRegistries.ITEM.getKey(tool.get()), stack,
                        state -> state.is(UGTags.Blocks.NEEDS_FORGOTTEN_TOOL) && mines.test(state)));
            }
        });
    }
}
