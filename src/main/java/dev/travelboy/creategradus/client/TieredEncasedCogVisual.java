package dev.travelboy.creategradus.client;

import java.util.function.Consumer;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import com.simibubi.create.content.kinetics.base.RotatingInstance;
import com.simibubi.create.content.kinetics.simpleRelays.BracketedKineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.simpleRelays.ICogWheel;
import com.simibubi.create.foundation.render.AllInstanceTypes;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.FlatLit;
import dev.engine_room.flywheel.lib.model.Models;
import net.createmod.catnip.data.Iterate;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.AxisDirection;

/** Create's encased cogwheel visual with the cog and the shaft ends in the part's metal. */
public class TieredEncasedCogVisual extends KineticBlockEntityVisual<KineticBlockEntity> {
	protected final RotatingInstance rotatingModel;
	@Nullable protected final RotatingInstance rotatingTopShaft;
	@Nullable protected final RotatingInstance rotatingBottomShaft;

	public TieredEncasedCogVisual(VisualizationContext context, KineticBlockEntity be, float partialTick) {
		super(context, be, partialTick);
		GradusPartials.Set set = GradusPartials.of(blockState);
		boolean large = ICogWheel.isLargeCog(blockState);
		rotatingModel = instancerProvider().instancer(AllInstanceTypes.ROTATING,
			Models.partial(large ? set.largeCogwheelShaftless() : set.cogwheelShaftless())).createInstance();
		rotatingModel.setup(be).setPosition(getVisualPosition()).rotateToFace(rotationAxis()).setChanged();

		RotatingInstance top = null;
		RotatingInstance bottom = null;
		if (blockState.getBlock() instanceof IRotate def) {
			for (Direction d : Iterate.directionsInAxis(rotationAxis())) {
				if (!def.hasShaftTowards(be.getLevel(), be.getBlockPos(), blockState, d))
					continue;
				RotatingInstance instance = instancerProvider().instancer(AllInstanceTypes.ROTATING, Models.partial(set.shaftHalf()))
					.createInstance();
				instance.setup(be).setPosition(getVisualPosition()).rotateToFace(Direction.SOUTH, d).setChanged();
				if (large)
					instance.setRotationOffset(BracketedKineticBlockEntityRenderer.getShaftAngleOffset(rotationAxis(), pos));
				if (d.getAxisDirection() == AxisDirection.POSITIVE)
					top = instance;
				else
					bottom = instance;
			}
		}
		rotatingTopShaft = top;
		rotatingBottomShaft = bottom;
	}

	@Override
	public void update(float pt) {
		rotatingModel.setup(blockEntity).setChanged();
		if (rotatingTopShaft != null)
			rotatingTopShaft.setup(blockEntity).setChanged();
		if (rotatingBottomShaft != null)
			rotatingBottomShaft.setup(blockEntity).setChanged();
	}

	@Override
	public void updateLight(float partialTick) {
		relight(rotatingModel, rotatingTopShaft, rotatingBottomShaft);
	}

	@Override
	protected void _delete() {
		rotatingModel.delete();
		if (rotatingTopShaft != null)
			rotatingTopShaft.delete();
		if (rotatingBottomShaft != null)
			rotatingBottomShaft.delete();
	}

	@Override
	public void collectCrumblingInstances(Consumer<Instance> consumer) {
		consumer.accept(rotatingModel);
		consumer.accept(rotatingTopShaft);
		consumer.accept(rotatingBottomShaft);
	}
}
