package dev.eternalblade.client.entropy;

import dev.eternalblade.EternalBlade;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The model layers of Entropy's creatures, and where their textures are. */
public final class EntropyModels {
    public static final ModelLayerLocation ZOMBIE = layer("entropy_zombie");
    public static final ModelLayerLocation SKELETON = layer("entropy_skeleton");
    public static final ModelLayerLocation BLAZE = layer("entropy_blaze");
    public static final ModelLayerLocation RESONATOR = layer("resonator");
    public static final ModelLayerLocation ENTROPY = layer("entropy");
    public static final ModelLayerLocation STONE = layer("entropy_stone");
    /** Entropy's model grown a little all round, for the shield crawling over it in the Fold. */
    public static final ModelLayerLocation SHIELD = new ModelLayerLocation(EternalBlade.id("entropy"), "shield");

    private EntropyModels() {}

    public static void register(EntityRenderersEvent.RegisterLayerDefinitions event) {
        for (ModelLayerLocation layer : new ModelLayerLocation[] {ZOMBIE, SKELETON, BLAZE, RESONATOR, ENTROPY, STONE}) {
            event.registerLayerDefinition(layer, () -> Geometry.load(layer.model().getPath()));
        }
        event.registerLayerDefinition(SHIELD, () -> Geometry.load("entropy", 0.75F));
    }

    public static Identifier texture(String name) {
        return EternalBlade.id("textures/entity/entropy/" + name + ".png");
    }

    static Identifier glow(String name) {
        return EternalBlade.id("textures/entity/entropy/" + name + "_glow.png");
    }

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(EternalBlade.id(name), "main");
    }
}
