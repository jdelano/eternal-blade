package dev.eternalblade.block.entity;

import dev.eternalblade.block.WaygateSocketBlock;
import dev.eternalblade.halcyon.Halcyon;
import dev.eternalblade.halcyon.WaygateAssembly;
import dev.eternalblade.halcyon.WaygateCollapse;
import dev.eternalblade.halcyon.WaygateRing;
import dev.eternalblade.registry.ModBlockEntities;
import dev.eternalblade.registry.ModBlocks;
import java.text.NumberFormat;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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
 * A Waygate Core's charge, and whether its ring is open. Set on a socket, it first has the broken ring pull itself back
 * together ({@link WaygateAssembly}). It takes power on any side, as fast as it comes. Once full it opens the ring; the
 * open ring draws {@link #UPKEEP} FE a tick, and closes when the charge runs out.
 *
 * <p>Take it off its socket and the ring falls back into ruin ({@link WaygateCollapse}).
 *
 * <p>Halcyon's own Waygate only lets people in, and its socket is burned out, so a core there does nothing.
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
        // A ring with pieces missing pulls itself together first (checked once a second), and opens only once whole.
        if (WaygateAssembly.busy(server, ring) || WaygateCollapse.busy(server, ring)) return;
        if (level.getGameTime() % 20 == 0 && !ring.gaps().isEmpty()) {
            WaygateAssembly.start(server, ring);
            return;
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
        } else if (stored >= CAPACITY && ring.gaps().isEmpty()) {
            core.setOpen(server, ring, true);
        }
    }

    /** Just set down by player (if a player set it down): the ring starts pulling itself together, and they're told. */
    public void placed(ServerLevel level, @Nullable ServerPlayer player) {
        WaygateRing ring = Halcyon.is(level) ? null : ring(level, worldPosition);
        boolean broken = ring != null && !ring.gaps().isEmpty();
        if (broken) WaygateAssembly.start(level, ring);
        if (player != null) {
            player.sendOverlayMessage(broken ? Component.translatable("message.eternalblade.waygate_repaired",
                    NumberFormat.getIntegerInstance(Locale.ROOT).format(CAPACITY)) : status());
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

    /** Closes the ring a core at pos drove, once the core is gone, and brings it down. */
    public static void collapseRingAt(ServerLevel level, BlockPos core) {
        if (Halcyon.is(level)) return;
        WaygateRing ring = ring(level, core);
        if (ring == null) return;
        ring.close();
        WaygateCollapse.start(level, ring);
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
        output.putBoolean("open", open);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        energy.deserialize(input);
        open = input.getBooleanOr("open", false);
    }
}
