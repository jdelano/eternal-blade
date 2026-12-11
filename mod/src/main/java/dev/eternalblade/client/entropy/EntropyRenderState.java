package dev.eternalblade.client.entropy;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class EntropyRenderState extends LivingEntityRenderState {
    /** Ticks into a slam, partial ticks included; 0 when it isn't slamming. */
    public float slam;
}
