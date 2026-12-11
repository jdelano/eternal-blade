package dev.eternalblade.client.fold;

import net.minecraft.client.renderer.entity.state.HumanoidRenderState;

/**
 * Ada, drawn: asleep in her cell, or awake with her eyes open. A humanoid's state, not a player's: the game draws every
 * player's state (AvatarRenderState) with its own player renderer and skin, whatever entity it came from.
 */
public class AdaRenderState extends HumanoidRenderState {
    /** Still in stasis: frozen in her sleeping pose. */
    public boolean asleep;
    public boolean eyesClosed;
}
