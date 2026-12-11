package dev.eternalblade.client.entropy;

import dev.eternalblade.entropy.Entropy;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.phys.Vec3;

public class EntropyRenderState extends LivingEntityRenderState {
    /** The attack under way ({@link Entropy#SLAM} and so on), and ticks into it, partial ticks included. */
    public int attack;
    public float attackTick;
    /** The world's game time, partial ticks included: where the circling stones are (Entropy.stoneOnModel). */
    public double time;
    /** Which stones are thrown: bit i for stone i. */
    public int thrownStones;
    public boolean handOut;
    /** Where the hand's middle is while it's out, from its feet, in blocks. */
    public Vec3 handOffset = Vec3.ZERO;
    public Vec3 beamDirection = new Vec3(0.0, 0.0, 1.0);
    /** How far the beam reaches; 0 when it isn't shining. */
    public float beamLength;
    /** Whether its crystals shield it, in the Fold. */
    public boolean shielded;

    /** Ticks into {@code attack}, or -1 if that isn't the one under way. */
    public float tickOf(int attack) {
        return this.attack == attack ? attackTick : -1.0F;
    }
}
