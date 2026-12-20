package dev.eternalblade.mixin.compat.pylons;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.eternalblade.mixin.compat.neoforge.SimpleEnergyHandlerAccessor;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import net.permutated.pylons.machines.base.PylonEnergyStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Pylons 6.0.1: with power on (the pack's {@code harvesterRequiresPower}), the Harvester Pylon never works. Its energy
 * store lets nothing out, so cables can't drain it, but the harvester takes its own power per block through that same
 * {@code extract}, gets nothing, and shows "Not enough power." with a full buffer. Here the harvester's own draw may
 * take what's stored; anything else still can't.
 */
@Pseudo
@Mixin(targets = "net.permutated.pylons.machines.harvester.HarvesterPylonTile")
public abstract class HarvesterPylonTileMixin {
    @WrapOperation(method = "consumeInputs", at = @At(value = "INVOKE",
            target = "Lnet/permutated/pylons/machines/base/PylonEnergyStorage;extract(ILnet/neoforged/neoforge/transfer/transaction/TransactionContext;)I"))
    private int eternalblade$drawOwnPower(PylonEnergyStorage storage, int amount, TransactionContext transaction, Operation<Integer> original) {
        SimpleEnergyHandlerAccessor limits = (SimpleEnergyHandlerAccessor) (Object) storage;
        int max = limits.eternalblade$getMaxExtract();
        limits.eternalblade$setMaxExtract(Integer.MAX_VALUE);
        try {
            return original.call(storage, amount, transaction);
        } finally {
            limits.eternalblade$setMaxExtract(max);
        }
    }
}
