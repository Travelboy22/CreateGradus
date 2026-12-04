package dev.travelboy.creategradus.client.ponder;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import dev.travelboy.creategradus.block.PartTier;
import dev.travelboy.creategradus.registry.GradusBlocks;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The ponder scenes. Their structures are in assets/creategradus/ponder (made by tools/gen_ponder.py, which also
 * copies the text below into the lang file: keep the two in step by running it after a change here).
 */
public final class GradusScenes {
	private GradusScenes() {}

	/** A line of shafts with one andesite shaft among bronze ones stalls at bronze speed until that shaft is swapped. */
	public static void speedLimit(SceneBuilder builder, SceneBuildingUtil util) {
		CreateSceneBuilder scene = new CreateSceneBuilder(builder);
		scene.title("speed_limit", "Speed Limits of Tiered Parts");
		scene.configureBasePlate(0, 0, 5);
		scene.showBasePlate();
		scene.idle(5);

		Selection line = util.select().fromTo(0, 1, 2, 4, 1, 2);
		BlockPos motor = util.grid().at(0, 1, 2);
		BlockPos weak = util.grid().at(2, 1, 2);
		scene.world().showSection(line, Direction.DOWN);
		scene.idle(15);

		scene.overlay().showText(80)
			.text("Every shaft, cogwheel and gearbox has a tier. Each tier has a top speed and a stress limit.")
			.pointAt(util.vector().topOf(3, 1, 2))
			.placeNearTarget()
			.attachKeyFrame();
		scene.idle(90);

		scene.overlay().showOutline(PonderPalette.WHITE, weak, util.select().position(weak), 80);
		scene.overlay().showText(80)
			.text("Create's own parts are andesite tier and turn at up to 64 RPM. Bronze parts turn at up to 96 RPM.")
			.pointAt(util.vector().topOf(weak))
			.placeNearTarget();
		scene.idle(90);

		scene.overlay().showControls(util.vector().topOf(motor), Pointing.DOWN, 40).scroll();
		scene.overlay().showText(60)
			.text("Speed the motor up to 96 RPM...")
			.pointAt(util.vector().topOf(motor))
			.placeNearTarget()
			.attachKeyFrame();
		scene.idle(50);
		scene.world().setKineticSpeed(line, 0);
		scene.idle(20);

		scene.overlay().showOutline(PonderPalette.RED, weak, util.select().position(weak), 90);
		scene.overlay().showText(90)
			.colored(PonderPalette.RED)
			.text("...and the andesite shaft turns too fast for its tier. The whole network stalls, as if it were overstressed.")
			.pointAt(util.vector().topOf(weak))
			.placeNearTarget();
		scene.idle(100);

		scene.overlay().showControls(util.vector().topOf(weak), Pointing.DOWN, 90).withItem(AllItems.GOGGLES.asStack());
		scene.overlay().showText(90)
			.text("Engineer's Goggles on any part of a stalled network name the part that stopped it, where it is, and which limit it broke.")
			.pointAt(util.vector().topOf(weak))
			.placeNearTarget()
			.attachKeyFrame();
		scene.idle(100);

		scene.world().setBlock(weak, shaft(PartTier.BRONZE, Axis.X), true);
		scene.world().setKineticSpeed(line, 96);
		scene.effects().indicateSuccess(weak);
		scene.overlay().showText(80)
			.colored(PonderPalette.GREEN)
			.text("Swap in a part of a stronger tier and the network starts again by itself.")
			.pointAt(util.vector().topOf(weak))
			.placeNearTarget()
			.attachKeyFrame();
		scene.idle(90);

		scene.overlay().showText(100)
			.text("A network is only as strong as its weakest part. By default wrought iron runs up to 128 RPM, steel 192 and black steel 256.")
			.pointAt(util.vector().topOf(3, 1, 2))
			.placeNearTarget();
		scene.idle(110);
		scene.markAsFinished();
	}

