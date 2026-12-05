package dev.travelboy.creategradus.compat.kubejs;

import dev.travelboy.creategradus.api.PartOverloadBreakEvent;

/** {@code GradusEvents.partBreaking}: the stall event's data plus whether the part drops. */
public class PartBreakingKubeEvent extends StallKubeEvent {
	private final PartOverloadBreakEvent event;

	public PartBreakingKubeEvent(PartOverloadBreakEvent event) {
		super(event.getLevel(), event.getReason());
		this.event = event;
	}

	public boolean getDropItem() {
		return event.getDropItem();
	}

	public void setDropItem(boolean drop) {
		event.setDropItem(drop);
	}
}
