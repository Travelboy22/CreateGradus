package dev.travelboy.creategradus.compat.kubejs;

import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventHandler;

/** The KubeJS event group {@code GradusEvents} (server scripts). */
public interface GradusJSEvents {
	EventGroup GROUP = EventGroup.of("GradusEvents");

	/** A network is about to stall on a tier limit; {@code event.cancel()} lets it keep running. */
	EventHandler STALL = GROUP.server("stall", () -> StallKubeEvent.class).hasResult();
	/** A stalled network runs again; the event describes the old cause. */
	EventHandler STALL_CLEARED = GROUP.server("stallCleared", () -> StallKubeEvent.class);
	/** An overloaded part is about to break (overloadAction BREAK); cancel to keep it, setDropItem to choose drops. */
	EventHandler PART_BREAKING = GROUP.server("partBreaking", () -> PartBreakingKubeEvent.class).hasResult();
}