	/** Five presses ask more stress of an andesite shaft than it can carry; a bronze shaft carries it. */
	public static void stressLimit(SceneBuilder builder, SceneBuildingUtil util) {
		CreateSceneBuilder scene = new CreateSceneBuilder(builder);
		scene.title("stress_limit", "Stress Limits of Tiered Parts");
		scene.configureBasePlate(0, 0, 7);
		scene.showBasePlate();
		scene.idle(5);

		Selection line = util.select().fromTo(0, 1, 3, 6, 1, 3);
		Selection presses = util.select().fromTo(2, 1, 3, 6, 1, 3);
		BlockPos weak = util.grid().at(1, 1, 3);
		scene.world().showSection(util.select().fromTo(0, 1, 3, 1, 1, 3), Direction.DOWN);
		scene.idle(10);
		scene.world().showSection(presses, Direction.DOWN);
		scene.idle(15);

		scene.overlay().showText(80)
			.text("Each tier can also carry only so much stress. Andesite parts carry up to 2,048 SU.")
			.pointAt(util.vector().topOf(weak))
			.placeNearTarget()
			.attachKeyFrame();
		scene.idle(90);

		scene.overlay().showOutline(PonderPalette.OUTPUT, presses, presses, 80);
		scene.overlay().showText(80)
			.text("At 64 RPM these five presses ask for 2,560 SU, more than the andesite shaft can carry.")
			.pointAt(util.vector().topOf(4, 1, 3))
			.placeNearTarget();
		scene.idle(60);
		scene.world().setKineticSpeed(line, 0);
		scene.idle(30);

		scene.overlay().showOutline(PonderPalette.RED, weak, util.select().position(weak), 90);
		scene.overlay().showControls(util.vector().topOf(weak), Pointing.DOWN, 90).withItem(AllItems.GOGGLES.asStack());
		scene.overlay().showText(90)
			.colored(PonderPalette.RED)
			.text("The network stalls. The goggles name the shaft, and the load it was asked to carry.")
			.pointAt(util.vector().topOf(weak))
			.placeNearTarget()
			.attachKeyFrame();
		scene.idle(100);

		scene.world().setBlock(weak, shaft(PartTier.BRONZE, Axis.X), true);
		scene.world().setKineticSpeed(line, 64);
		scene.effects().indicateSuccess(weak);
		scene.overlay().showText(80)
			.colored(PonderPalette.GREEN)
			.text("A bronze shaft carries up to 4,096 SU, so the presses run again.")
			.pointAt(util.vector().topOf(weak))
			.placeNearTarget()
			.attachKeyFrame();
		scene.idle(90);

		scene.overlay().showText(100)
			.text("The load counts for the whole network, branches included. Heavy machines on a line of their own spare the rest.")
			.pointAt(util.vector().topOf(4, 1, 3))
			.placeNearTarget();
		scene.idle(110);
		scene.markAsFinished();
	}

	/** A large cogwheel doubles the speed into a small andesite cogwheel, which stalls until it is bronze. */
	public static void cogSpeedup(SceneBuilder builder, SceneBuildingUtil util) {
		CreateSceneBuilder scene = new CreateSceneBuilder(builder);
		scene.title("cog_speedup", "Speeding Up Past a Tier");
		scene.configureBasePlate(0, 0, 5);
		scene.showBasePlate();
		scene.idle(5);

		BlockPos large = util.grid().at(2, 1, 2);
		BlockPos small = util.grid().at(3, 1, 1);
		Selection slow = util.select().fromTo(2, 1, 2, 2, 2, 2);
		Selection fast = util.select().fromTo(3, 1, 1, 3, 2, 1);
		scene.world().showSection(slow, Direction.DOWN);
		scene.idle(10);
		scene.world().showSection(fast, Direction.DOWN);
		scene.idle(15);

		scene.overlay().showText(80)
			.text("A large cogwheel driving a small one doubles the speed. Here 24 RPM becomes 48 RPM.")
			.pointAt(util.vector().topOf(small))
			.placeNearTarget()
			.attachKeyFrame();
		scene.idle(90);

		BlockPos motor = util.grid().at(2, 2, 2);
		scene.overlay().showControls(util.vector().topOf(motor), Pointing.DOWN, 40).scroll();
		scene.overlay().showText(60)
			.text("Speed the motor up to 48 RPM...")
			.pointAt(util.vector().topOf(motor))
			.placeNearTarget()
			.attachKeyFrame();
		scene.idle(50);
		scene.world().setKineticSpeed(util.select().everywhere(), 0);
		scene.idle(20);

		scene.overlay().showOutline(PonderPalette.RED, small, util.select().position(small), 90);
		scene.overlay().showText(90)
			.colored(PonderPalette.RED)
			.text("...and the small andesite cogwheel would turn at 96 RPM, past its 64 RPM limit. The network stalls.")
			.pointAt(util.vector().centerOf(small))
			.placeNearTarget();
		scene.idle(100);

		scene.world().setBlock(small, cog(PartTier.BRONZE, false, Axis.Y), true);
		scene.world().setKineticSpeed(slow, 48);
		scene.world().setKineticSpeed(fast, -96);
		scene.effects().indicateSuccess(small);
		scene.overlay().showText(90)
			.colored(PonderPalette.GREEN)
			.text("Every part after a speed-up needs a tier that can take the new speed. A bronze cogwheel can.")
			.pointAt(util.vector().centerOf(small))
			.placeNearTarget()
			.attachKeyFrame();
		scene.idle(100);

		scene.overlay().showText(90)
			.text("The other way round, a small cogwheel driving a large one halves the speed, which lets weaker parts follow.")
			.pointAt(util.vector().topOf(large))
			.placeNearTarget();
		scene.idle(100);
		scene.markAsFinished();
	}

