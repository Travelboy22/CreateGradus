package dev.travelboy.creategradus.api;

import dev.travelboy.creategradus.stall.StallReason;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.eventbus.api.Event;

/**
 * Fired on {@code MinecraftForge.EVENT_BUS} (server side) when a stalled network runs again (the part was upgraded or
 * removed, or the speed or load came down). The KubeJS event {@code GradusEvents.stallCleared} is built on this.
 */
public class NetworkStallClearedEvent extends Event {
	private final ServerLevel level;
	private final StallReason previous;

	public NetworkStallClearedEvent(ServerLevel level, StallReason previous) {
		this.level = level;
		this.previous = previous;
	}

	public ServerLevel getLevel() {
		return level;
	}

	/** The reason the network had been stalled. */
	public StallReason getPreviousReason() {
		return previous;
	}

	public BlockPos getPos() {
		return previous.pos();
	}
}
