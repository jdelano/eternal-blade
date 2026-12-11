package dev.eternalblade.client.fold;

import net.minecraft.client.renderer.entity.state.AvatarRenderState;

/** Ada, drawn: a player's figure; asleep in her cell, or awake with her eyes open. */
public class AdaRenderState extends AvatarRenderState {
    /** Still in stasis: frozen in her sleeping pose. */
    public boolean asleep;
    public boolean eyesClosed;
}
