package dev.travelboy.creategradus;

import net.minecraftforge.common.ForgeConfigSpec;

/** Server config ({@code <world>/serverconfig/creategradus-server.toml}). The tiers themselves are datapack files. */
public final class GradusConfig {
	public enum StressBasis {
		/** The stress the machines on the network actually use. */
		LOAD,
		/** The stress capacity all generators on the network provide, used or not. */
		CAPACITY
	}

	public static final ForgeConfigSpec SPEC;
	public static final ForgeConfigSpec.BooleanValue LIMIT_SPEED;
	public static final ForgeConfigSpec.BooleanValue LIMIT_STRESS;
	public static final ForgeConfigSpec.EnumValue<StressBasis> STRESS_BASIS;
	public static final ForgeConfigSpec.IntValue CHECK_INTERVAL;

	static {
		ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
		b.comment("Create: Gradus. Tier limits are datapack files in data/<namespace>/gradus/tiers/*.json;",
			"which blocks belong to a tier is set there and by the block tags creategradus:tiers/<tier>.").push("limits");
		LIMIT_SPEED = b.comment("Stall a network when a part turns faster than its tier's max_rpm.")
			.define("limitSpeed", true);
		LIMIT_STRESS = b.comment("Stall a network when its stress is over the max_stress of any part's tier.")
			.define("limitStress", true);
		STRESS_BASIS = b.comment("What is compared with max_stress: LOAD (stress the machines use, default)",
			"or CAPACITY (stress all generators on the network provide, whether used or not).")
			.defineEnum("stressBasis", StressBasis.LOAD);
		CHECK_INTERVAL = b.comment("Every this many ticks each network is checked again, as a safety net",
			"(networks are also checked whenever their stress or capacity changes).")
			.defineInRange("checkIntervalTicks", 20, 1, 1200);
		b.pop();
		SPEC = b.build();
	}

	private GradusConfig() {}

	static boolean loaded() {
		return SPEC.isLoaded();
	}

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
}
