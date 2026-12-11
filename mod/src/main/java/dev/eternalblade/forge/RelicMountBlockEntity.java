package dev.eternalblade.forge;

import dev.eternalblade.registry.ModBlockEntities;
import dev.eternalblade.relic.Relic;
import dev.eternalblade.relic.RelicItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/** The Relic set in a Relic Mount, if any; clients get it too, to draw it on the mount's face. */
public class RelicMountBlockEntity extends BlockEntity {
    private ItemStack relic = ItemStack.EMPTY;

    public RelicMountBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.RELIC_MOUNT.get(), pos, state);
    }

    public ItemStack relic() {
        return relic;
    }

    /** Which Relic is mounted, or null. */
    public @Nullable Relic mounted() {
        return relic.getItem() instanceof RelicItem item ? item.relic() : null;
    }

    public void setRelic(ItemStack stack) {
        relic = stack;
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level != null && !relic.isEmpty()) {
            Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, relic);
            relic = ItemStack.EMPTY;
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (!relic.isEmpty()) output.store("relic", ItemStack.CODEC, relic);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        relic = input.read("relic", ItemStack.CODEC).orElse(ItemStack.EMPTY);
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }
}
