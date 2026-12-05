package dev.travelboy.creategradus.gametest;

import java.util.Map;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.motor.CreativeMotorBlock;
import com.simibubi.create.content.kinetics.motor.CreativeMotorBlockEntity;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlock;
import com.simibubi.create.content.kinetics.simpleRelays.ShaftBlock;

import dev.travelboy.creategradus.block.PartTier;
import dev.travelboy.creategradus.registry.GradusBlocks;
import dev.travelboy.creategradus.stall.GradusKinetic;
import dev.travelboy.creategradus.stall.StallReason;
import dev.travelboy.creategradus.tier.Tiers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Dev-only tests (not in the mod jar), with the default tiers: andesite 64 RPM / 2,048 SU, bronze 96 / 4,096,
 * wrought iron 128 / 8,192, steel 192 / 16,384, black steel 256 / no stress limit. Every rig is a creative motor at
 * (1, 2, 4) facing east, driving a line along +X.
 */
@GameTestHolder("creategradus")
@PrefixGameTestTemplate(false)
public class GradusGameTests {
	private static final String T = "empty";
	private static final BlockPos MOTOR = new BlockPos(1, 2, 4);

	// ------------------------------------------------------------------ rig

	private static void motor(GameTestHelper h, int rpm) {
		h.setBlock(MOTOR, AllBlocks.CREATIVE_MOTOR.getDefaultState().setValue(CreativeMotorBlock.FACING, Direction.EAST));
		setRpm(h, rpm);
	}

	private static void setRpm(GameTestHelper h, int rpm) {
		CreativeMotorBlockEntity be = (CreativeMotorBlockEntity) h.getBlockEntity(MOTOR);
		be.generatedSpeed.setValue(rpm);
	}

	private static BlockState shaft(Block block, Axis axis) {
		return block.defaultBlockState().setValue(ShaftBlock.AXIS, axis);
	}

	/** Shafts at x = 2.. along the line, one block each from {@code blocks}. */
	private static void line(GameTestHelper h, Block... blocks) {
		for (int i = 0; i < blocks.length; i++)
			h.setBlock(MOTOR.east(i + 1), shaft(blocks[i], Axis.X));
	}

	private static void presses(GameTestHelper h, int from, int count) {
		for (int i = 0; i < count; i++)
			h.setBlock(MOTOR.east(from + i), AllBlocks.MECHANICAL_PRESS.getDefaultState()
				.setValue(MechanicalPressBlock.HORIZONTAL_FACING, Direction.EAST));
	}

	private static Block bronze() {
		return GradusBlocks.SHAFTS.get(PartTier.BRONZE).get();
	}

	private static Block andesite() {
		return AllBlocks.SHAFT.get();
	}

	private static KineticBlockEntity kinetic(GameTestHelper h, BlockPos pos) {
		return (KineticBlockEntity) h.getBlockEntity(pos);
	}

	private static StallReason stall(GameTestHelper h, BlockPos pos) {
		return ((GradusKinetic) kinetic(h, pos)).gradus$stall();
	}

	private static void assertStalled(GameTestHelper h, BlockPos pos, StallReason.Kind kind) {
		KineticBlockEntity be = kinetic(h, pos);
		StallReason r = stall(h, pos);
		h.assertTrue(r != null, "no stall reason at " + pos);
		h.assertTrue(r.kind() == kind, "stall kind " + r.kind() + ", expected " + kind);
		h.assertTrue(be.isOverStressed(), "not overstressed at " + pos);
		h.assertTrue(be.getSpeed() == 0, "still turning at " + pos + ": " + be.getSpeed());
	}

	private static void assertRunning(GameTestHelper h, BlockPos pos, float rpm) {
		KineticBlockEntity be = kinetic(h, pos);
		h.assertTrue(stall(h, pos) == null, "stalled at " + pos + ": " + stall(h, pos));
		h.assertTrue(!be.isOverStressed(), "overstressed at " + pos);
		h.assertTrue(Math.abs(Math.abs(be.getSpeed()) - rpm) < 0.01f, "speed at " + pos + " is " + be.getSpeed() + ", expected " + rpm);
	}

	// ------------------------------------------------------------------ data

