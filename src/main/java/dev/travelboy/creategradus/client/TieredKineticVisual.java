package dev.travelboy.creategradus.client;

import java.util.function.Consumer;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.base.RotatingInstance;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import com.simibubi.create.content.kinetics.simpleRelays.BracketedKineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.BracketedKineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.simpleRelays.ICogWheel;
import com.simibubi.create.foundation.render.AllInstanceTypes;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.BlockEntityVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.FlatLit;
import dev.engine_room.flywheel.lib.model.Models;
import dev.travelboy.creategradus.block.TieredPart;
import net.minecraft.core.Direction.Axis;

/** Flywheel visuals for the metal shafts and cogwheels (Create's, with this mod's models). */
public final class TieredKineticVisual {
	private TieredKineticVisual() {}

	public static BlockEntityVisual<BracketedKineticBlockEntity> create(VisualizationContext context, BracketedKineticBlockEntity be, float partialTick) {
		GradusPartials.Set set = partials(be);
		if (ICogWheel.isLargeCog(be.getBlockState()))
			return new LargeCog(context, be, partialTick, set);
		boolean cog = ICogWheel.isSmallCog(be.getBlockState());
		return new SingleAxisRotatingVisual<>(context, be, partialTick, Models.partial(cog ? set.cogwheel() : set.shaft()));
	}

	static GradusPartials.Set partials(KineticBlockEntity be) {
		return GradusPartials.BY_TIER.get(((TieredPart) be.getBlockState().getBlock()).partTier());
	}

	/** A copy of Create's large cogwheel visual: the wheel plus a separate shaft piece. */
	static class LargeCog extends SingleAxisRotatingVisual<BracketedKineticBlockEntity> {
		private final RotatingInstance shaft;

		LargeCog(VisualizationContext context, BracketedKineticBlockEntity be, float partialTick, GradusPartials.Set set) {
			super(context, be, partialTick, Models.partial(set.largeCogwheelShaftless()));
			Axis axis = KineticBlockEntityRenderer.getRotationAxisOf(be);
			shaft = instancerProvider().instancer(AllInstanceTypes.ROTATING, Models.partial(set.cogwheelShaft())).createInstance();
			shaft.rotateToFace(axis)
				.setup(be)
				.setRotationOffset(BracketedKineticBlockEntityRenderer.getShaftAngleOffset(axis, pos))
				.setPosition(getVisualPosition())
				.setChanged();
		}

		@Override
		public void update(float pt) {
			super.update(pt);
			shaft.setup(blockEntity)
				.setRotationOffset(BracketedKineticBlockEntityRenderer.getShaftAngleOffset(rotationAxis(), pos))
				.setChanged();
		}

		@Override
		public void updateLight(float partialTick) {
			super.updateLight(partialTick);
			relight(new FlatLit[] { shaft });
		}

		@Override
		protected void _delete() {
			super._delete();
			shaft.delete();
		}

		@Override
		public void collectCrumblingInstances(Consumer<Instance> consumer) {
			super.collectCrumblingInstances(consumer);
			consumer.accept(shaft);
		}
	}
}
