package dev.travelboy.creategradus.stall;

/**
 * Carries a network's stall reason into {@code KineticBlockEntity.updateFromNetwork} while the network updates its
 * members, so the block entity can mark itself overstressed. Outside a network update this is "absent".
 */
public final class StallState {
	private static final Object NONE = new Object();
	private static final ThreadLocal<Object> CURRENT = ThreadLocal.withInitial(() -> NONE);

	private StallState() {}

	public static void enter(StallReason reason) {
		CURRENT.set(reason == null ? null : reason);
	}

	public static void exit() {
		CURRENT.set(NONE);
	}

	/** True while a network is pushing its state to a member. */
	public static boolean inNetworkUpdate() {
		return CURRENT.get() != NONE;
	}

	/** The reason being pushed (null when the network is fine). Only meaningful if {@link #inNetworkUpdate()}. */
	public static StallReason current() {
		Object o = CURRENT.get();
		return o instanceof StallReason r ? r : null;
	}
}
