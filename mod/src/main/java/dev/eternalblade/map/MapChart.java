package dev.eternalblade.map;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;

/**
 * The search an explorer map from loot still has to make: the {@code exploration_map} loot function's settings, and
 * where the loot was rolled. {@code nonce} keeps two maps from the same chest from stacking.
 */
public record MapChart(TagKey<Structure> destination, ResourceKey<Level> dimension, BlockPos origin, int searchRadius,
                       boolean skipKnown, byte zoom, Holder<MapDecorationType> decoration, int nonce) {
    public static final Codec<MapChart> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            TagKey.codec(Registries.STRUCTURE).fieldOf("destination").forGetter(MapChart::destination),
            Level.RESOURCE_KEY_CODEC.fieldOf("dimension").forGetter(MapChart::dimension),
            BlockPos.CODEC.fieldOf("origin").forGetter(MapChart::origin),
            Codec.INT.fieldOf("search_radius").forGetter(MapChart::searchRadius),
            Codec.BOOL.fieldOf("skip_known").forGetter(MapChart::skipKnown),
            Codec.BYTE.fieldOf("zoom").forGetter(MapChart::zoom),
            MapDecorationType.CODEC.fieldOf("decoration").forGetter(MapChart::decoration),
            Codec.INT.fieldOf("nonce").forGetter(MapChart::nonce)
    ).apply(instance, MapChart::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, MapChart> STREAM_CODEC = ByteBufCodecs.fromCodecWithRegistries(CODEC);
}
