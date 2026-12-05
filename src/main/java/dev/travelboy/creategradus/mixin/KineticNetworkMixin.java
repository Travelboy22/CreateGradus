package dev.travelboy.creategradus.mixin;

import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.content.kinetics.KineticNetwork;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import dev.travelboy.creategradus.book.GradusTrigger;
import dev.travelboy.creategradus.stall.GradusNetwork;
import dev.travelboy.creategradus.stall.StallChecker;
import dev.travelboy.creategradus.stall.StallReason;
import dev.travelboy.creategradus.stall.StallState;
import dev.travelboy.creategradus.GradusConfig;
import dev.travelboy.creategradus.api.NetworkStallClearedEvent;
import dev.travelboy.creategradus.api.NetworkStallEvent;
import dev.travelboy.creategradus.api.PartOverloadBreakEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.MinecraftForge;

/**
 * Checks every network against the tier limits of its parts whenever its stress or capacity is recalculated (and
 * every few ticks from its members). A network that breaks a limit is pushed to its members as overstressed.
 * <p>
 * Before a network stalls, {@link NetworkStallEvent} is posted; a cancelled cause is remembered so listeners aren't
 * asked again every check while it persists. When the overload action is BREAK, a network that stays stalled for
 * {@code breakAfterTicks} gets its offending part broken on the next server task (never inside the network update).
 */
@Mixin(value = KineticNetwork.class, remap = false)
public abstract class KineticNetworkMixin implements GradusNetwork {
	@Shadow public Map<KineticBlockEntity, Float> members;
	@Shadow private float currentCapacity;
	@Shadow private float currentStress;

	@Shadow
	public abstract void sync();

	@Unique private StallReason gradus$stall;
	@Unique private long gradus$lastCheck = Long.MIN_VALUE;
	@Unique private boolean gradus$checking;
	/** A cause a NetworkStallEvent listener cancelled; not asked again while it is the same. */
	@Unique private StallReason gradus$vetoed;
	/** Game time the current stall began, for the BREAK overload action. */
	@Unique private long gradus$stallSince;
	@Unique private boolean gradus$breakQueued;

	@Inject(method = { "updateNetwork", "updateStress", "updateCapacity" }, at = @At("TAIL"))
	private void gradus$afterUpdate(CallbackInfo ci) {
		gradus$check();
	}

	@Inject(method = "updateFromNetwork", at = @At("HEAD"))
	private void gradus$enterUpdate(KineticBlockEntity be, CallbackInfo ci) {
		StallState.enter(gradus$stall);
	}

	@Inject(method = "updateFromNetwork", at = @At("RETURN"))
	private void gradus$exitUpdate(KineticBlockEntity be, CallbackInfo ci) {
		StallState.exit();
	}

	@Override
	public StallReason gradus$stall() {
		return gradus$stall;
	}

	@Override
	public void gradus$periodicCheck(long gameTime, int interval) {
		if (gradus$stall != null && !gradus$breakQueued && GradusConfig.overloadAction() == GradusConfig.OverloadAction.BREAK
			&& gameTime - gradus$stallSince >= GradusConfig.breakAfterTicks())
			gradus$queueBreak(gameTime);
		// (lastCheck starts at MIN_VALUE: "gameTime - lastCheck" would overflow, so test for a first check explicitly)
		if (gradus$lastCheck != Long.MIN_VALUE && gameTime >= gradus$lastCheck && gameTime - gradus$lastCheck < interval)
			return;
		gradus$lastCheck = gameTime;
		gradus$check();
	}

	@Override
	public void gradus$check() {
		if (gradus$checking || members.isEmpty())
			return;
		gradus$checking = true;
		try {
			Level level = members.keySet().iterator().next().getLevel();
			StallReason found = StallChecker.check(members.keySet(), currentStress, currentCapacity);
			StallReason before = gradus$stall;
			StallReason now = found;
			if (found == null)
				gradus$vetoed = null;
			else if (found.sameCause(gradus$vetoed))
				now = null;
			else if (!found.sameCause(before) && level instanceof ServerLevel sl
				&& MinecraftForge.EVENT_BUS.post(new NetworkStallEvent(sl, found))) {
				gradus$vetoed = found;
				now = null;
			}
			if (now == null ? before == null : now.sameCause(before))
				return;
			gradus$stall = now;
			sync();
			if (before == null && now != null) {
				gradus$stallSince = level.getGameTime();
				GradusTrigger.fireNear(level, now.pos(), "network_stalled");
			} else if (before != null && now == null) {
				GradusTrigger.fireNear(level, before.pos(), "stall_cleared");
				if (level instanceof ServerLevel sl)
					MinecraftForge.EVENT_BUS.post(new NetworkStallClearedEvent(sl, before));
			}
		} finally {
			gradus$checking = false;
		}
	}

	/** Breaks the part that stalls this network, as a server task so it never runs inside a network update. */
	@Unique
	private void gradus$queueBreak(long gameTime) {
		StallReason reason = gradus$stall;
		if (members.isEmpty() || !(members.keySet().iterator().next().getLevel() instanceof ServerLevel level))
			return;
		gradus$breakQueued = true;
		level.getServer().tell(new TickTask(level.getServer().getTickCount(), () -> {
			gradus$breakQueued = false;
			BlockState state = level.getBlockState(reason.pos());
			if (!BuiltInRegistries.BLOCK.getKey(state.getBlock()).equals(reason.block()))
				return; // already gone or replaced
			PartOverloadBreakEvent event = new PartOverloadBreakEvent(level, reason, GradusConfig.breakDrops());
			if (MinecraftForge.EVENT_BUS.post(event)) {
				gradus$stallSince = level.getGameTime(); // ask again after another breakAfterTicks
				return;
			}
			level.destroyBlock(reason.pos(), event.getDropItem());
		}));
	}
}