	@GameTest(template = T)
	public static void tiersLoaded(GameTestHelper h) {
		h.assertTrue(Tiers.all().size() == 5, "tiers: " + Tiers.all().keySet());
		h.assertTrue(Tiers.of(andesite()).orElseThrow().id().getPath().equals("andesite"), "create:shaft is not andesite");
		h.assertTrue(Tiers.of(AllBlocks.GEARBOX.get()).orElseThrow().id().getPath().equals("andesite"), "create:gearbox is not andesite");
		h.assertTrue(Tiers.of(AllBlocks.BELT.get()).isPresent(), "belts have no tier");
		for (PartTier t : PartTier.values()) {
			for (Block b : new Block[] { GradusBlocks.SHAFTS.get(t).get(), GradusBlocks.COGWHEELS.get(t).get(),
				GradusBlocks.LARGE_COGWHEELS.get(t).get(), GradusBlocks.GEARBOXES.get(t).get() })
				h.assertTrue(Tiers.of(b).orElseThrow().id().getPath().equals(t.id()), b + " not in " + t.id());
		}
		var black = Tiers.of(GradusBlocks.SHAFTS.get(PartTier.BLACK_STEEL).get()).orElseThrow().tier();
		h.assertTrue(black.maxRpm() == 256 && !black.limitsStress(), "black steel limits");
		h.assertTrue(Tiers.of(AllBlocks.MECHANICAL_PRESS.get()).isEmpty(), "machines must have no tier");
		h.succeed();
	}

	// ------------------------------------------------------------------ casings

	/** Right-clicks the block at {@code pos} with {@code item}, as a player standing in creative mode. */
	private static void use(GameTestHelper h, BlockPos pos, ItemLike item) {
		Player player = h.makeMockPlayer(GameType.CREATIVE);
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
		h.useBlock(pos, player);
	}

	private static String id(GameTestHelper h, BlockPos pos) {
		return BuiltInRegistries.BLOCK.getKey(h.getBlockState(pos).getBlock()).toString();
	}

	@GameTest(template = T)
	public static void encasedPartsHaveTheirTier(GameTestHelper h) {
		for (GradusBlocks.Encased e : GradusBlocks.ENCASED)
			h.assertTrue(Tiers.of(e.block().get()).orElseThrow().id().getPath().equals(e.tier().id()), e.block().getId() + " not in " + e.tier().id());
		h.succeed();
	}

	@GameTest(template = T)
	public static void casingKeepsBronzeShaft(GameTestHelper h) {
		motor(h, 96);
		line(h, bronze(), bronze(), bronze());
		use(h, MOTOR.east(2), AllBlocks.ANDESITE_CASING.get());
		h.succeedWhen(() -> {
			h.assertTrue(id(h, MOTOR.east(2)).equals("creategradus:andesite_encased_bronze_shaft"), "got " + id(h, MOTOR.east(2)));
			assertRunning(h, MOTOR.east(2), 96);
			assertRunning(h, MOTOR.east(3), 96);
		});
	}

	@GameTest(template = T)
	public static void createEncasedShaftStillStalls(GameTestHelper h) {
		motor(h, 96);
		line(h, bronze(), andesite(), bronze());
		use(h, MOTOR.east(2), AllBlocks.BRASS_CASING.get());
		h.succeedWhen(() -> {
			h.assertTrue(id(h, MOTOR.east(2)).equals("create:brass_encased_shaft"), "got " + id(h, MOTOR.east(2)));
			assertStalled(h, MOTOR.east(3), StallReason.Kind.SPEED);
		});
	}

	@GameTest(template = T)
	public static void casingKeepsSteelCogwheels(GameTestHelper h) {
		BlockPos small = MOTOR.east(2);
		BlockPos large = MOTOR.east(2).above(3);
		h.setBlock(small, GradusBlocks.COGWHEELS.get(PartTier.STEEL).get().defaultBlockState().setValue(ShaftBlock.AXIS, Axis.X));
		h.setBlock(large, GradusBlocks.LARGE_COGWHEELS.get(PartTier.STEEL).get().defaultBlockState().setValue(ShaftBlock.AXIS, Axis.X));
		use(h, small, AllBlocks.BRASS_CASING.get());
		use(h, large, AllBlocks.ANDESITE_CASING.get());
		h.succeedWhen(() -> {
			h.assertTrue(id(h, small).equals("creategradus:brass_encased_steel_cogwheel"), "small got " + id(h, small));
			h.assertTrue(id(h, large).equals("creategradus:andesite_encased_steel_large_cogwheel"), "large got " + id(h, large));
		});
	}

