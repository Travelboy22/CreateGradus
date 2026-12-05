package dev.travelboy.creategradus.api;

import dev.travelboy.creategradus.stall.StallReason;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.eventbus.api.Cancelable;
import net.minecraftforge.eventbus.api.Event;

/**
 * Fired on {@code MinecraftForge.EVENT_BUS} (server side) just before an overloaded part breaks, when the server config
 * {@code overloadAction} is BREAK. Cancel it to keep the part (the network stays stalled and it is asked again
 * after another {@code breakAfterTicks}); {@link #setDropItem} decides whether it drops. KubeJS:
 * {@code GradusEvents.partBreaking}.
 */
@Cancelable
public class PartOverloadBreakEvent extends Event {
	private final ServerLevel level;
	private final StallReason reason;
	private boolean dropItem;

	public PartOverloadBreakEvent(ServerLevel level, StallReason reason, boolean dropItem) {
		this.level = level;
		this.reason = reason;
		this.dropItem = dropItem;
	}

	public ServerLevel getLevel() {
		return level;
	}

	public StallReason getReason() {
		return reason;
	}

	public BlockPos getPos() {
		return reason.pos();
	}

	public boolean getDropItem() {
		return dropItem;
	}

	public void setDropItem(boolean dropItem) {
		this.dropItem = dropItem;
	}
}
