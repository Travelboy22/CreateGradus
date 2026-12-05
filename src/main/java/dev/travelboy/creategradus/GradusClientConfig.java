package dev.travelboy.creategradus;

import net.minecraftforge.common.ForgeConfigSpec;

/** Client config ({@code config/creategradus-client.toml}): what the tooltips and goggles show. */
public final class GradusClientConfig {
	public static final ForgeConfigSpec SPEC;
	public static final ForgeConfigSpec.BooleanValue ITEM_TOOLTIPS;
	public static final ForgeConfigSpec.BooleanValue GOGGLE_TIER;

	static {
		ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
		ITEM_TOOLTIPS = b.comment("Show a part's tier and limits in its item tooltip. Default: true")
			.define("itemTooltips", true);
		GOGGLE_TIER = b.comment("Show a part's tier, speed and stress against its limits when looking at it with",
			"Engineer's Goggles. The reason a network stalled is always shown. Default: true")
			.define("goggleTierInfo", true);
		SPEC = b.build();
	}

	private GradusClientConfig() {}

	public static boolean itemTooltips() {
		return !SPEC.isLoaded() || ITEM_TOOLTIPS.get();
	}

	public static boolean goggleTier() {
		return !SPEC.isLoaded() || GOGGLE_TIER.get();
	}
}
