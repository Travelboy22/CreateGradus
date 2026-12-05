package dev.travelboy.creategradus.tier;

import dev.travelboy.creategradus.CreateGradus;
import dev.travelboy.creategradus.GradusConfig;
import net.minecraft.resources.ResourceLocation;

/**
 * Applies the server config to a tier from a datapack: first {@code speedLimitMultiplier} and
 * {@code stressLimitMultiplier}, then a matching {@code tierOverrides} entry ({@code "<tier id>=<rpm>,<stress>"},
 * 0 = no limit, -1 = keep). A limit of 0 (no limit) stays 0 under the multipliers.
 */
final class TierAdjust {
	private TierAdjust() {}

	static Tier apply(ResourceLocation id, Tier t) {
		float rpm = (float) (t.maxRpm() * GradusConfig.speedMultiplier());
		float stress = (float) (t.maxStress() * GradusConfig.stressMultiplier());
		for (String entry : GradusConfig.tierOverrides()) {
			int eq = entry.indexOf('=');
			if (eq < 0 || !id.toString().equals(entry.substring(0, eq).trim()))
				continue;
			String[] values = entry.substring(eq + 1).split(",");
			try {
				float r = Float.parseFloat(values[0].trim());
				float s = Float.parseFloat(values[1].trim());
				if (r >= 0)
					rpm = r;
				if (s >= 0)
					stress = s;
			} catch (RuntimeException e) {
				CreateGradus.LOGGER.warn("Ignoring bad tierOverrides entry '{}'", entry);
			}
		}
		return new Tier(t.order(), rpm, stress, t.name(), t.color(), t.blocks());
	}
}
