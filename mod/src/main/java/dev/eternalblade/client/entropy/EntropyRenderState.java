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
    /** How far it runs on along the floor from there; 0 if it doesn't. */
    public float beamRun;
    /** Whether its crystals shield it, in the Fold. */
    public boolean shielded;
    /** Ticks into the finishing move it's falling to (fold.Finisher), partial ticks included; -1 if it isn't. */
    public float finisher = -1.0F;
    /** How far through coming apart it is in the finishing move, from 0 to 1. */
    public float dissolve;

    /** Ticks into {@code attack}, or -1 if that isn't the one under way. */
    public float tickOf(int attack) {
        return this.attack == attack ? attackTick : -1.0F;
    }
}
