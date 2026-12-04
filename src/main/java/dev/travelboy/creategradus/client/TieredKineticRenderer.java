package dev.travelboy.creategradus.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.simpleRelays.BracketedKineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.BracketedKineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.simpleRelays.ICogWheel;

import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;

/** Renders the metal parts when Flywheel is off (Create's bracketed renderer with this mod's large cog models). */
public class TieredKineticRenderer extends KineticBlockEntityRenderer<BracketedKineticBlockEntity> {
	public TieredKineticRenderer(BlockEntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	protected void renderSafe(BracketedKineticBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
		if (VisualizationManager.supportsVisualization(be.getLevel()))
			return;
		if (!ICogWheel.isLargeCog(be.getBlockState())) {
			super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
			return;
		}
		GradusPartials.Set set = TieredKineticVisual.partials(be);
		VertexConsumer vc = buffer.getBuffer(RenderType.solid());
		Axis axis = getRotationAxisOf(be);
		Direction facing = Direction.fromAxisAndDirection(axis, AxisDirection.POSITIVE);
		renderRotatingBuffer(be, CachedBuffers.partialFacingVertical(set.largeCogwheelShaftless(), be.getBlockState(), facing), ms, vc, light);
		float angle = BracketedKineticBlockEntityRenderer.getAngleForLargeCogShaft(be, axis);
		SuperByteBuffer shaft = CachedBuffers.partialFacingVertical(set.cogwheelShaft(), be.getBlockState(), facing);
		kineticRotationTransform(shaft, be, axis, angle, light);
		shaft.renderInto(ms, vc);
	}
}
