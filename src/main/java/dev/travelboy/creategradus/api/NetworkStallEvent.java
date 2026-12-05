package dev.travelboy.creategradus.api;

import dev.travelboy.creategradus.stall.StallReason;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.eventbus.api.Cancelable;
import net.minecraftforge.eventbus.api.Event;

/**
 * Fired on {@code MinecraftForge.EVENT_BUS} (server side) when a kinetic network is about to stall because a part is past
 * its tier's limit, or when the cause of an existing stall changes. Cancel it to let the network keep running; it is
 * not asked again while the same cause persists. The KubeJS event {@code GradusEvents.stall} is built on this.
 */
@Cancelable
public class NetworkStallEvent extends Event {
	private final ServerLevel level;
	private final StallReason reason;

	public NetworkStallEvent(ServerLevel level, StallReason reason) {
		this.level = level;
		this.reason = reason;
	}

	public ServerLevel getLevel() {
		return level;
	}

	/** Everything about the cause: kind, tier, block, position, value and limit. */
	public StallReason getReason() {
		return reason;
	}

	/** Position of the part that is past its limit. */
	public BlockPos getPos() {
		return reason.pos();
	}

	/** "speed" or "stress". */
	public String getKind() {
		return reason.kind().name().toLowerCase(java.util.Locale.ROOT);
	}

	public ResourceLocation getTier() {
		return reason.tier();
	}

	public ResourceLocation getBlock() {
		return reason.block();
	}

	/** The part's speed in RPM (speed) or the network stress in SU (stress). */
	public float getValue() {
		return reason.value();
	}

	/** The tier's limit that was broken, in RPM or SU. */
	public float getLimit() {
		return reason.limit();
	}
}
