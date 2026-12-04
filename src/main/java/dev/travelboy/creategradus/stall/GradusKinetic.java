package dev.travelboy.creategradus.stall;

/** Added to Create's {@code KineticBlockEntity} by a mixin. */
public interface GradusKinetic {
	/** Why this block's network is stalled by a tier limit, or null. Synced to clients. */
	StallReason gradus$stall();
}
