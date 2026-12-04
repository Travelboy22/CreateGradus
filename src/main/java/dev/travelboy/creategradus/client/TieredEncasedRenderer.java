package dev.travelboy.creategradus.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.simpleRelays.BracketedKineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.simpleRelays.ICogWheel;

import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Renders the turning part inside an encased metal shaft or cogwheel when Flywheel is off (Create's encased shaft and
 * encased cogwheel renderers, with this mod's models).
 */
public class TieredEncasedRenderer<T extends KineticBlockEntity> extends KineticBlockEntityRenderer<T> {
	public TieredEncasedRenderer(BlockEntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	protected void renderSafe(T be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
		super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
		BlockState state = be.getBlockState();
		if (VisualizationManager.supportsVisualization(be.getLevel()) || !ICogWheel.isSmallCog(state) && !ICogWheel.isLargeCog(state))
			return;
		if (!(state.getBlock() instanceof IRotate def))
			return;
		Axis axis = getRotationAxisOf(be);
		BlockPos pos = be.getBlockPos();
		float angle = ICogWheel.isLargeCog(state) ? BracketedKineticBlockEntityRenderer.getAngleForLargeCogShaft((com.simibubi.create.content.kinetics.simpleRelays.SimpleKineticBlockEntity) be, axis)
			: getAngleForBe(be, pos, axis);
		for (Direction d : Iterate.directionsInAxis(axis)) {
			if (!def.hasShaftTowards(be.getLevel(), pos, state, d))
				continue;
			SuperByteBuffer shaft = CachedBuffers.partialFacing(GradusPartials.of(state).shaftHalf(), state, d);
			kineticRotationTransform(shaft, be, axis, angle, light);
			shaft.renderInto(ms, buffer.getBuffer(RenderType.solid()));
		}
	}

	@Override
	protected SuperByteBuffer getRotatedModel(T be, BlockState state) {
		GradusPartials.Set set = GradusPartials.of(state);
		Direction facing = Direction.fromAxisAndDirection(getRotationAxisOf(be), AxisDirection.POSITIVE);
		if (ICogWheel.isLargeCog(state))
			return CachedBuffers.partialFacingVertical(set.largeCogwheelShaftless(), state, facing);
		if (ICogWheel.isSmallCog(state))
			return CachedBuffers.partialFacingVertical(set.cogwheelShaftless(), state, facing);
		return CachedBuffers.partialFacingVertical(set.shaft(), state, facing);
	}
}
