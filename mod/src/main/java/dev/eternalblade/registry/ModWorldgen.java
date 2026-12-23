package dev.eternalblade.registry;

import com.mojang.serialization.MapCodec;
import dev.eternalblade.EternalBlade;
import dev.eternalblade.fold.Clearing;
import dev.eternalblade.fold.OuterRuin;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** What the Outer Fold's terrain and ruins are made with (tools/gen/outer_fold.py writes the data that uses them). */
public final class ModWorldgen {
    private static final DeferredRegister<MapCodec<? extends DensityFunction>> DENSITY_FUNCTIONS =
            DeferredRegister.create(Registries.DENSITY_FUNCTION_TYPE, EternalBlade.MODID);
    private static final DeferredRegister<StructureType<?>> STRUCTURES = DeferredRegister.create(Registries.STRUCTURE_TYPE, EternalBlade.MODID);
    private static final DeferredRegister<StructurePieceType> PIECES = DeferredRegister.create(Registries.STRUCTURE_PIECE, EternalBlade.MODID);

    public static final DeferredHolder<StructureType<?>, StructureType<OuterRuin>> OUTER_RUIN =
            STRUCTURES.register("outer_ruin", () -> () -> OuterRuin.CODEC);
    public static final DeferredHolder<StructurePieceType, StructurePieceType> OUTER_RUIN_PIECE =
            PIECES.register("outer_ruin", () -> (StructurePieceType.StructureTemplateType) OuterRuin.Piece::new);

    static {
        DENSITY_FUNCTIONS.register("clearing", () -> Clearing.CODEC);
    }

    private ModWorldgen() {}

    public static void register(IEventBus modBus) {
        DENSITY_FUNCTIONS.register(modBus);
        STRUCTURES.register(modBus);
        PIECES.register(modBus);
    }
}
