package dev.travelboy.creategradus.mixin;

import java.util.List;
import java.util.Objects;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.simibubi.create.content.kinetics.KineticNetwork;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;

import dev.travelboy.creategradus.GradusConfig;
import dev.travelboy.creategradus.stall.GradusKinetic;
import dev.travelboy.creategradus.stall.GradusNetwork;
import dev.travelboy.creategradus.stall.StallReason;
import dev.travelboy.creategradus.stall.StallState;
import dev.travelboy.creategradus.tier.GoggleInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Lets a tier stall mark every block of the network overstressed, syncs the reason to clients, and adds the tier and
 * stall lines to the goggle overlay.
 */
@Mixin(KineticBlockEntity.class)
public abstract class KineticBlockEntityMixin extends SmartBlockEntity implements GradusKinetic {
	@Shadow protected boolean overStressed;
	@Shadow protected float capacity;
	@Shadow protected float stress;

	@Shadow
	public abstract boolean hasNetwork();

	@Shadow
	public abstract KineticNetwork getOrCreateNetwork();

	@Unique private StallReason gradus$stall;
	@Unique private boolean gradus$resend;

	private KineticBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	@Override
	public StallReason gradus$stall() {
		return gradus$stall;
	}

	@ModifyVariable(method = "updateFromNetwork", at = @At("STORE"), ordinal = 0)
	private boolean gradus$applyStall(boolean overStressed, float maxStress, float currentStress, int networkSize) {
		StallReason before = gradus$stall;
		if (StallState.inNetworkUpdate())
			gradus$stall = StallState.current();
		else if (networkSize == 0)
			gradus$stall = null;
		if (!Objects.equals(before, gradus$stall))
			gradus$resend = true;
		return overStressed || gradus$stall != null;
	}

	@Inject(method = "updateFromNetwork", at = @At("RETURN"))
	private void gradus$resendStall(float maxStress, float currentStress, int networkSize, CallbackInfo ci) {
		if (gradus$resend) {
			gradus$resend = false;
			if (level != null && !level.isClientSide)
				sendData();
		}
	}

	@Inject(method = "tick", at = @At("TAIL"))
	private void gradus$periodicCheck(CallbackInfo ci) {
		if (level == null || level.isClientSide || !hasNetwork())
			return;
		int interval = GradusConfig.checkInterval();
		long time = level.getGameTime();
		if (time % interval == 0)
			((GradusNetwork) getOrCreateNetwork()).gradus$periodicCheck(time, interval);
	}

	@Inject(method = "write", at = @At("TAIL"))
	private void gradus$write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket, CallbackInfo ci) {
		if (clientPacket && gradus$stall != null)
			tag.put("GradusStall", gradus$stall.toTag());
	}

	@Inject(method = "read", at = @At("TAIL"))
	private void gradus$read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket, CallbackInfo ci) {
		if (!clientPacket)
			return;
		gradus$stall = tag.contains("GradusStall") ? StallReason.fromTag(tag.getCompound("GradusStall")) : null;
		if (gradus$stall != null)
			overStressed = true;
	}

	@Inject(method = "addToTooltip", at = @At("HEAD"), cancellable = true)
	private void gradus$stallTooltip(List<Component> tooltip, boolean sneaking, CallbackInfoReturnable<Boolean> cir) {
		if (overStressed && gradus$stall != null) {
			GoggleInfo.addStall(tooltip, gradus$stall);
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "addToGoggleTooltip", at = @At("RETURN"), cancellable = true)
	private void gradus$tierGoggles(List<Component> tooltip, boolean sneaking, CallbackInfoReturnable<Boolean> cir) {
		KineticBlockEntity self = (KineticBlockEntity) (Object) this;
		if (GoggleInfo.addTier(tooltip, self, stress, capacity, cir.getReturnValueZ()))
			cir.setReturnValue(true);
	}
}
