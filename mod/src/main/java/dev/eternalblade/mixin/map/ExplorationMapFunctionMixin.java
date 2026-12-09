package dev.eternalblade.mixin.map;

import dev.eternalblade.map.MapChart;
import dev.eternalblade.map.MapCharting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.ExplorationMapFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Explorer maps in loot are charted later, a little each tick, instead of while the chest opens. See {@link MapCharting}. */
@Mixin(ExplorationMapFunction.class)
public abstract class ExplorationMapFunctionMixin {
    @Shadow @Final private TagKey<Structure> destination;
    @Shadow @Final private Holder<MapDecorationType> mapDecoration;
    @Shadow @Final private byte zoom;
    @Shadow @Final private int searchRadius;
    @Shadow @Final private boolean skipKnownStructures;

    @Inject(method = "run", at = @At("HEAD"), cancellable = true)
    private void eternalblade$chartWhenHeld(ItemStack stack, LootContext context, CallbackInfoReturnable<ItemStack> cir) {
        if (!stack.is(Items.MAP)) return;
        Vec3 origin = context.getOptionalParameter(LootContextParams.ORIGIN);
        if (origin == null) return;
        ServerLevel level = context.getLevel();
        MapChart chart = new MapChart(destination, level.dimension(), BlockPos.containing(origin), searchRadius,
                skipKnownStructures, zoom, mapDecoration, level.getRandom().nextInt());
        cir.setReturnValue(MapCharting.stamp(stack, chart));
    }
}
