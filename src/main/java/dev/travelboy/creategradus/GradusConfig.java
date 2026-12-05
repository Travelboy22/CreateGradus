package dev.travelboy.creategradus;

import java.util.List;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Server config ({@code <world>/serverconfig/creategradus-server.toml}, defaults for new worlds in
 * {@code defaultconfigs/}). The tiers themselves are datapack files ({@code data/<namespace>/gradus/tiers/*.json});
 * the options here switch the limits on or off, scale or override the tier numbers, and decide what an overload does.
 * The getters fall back to the defaults while the config isn't loaded yet (for example in a client-only context).
 */
public final class GradusConfig {
	public enum StressBasis {
		/** The stress the machines on the network actually use. */
		LOAD,
		/** The stress capacity all generators on the network provide, used or not. */
		CAPACITY
	}

	public enum OverloadAction {
		/** The whole network stops (shows as overstressed) until the cause is fixed. */
		STALL,
		/** The network stalls, and if it is still stalled after breakAfterTicks the part that caused it breaks. */
		BREAK
	}

	public static final ModConfigSpec SPEC;
	public static final ModConfigSpec.BooleanValue LIMIT_SPEED;
	public static final ModConfigSpec.BooleanValue LIMIT_STRESS;
	public static final ModConfigSpec.EnumValue<StressBasis> STRESS_BASIS;
	public static final ModConfigSpec.IntValue CHECK_INTERVAL;
	public static final ModConfigSpec.DoubleValue SPEED_MULTIPLIER;
	public static final ModConfigSpec.DoubleValue STRESS_MULTIPLIER;
	public static final ModConfigSpec.ConfigValue<List<? extends String>> TIER_OVERRIDES;
	public static final ModConfigSpec.EnumValue<OverloadAction> OVERLOAD_ACTION;
	public static final ModConfigSpec.IntValue BREAK_AFTER;
	public static final ModConfigSpec.BooleanValue BREAK_DROPS;

	static {
		ModConfigSpec.Builder b = new ModConfigSpec.Builder();
		b.comment("Create: Gradus. Tier limits are datapack files in data/<namespace>/gradus/tiers/*.json;",
			"which blocks belong to a tier is set there and by the block tags creategradus:tiers/<tier>.").push("limits");
		LIMIT_SPEED = b.comment("Stall a network when a part turns faster than its tier's max_rpm. Default: true")
			.define("limitSpeed", true);
		LIMIT_STRESS = b.comment("Stall a network when its stress is over the max_stress of any part's tier. Default: true")
			.define("limitStress", true);
		STRESS_BASIS = b.comment("What is compared with max_stress: LOAD (stress the machines use)",
			"or CAPACITY (stress all generators on the network provide, whether used or not). Default: LOAD")
			.defineEnum("stressBasis", StressBasis.LOAD);
		CHECK_INTERVAL = b.comment("Every this many ticks each network is checked again, as a safety net",
			"(networks are also checked whenever their stress or capacity changes). Default: 20, range 1 to 1200")
			.defineInRange("checkIntervalTicks", 20, 1, 1200);
		b.pop();

		b.comment("Change the numbers in the tier files without editing them.").push("tiers");
		SPEED_MULTIPLIER = b.comment("Every tier's max_rpm is multiplied by this. Default: 1.0, range 0.01 to 100")
			.defineInRange("speedLimitMultiplier", 1.0, 0.01, 100.0);
		STRESS_MULTIPLIER = b.comment("Every tier's max_stress is multiplied by this. Default: 1.0, range 0.01 to 100")
			.defineInRange("stressLimitMultiplier", 1.0, 0.01, 100.0);
		TIER_OVERRIDES = b.comment("Set one tier's limits directly, after the multipliers: \"<tier id>=<max_rpm>,<max_stress>\".",
			"0 means no limit, -1 keeps the tier file's number. Example: [\"creategradus:bronze=128,6000\", \"creategradus:andesite=-1,0\"]",
			"Default: empty")
			.defineListAllowEmpty("tierOverrides", List.of(), () -> "creategradus:bronze=96,4096",
				o -> o instanceof String s && s.matches("[a-z0-9_.-]+:[a-z0-9_./-]+=-?[0-9.]+,-?[0-9.]+"));
		b.pop();

		b.comment("What happens when a part is pushed past its tier.").push("overload");
		OVERLOAD_ACTION = b.comment("STALL: the network stops until it is fixed. BREAK: it stalls, and if it is still",
			"stalled after breakAfterTicks the part that caused it breaks (and the rest of the network runs again). Default: STALL")
			.defineEnum("overloadAction", OverloadAction.STALL);
		BREAK_AFTER = b.comment("With BREAK: how long a network stays stalled before the part breaks. Default: 100 (5 seconds), range 0 to 72000")
			.defineInRange("breakAfterTicks", 100, 0, 72000);
		BREAK_DROPS = b.comment("With BREAK: the broken part drops as an item. Default: true")
			.define("breakDropsItem", true);
		b.pop();
		SPEC = b.build();
	}

	private GradusConfig() {}

	public static boolean limitSpeed() {
		return !SPEC.isLoaded() || LIMIT_SPEED.get();
	}

	public static boolean limitStress() {
		return !SPEC.isLoaded() || LIMIT_STRESS.get();
	}

	public static StressBasis stressBasis() {
		return SPEC.isLoaded() ? STRESS_BASIS.get() : StressBasis.LOAD;
	}

	public static int checkInterval() {
		return SPEC.isLoaded() ? CHECK_INTERVAL.get() : 20;
	}

	public static double speedMultiplier() {
		return SPEC.isLoaded() ? SPEED_MULTIPLIER.get() : 1.0;
	}

	public static double stressMultiplier() {
		return SPEC.isLoaded() ? STRESS_MULTIPLIER.get() : 1.0;
	}

	public static List<? extends String> tierOverrides() {
		return SPEC.isLoaded() ? TIER_OVERRIDES.get() : List.of();
	}

	public static OverloadAction overloadAction() {
		return SPEC.isLoaded() ? OVERLOAD_ACTION.get() : OverloadAction.STALL;
	}

	public static int breakAfterTicks() {
		return SPEC.isLoaded() ? BREAK_AFTER.get() : 100;
	}

	public static boolean breakDrops() {
		return !SPEC.isLoaded() || BREAK_DROPS.get();
	}
}