	/** Casings keep the metal, the wrench takes them off again, and girders leave metal shafts alone. */
	public static void encasing(SceneBuilder builder, SceneBuildingUtil util) {
		CreateSceneBuilder scene = new CreateSceneBuilder(builder);
		scene.title("encasing", "Encasing Metal Parts");
		scene.configureBasePlate(0, 0, 5);
		scene.showBasePlate();
		scene.idle(5);

		Selection line = util.select().fromTo(0, 1, 2, 4, 1, 2);
		BlockPos first = util.grid().at(1, 1, 2);
		BlockPos second = util.grid().at(3, 1, 2);
		scene.world().showSection(line, Direction.DOWN);
		scene.idle(15);

		scene.overlay().showControls(util.vector().topOf(first), Pointing.DOWN, 40).rightClick()
			.withItem(AllBlocks.ANDESITE_CASING.asStack());
		scene.idle(7);
		scene.world().setBlock(first, encasedShaft(PartTier.BRONZE, "andesite"), true);
		scene.world().setKineticSpeed(line, 32);
		scene.idle(15);
		scene.overlay().showControls(util.vector().topOf(second), Pointing.DOWN, 40).rightClick()
			.withItem(AllBlocks.BRASS_CASING.asStack());
		scene.idle(7);
		scene.world().setBlock(second, encasedShaft(PartTier.BRONZE, "brass"), true);
		scene.world().setKineticSpeed(line, 32);
		scene.idle(10);

		scene.overlay().showText(90)
			.text("Andesite and brass casings go on metal shafts and cogwheels just as on Create's. The part inside keeps its tier and limits.")
			.pointAt(util.vector().topOf(first))
			.placeNearTarget()
			.attachKeyFrame();
		scene.idle(100);

		scene.overlay().showControls(util.vector().topOf(second), Pointing.DOWN, 40).rightClick().whileSneaking()
			.withItem(AllItems.WRENCH.asStack());
		scene.idle(7);
		scene.world().setBlock(second, shaft(PartTier.BRONZE, Axis.X), true);
		scene.world().setKineticSpeed(line, 32);
		scene.overlay().showText(80)
			.text("Sneak and use a Wrench to take the casing off. You get the metal part back, not an andesite one.")
			.pointAt(util.vector().topOf(second))
			.placeNearTarget()
			.attachKeyFrame();
		scene.idle(90);

		BlockPos girder = util.grid().at(2, 1, 2);
		scene.overlay().showControls(util.vector().topOf(girder), Pointing.DOWN, 50).rightClick()
			.withItem(AllBlocks.METAL_GIRDER.asStack());
		scene.overlay().showOutline(PonderPalette.RED, girder, util.select().position(girder), 80);
		scene.overlay().showText(90)
			.colored(PonderPalette.RED)
			.text("Metal Girders do not wrap around metal shafts, since that would turn them into andesite ones. Use an andesite shaft where a girder must hold it.")
			.pointAt(util.vector().topOf(girder))
			.placeNearTarget()
			.attachKeyFrame();
		scene.idle(100);
		scene.markAsFinished();
	}

	private static BlockState shaft(PartTier tier, Axis axis) {
		return GradusBlocks.SHAFTS.get(tier).get().defaultBlockState().setValue(RotatedPillarKineticBlock.AXIS, axis);
	}

	private static BlockState cog(PartTier tier, boolean large, Axis axis) {
		return (large ? GradusBlocks.LARGE_COGWHEELS : GradusBlocks.COGWHEELS).get(tier).get().defaultBlockState()
			.setValue(RotatedPillarKineticBlock.AXIS, axis);
	}

	private static BlockState encasedShaft(PartTier tier, String casing) {
		for (GradusBlocks.Encased e : GradusBlocks.ENCASED)
			if (e.tier() == tier && e.casing().equals(casing) && e.kind() == GradusBlocks.Kind.SHAFT)
				return e.block().get().defaultBlockState().setValue(RotatedPillarKineticBlock.AXIS, Axis.X);
		throw new IllegalArgumentException(tier + " " + casing);
	}
}
