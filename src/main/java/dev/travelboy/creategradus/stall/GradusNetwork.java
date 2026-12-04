package dev.travelboy.creategradus.stall;

/** Added to Create's {@code KineticNetwork} by a mixin. */
public interface GradusNetwork {
	/** Why this network is stalled, or null. */
	StallReason gradus$stall();

	/** Re-checks the limits at most once per {@code interval} ticks. */
	void gradus$periodicCheck(long gameTime, int interval);

	/** Re-checks the limits now. */
	void gradus$check();
}