	@GameTest(template = T)
	public static void girderRefusedOnMetalShaft(GameTestHelper h) {
		h.setBlock(MOTOR.east(2), shaft(bronze(), Axis.X));
		use(h, MOTOR.east(2), AllBlocks.METAL_GIRDER.get());
		h.runAfterDelay(2, () -> {
			h.assertTrue(id(h, MOTOR.east(2)).equals("creategradus:bronze_shaft"), "got " + id(h, MOTOR.east(2)));
			h.succeed();
		});
	}

	// ------------------------------------------------------------------ speed

	@GameTest(template = T)
	public static void andesiteAtLimitRuns(GameTestHelper h) {
		motor(h, 64);
		line(h, andesite(), andesite(), andesite());
		h.succeedWhen(() -> assertRunning(h, MOTOR.east(3), 64));
	}

	@GameTest(template = T)
	public static void andesiteOverSpeedStalls(GameTestHelper h) {
		motor(h, 96);
		line(h, andesite(), andesite(), andesite());
		h.succeedWhen(() -> {
			assertStalled(h, MOTOR.east(2), StallReason.Kind.SPEED);
			assertStalled(h, MOTOR, StallReason.Kind.SPEED);
			StallReason r = stall(h, MOTOR.east(1));
			h.assertTrue(r.limit() == 64 && Math.abs(r.value() - 96) < 0.01f, "reason " + r);
			h.assertTrue(r.tier().getPath().equals("andesite"), "tier " + r.tier());
		});
	}

	@GameTest(template = T)
	public static void bronzeAt96Runs(GameTestHelper h) {
		motor(h, 96);
		line(h, bronze(), bronze(), bronze());
		h.succeedWhen(() -> assertRunning(h, MOTOR.east(3), 96));
	}

	@GameTest(template = T)
	public static void bronzeOverSpeedStalls(GameTestHelper h) {
		motor(h, 128);
		line(h, bronze(), bronze());
		h.succeedWhen(() -> assertStalled(h, MOTOR.east(2), StallReason.Kind.SPEED));
	}

	@GameTest(template = T)
	public static void weakestPartStallsTheLine(GameTestHelper h) {
		motor(h, 96);
		line(h, bronze(), andesite(), bronze());
		h.succeedWhen(() -> {
			assertStalled(h, MOTOR.east(3), StallReason.Kind.SPEED);
			h.assertTrue(stall(h, MOTOR.east(3)).pos().equals(h.absolutePos(MOTOR.east(2))), "wrong culprit");
		});
	}

	@GameTest(template = T)
	public static void slowingDownClearsStall(GameTestHelper h) {
		motor(h, 96);
		line(h, andesite(), andesite());
		h.startSequence()
			.thenWaitUntil(() -> assertStalled(h, MOTOR.east(2), StallReason.Kind.SPEED))
			.thenExecute(() -> setRpm(h, 64))
			.thenWaitUntil(() -> assertRunning(h, MOTOR.east(2), 64))
			.thenSucceed();
	}

	@GameTest(template = T)
	public static void upgradingClearsStall(GameTestHelper h) {
		motor(h, 96);
		line(h, andesite(), andesite());
		h.startSequence()
			.thenWaitUntil(() -> assertStalled(h, MOTOR.east(2), StallReason.Kind.SPEED))
			.thenExecute(() -> line(h, bronze(), bronze()))
			.thenWaitUntil(() -> assertRunning(h, MOTOR.east(2), 96))
			.thenSucceed();
	}

