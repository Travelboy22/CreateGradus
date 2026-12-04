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
import net.minecraft.world.level.Level;

/**
 * Checks every network against the tier limits of its parts whenever its stress or capacity is recalculated (and
 * every few ticks from its members). A network that breaks a limit is pushed to its members as overstressed.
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
		if (gameTime - gradus$lastCheck < interval && gameTime >= gradus$lastCheck)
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
			StallReason now = StallChecker.check(members.keySet(), currentStress, currentCapacity);
			StallReason before = gradus$stall;
			if (now == null ? before == null : now.sameCause(before))
				return;
			gradus$stall = now;
			sync();
			Level level = members.keySet().iterator().next().getLevel();
			if (before == null && now != null)
				GradusTrigger.fireNear(level, now.pos(), "network_stalled");
			else if (before != null && now == null)
				GradusTrigger.fireNear(level, before.pos(), "stall_cleared");
		} finally {
			gradus$checking = false;
		}
	}
}
