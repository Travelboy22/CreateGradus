package dev.travelboy.creategradus.client;

import java.util.EnumMap;
import java.util.Map;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.travelboy.creategradus.CreateGradus;
import dev.travelboy.creategradus.block.PartTier;

/** The rotating models of the metal parts, the same pieces Create uses for its own shafts and cogwheels. */
public final class GradusPartials {
	public record Set(PartialModel shaft, PartialModel cogwheel, PartialModel largeCogwheelShaftless, PartialModel cogwheelShaft) {}

	public static final Map<PartTier, Set> BY_TIER = new EnumMap<>(PartTier.class);

	static {
		for (PartTier tier : PartTier.values()) {
			String p = "block/" + tier.id() + "/";
			BY_TIER.put(tier, new Set(
				PartialModel.of(CreateGradus.id(p + "shaft")),
				PartialModel.of(CreateGradus.id(p + "cogwheel")),
				PartialModel.of(CreateGradus.id(p + "large_cogwheel_shaftless")),
				PartialModel.of(CreateGradus.id(p + "cogwheel_shaft"))));
		}
	}

	public static void init() {}

	private GradusPartials() {}
}