	/** A large cogwheel driving a small one doubles the speed: the small cog needs the stronger tier. */
	@GameTest(template = T)
	public static void cogStepUpNeedsStrongerSmallCog(GameTestHelper h) {
		motor(h, 48);
		BlockPos large = MOTOR.east(1), small = large.above().south();
		h.setBlock(large, AllBlocks.LARGE_COGWHEEL.getDefaultState().setValue(BlockStateProperties.AXIS, Axis.X));
		h.setBlock(small, AllBlocks.COGWHEEL.getDefaultState().setValue(BlockStateProperties.AXIS, Axis.X));
		h.startSequence()
			.thenWaitUntil(() -> assertStalled(h, small, StallReason.Kind.SPEED))
			.thenExecute(() -> h.setBlock(small, GradusBlocks.COGWHEELS.get(PartTier.BRONZE).get().defaultBlockState()
				.setValue(BlockStateProperties.AXIS, Axis.X)))
			.thenWaitUntil(() -> {
				assertRunning(h, small, 96);
				assertRunning(h, large, 48);
			})
			.thenSucceed();
	}

	@GameTest(template = T)
	public static void gearboxTiers(GameTestHelper h) {
		motor(h, 96);
		BlockPos box = MOTOR.east(1);
		h.setBlock(box, AllBlocks.GEARBOX.getDefaultState().setValue(BlockStateProperties.AXIS, Axis.Y));
		h.setBlock(box.east(), shaft(bronze(), Axis.X));
		h.startSequence()
			.thenWaitUntil(() -> assertStalled(h, box.east(), StallReason.Kind.SPEED))
			.thenExecute(() -> h.setBlock(box, GradusBlocks.GEARBOXES.get(PartTier.BRONZE).get().defaultBlockState()
				.setValue(BlockStateProperties.AXIS, Axis.Y)))
			.thenWaitUntil(() -> assertRunning(h, box.east(), 96))
			.thenSucceed();
	}

	// ------------------------------------------------------------------ stress (press: 8 SU per RPM)

	@GameTest(template = T)
	public static void andesiteAtStressLimitRuns(GameTestHelper h) {
		motor(h, 64);
		line(h, andesite());
		presses(h, 2, 4); // 4 x 8 x 64 = 2,048 SU: exactly the limit
		h.succeedWhen(() -> assertRunning(h, MOTOR.east(1), 64));
	}

	@GameTest(template = T)
	public static void andesiteOverStressStalls(GameTestHelper h) {
		motor(h, 64);
		line(h, andesite());
		presses(h, 2, 5); // 2,560 SU
		h.succeedWhen(() -> {
			assertStalled(h, MOTOR.east(1), StallReason.Kind.STRESS);
			assertStalled(h, MOTOR.east(4), StallReason.Kind.STRESS);
			StallReason r = stall(h, MOTOR.east(1));
			h.assertTrue(r.limit() == 2048 && Math.abs(r.value() - 2560) < 0.5f, "reason " + r);
		});
	}

	@GameTest(template = T)
	public static void bronzeTakesTheStress(GameTestHelper h) {
		motor(h, 64);
		line(h, bronze());
		presses(h, 2, 5);
		h.succeedWhen(() -> assertRunning(h, MOTOR.east(3), 64));
	}

	@GameTest(template = T)
	public static void removingLoadClearsStall(GameTestHelper h) {
		motor(h, 64);
		line(h, andesite());
		presses(h, 2, 5);
		h.startSequence()
			.thenWaitUntil(() -> assertStalled(h, MOTOR.east(1), StallReason.Kind.STRESS))
			.thenExecute(() -> h.destroyBlock(MOTOR.east(6)))
			.thenWaitUntil(() -> assertRunning(h, MOTOR.east(1), 64))
			.thenSucceed();
	}

	// ------------------------------------------------------------------ data-driven (own batch: changes the tiers)

	@GameTest(template = T, batch = "data_override")
	public static void datapackTierOverride(GameTestHelper h) {
		Map<ResourceLocation, String> saved = Map.copyOf(Tiers.rawForTests());
		// A pack makes Create's shaft a 200 RPM tier by listing it directly, at a higher order than andesite.
		java.util.Map<ResourceLocation, String> raw = new java.util.HashMap<>(saved);
		raw.put(ResourceLocation.fromNamespaceAndPath("testpack", "fast"),
			"{\"order\": 99, \"max_rpm\": 200, \"blocks\": [\"create:shaft\"]}");
		Tiers.load(raw);
		motor(h, 128);
		line(h, andesite(), andesite());
		h.startSequence()
			.thenWaitUntil(() -> assertRunning(h, MOTOR.east(2), 128))
			.thenExecute(() -> Tiers.load(saved))
			.thenSucceed();
	}

