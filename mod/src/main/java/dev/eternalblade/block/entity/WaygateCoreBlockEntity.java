package dev.eternalblade.block.entity;

import dev.eternalblade.block.WaygateSocketBlock;
import dev.eternalblade.halcyon.Halcyon;
import dev.eternalblade.halcyon.WaygateRing;
import dev.eternalblade.registry.ModBlockEntities;
import dev.eternalblade.registry.ModBlocks;
import java.text.NumberFormat;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import org.jspecify.annotations.Nullable;

/**
 * A Waygate Core's charge, and whether its ring is open. It takes power on any side, as fast as it comes. Once full it
 * opens the ring; the open ring draws {@link #UPKEEP} FE a tick, and closes when the charge runs out.
 *
 * <p>Halcyon's own Waygate is always open, from the Meridian's side, so a core there does nothing.
 */
public class WaygateCoreBlockEntity extends BlockEntity {
    public static final int CAPACITY = 5_000_000;
    public static final int UPKEEP = 50_000;

    private final SimpleEnergyHandler energy = new SimpleEnergyHandler(CAPACITY, CAPACITY, 0) {
        @Override
        protected void onEnergyChanged(int previousAmount) {
            setChanged();
        }
    };
    private boolean repaired;
    private boolean open;

    public WaygateCoreBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WAYGATE_CORE.get(), pos, state);
    }

    public EnergyHandler energy() {
        return energy;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, WaygateCoreBlockEntity core) {
        if (!(level instanceof ServerLevel server) || Halcyon.is(level)) return;
        WaygateRing ring = ring(server, pos);
        if (ring == null) {
            if (core.open) core.setOpen(server, null, false);
            return;
        }
        if (!core.repaired) {
            ring.repair();
            core.repaired = true;
            core.setChanged();
            level.playSound(null, pos, SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.BLOCKS, 1.5f, 0.6f);
        }
        int stored = core.energy.getAmountAsInt();
        if (core.open) {
            if (stored >= UPKEEP) {
                core.energy.set(stored - UPKEEP);
                // Keep the light whole, should anything have broken into it.
                if (level.getGameTime() % 40 == 0) ring.open();
            } else {
                core.energy.set(0);
                core.setOpen(server, ring, false);
            }
        } else if (stored >= CAPACITY) {
            core.setOpen(server, ring, true);
        }
    }

    private void setOpen(ServerLevel level, @Nullable WaygateRing ring, boolean open) {
        this.open = open;
        setChanged();
        if (ring != null) {
            if (open) ring.open();
            else ring.close();
        }
        level.playSound(null, worldPosition, open ? SoundEvents.BEACON_ACTIVATE : SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 2.0f, 0.7f);
    }

    /** The ring this core drives: the one beside the socket it sits on, or null if it isn't on a socket. */
    private static @Nullable WaygateRing ring(ServerLevel level, BlockPos core) {
        BlockState socket = level.getBlockState(core.below());
        if (!socket.is(ModBlocks.WAYGATE_SOCKET.get())) return null;
        return WaygateRing.forSocket(level, core.below(), socket.getValue(WaygateSocketBlock.FACING));
    }

    /** Closes the ring a core at pos drove, once the core is gone. */
    public static void closeRingAt(ServerLevel level, BlockPos core) {
        if (Halcyon.is(level)) return;
        WaygateRing ring = ring(level, core);
        if (ring != null) ring.close();
    }

    public Component status() {
        NumberFormat format = NumberFormat.getIntegerInstance(Locale.ROOT);
        String charge = format.format(energy.getAmountAsInt()), capacity = format.format(CAPACITY), upkeep = format.format(UPKEEP);
        if (level != null && Halcyon.is(level)) return Component.translatable("message.eternalblade.waygate_halcyon");
        if (level instanceof ServerLevel server && ring(server, worldPosition) == null) {
            return Component.translatable("message.eternalblade.waygate_no_socket");
        }
        return Component.translatable(open ? "message.eternalblade.waygate_open" : "message.eternalblade.waygate_charging",
                charge, capacity, upkeep);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        energy.serialize(output);
        output.putBoolean("repaired", repaired);
        output.putBoolean("open", open);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        energy.deserialize(input);
        repaired = input.getBooleanOr("repaired", false);
        open = input.getBooleanOr("open", false);
    }
}
