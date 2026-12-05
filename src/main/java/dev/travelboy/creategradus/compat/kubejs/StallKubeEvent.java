package dev.travelboy.creategradus.compat.kubejs;

import java.util.Locale;

import dev.latvian.mods.kubejs.level.LevelEventJS;
import dev.travelboy.creategradus.stall.StallReason;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

/** {@code GradusEvents.stall} and {@code stallCleared}: what stalled (or had stalled) a network, and where. */
public class StallKubeEvent extends LevelEventJS {
	private final ServerLevel level;
	private final StallReason reason;

	public StallKubeEvent(ServerLevel level, StallReason reason) {
		this.level = level;
		this.reason = reason;
	}

	@Override
	public Level getLevel() {
		return level;
	}

	public BlockPos getPos() {
		return reason.pos();
	}

	/** "speed" or "stress". */
	public String getKind() {
		return reason.kind().name().toLowerCase(Locale.ROOT);
	}

	public String getTier() {
		return reason.tier().toString();
	}

	public String getBlock() {
		return reason.block().toString();
	}

	/** RPM for speed, SU for stress. */
	public float getValue() {
		return reason.value();
	}

	public float getLimit() {
		return reason.limit();
	}
}