	// ------------------------------------------------------------------ config, events, overload action

	/** Set by eventCancelsSteelStall: the listener below then cancels stalls caused by steel shafts. */
	private static volatile boolean cancelSteel;

	static {
		net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((dev.travelboy.creategradus.api.NetworkStallEvent e) -> {
			if (cancelSteel && e.getBlock().getPath().equals("steel_shaft"))
				e.setCanceled(true);
		});
	}

	private static Block steel() {
		return GradusBlocks.SHAFTS.get(PartTier.STEEL).get();
	}

	@GameTest(template = T, batch = "config")
	public static void configMultiplierAndOverride(GameTestHelper h) {
		dev.travelboy.creategradus.GradusConfig.SPEED_MULTIPLIER.set(2.0);
		dev.travelboy.creategradus.GradusConfig.TIER_OVERRIDES.set(java.util.List.of("creategradus:bronze=-1,0"));
		Tiers.rebuild();
		var bronze = Tiers.all().get(ResourceLocation.fromNamespaceAndPath("creategradus", "bronze"));
		h.assertTrue(bronze.maxRpm() == 192 && bronze.maxStress() == 0, "bronze should be 192 RPM, no stress limit: " + bronze);
		motor(h, 96); // andesite now allows 128
		line(h, andesite(), andesite());
		h.startSequence()
			.thenWaitUntil(() -> assertRunning(h, MOTOR.east(2), 96))
			.thenIdle(25)
			.thenExecute(() -> assertRunning(h, MOTOR.east(2), 96))
			.thenExecute(() -> {
				dev.travelboy.creategradus.GradusConfig.SPEED_MULTIPLIER.set(1.0);
				dev.travelboy.creategradus.GradusConfig.TIER_OVERRIDES.set(java.util.List.of());
				Tiers.rebuild();
			})
			.thenSucceed();
	}

	/** Raising the limits in the config clears a stall without any block changing (the periodic re-check). */
	@GameTest(template = T, batch = "config_live", timeoutTicks = 200)
	public static void configChangeClearsExistingStall(GameTestHelper h) {
		motor(h, 96);
		line(h, andesite(), andesite());
		h.startSequence()
			.thenWaitUntil(() -> assertStalled(h, MOTOR.east(2), StallReason.Kind.SPEED))
			.thenExecute(() -> {
				dev.travelboy.creategradus.GradusConfig.SPEED_MULTIPLIER.set(2.0);
				Tiers.rebuild();
			})
			.thenWaitUntil(() -> assertRunning(h, MOTOR.east(2), 96))
			.thenExecute(() -> {
				dev.travelboy.creategradus.GradusConfig.SPEED_MULTIPLIER.set(1.0);
				Tiers.rebuild();
			})
			.thenSucceed();
	}

	@GameTest(template = T, batch = "events")
	public static void eventCancelsSteelStall(GameTestHelper h) {
		cancelSteel = true;
		motor(h, 256); // steel allows 192
		line(h, steel(), steel());
		h.startSequence()
			.thenIdle(30)
			.thenExecute(() -> assertRunning(h, MOTOR.east(2), 256))
			.thenExecute(() -> cancelSteel = false)
			.thenSucceed();
	}

	@GameTest(template = T, batch = "break")
	public static void breakActionBreaksOverloadedPart(GameTestHelper h) {
		dev.travelboy.creategradus.GradusConfig.OVERLOAD_ACTION.set(dev.travelboy.creategradus.GradusConfig.OverloadAction.BREAK);
		dev.travelboy.creategradus.GradusConfig.BREAK_AFTER.set(10);
		motor(h, 96);
		line(h, bronze(), andesite(), bronze());
		h.startSequence()
			.thenWaitUntil(() -> h.assertBlockNotPresent(andesite(), MOTOR.east(2)))
			.thenWaitUntil(() -> assertRunning(h, MOTOR.east(1), 96))
			.thenExecute(() -> {
				dev.travelboy.creategradus.GradusConfig.OVERLOAD_ACTION.set(dev.travelboy.creategradus.GradusConfig.OverloadAction.STALL);
				dev.travelboy.creategradus.GradusConfig.BREAK_AFTER.set(100);
			})
			.thenSucceed();
	}
}
