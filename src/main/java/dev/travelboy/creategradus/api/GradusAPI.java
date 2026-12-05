package dev.travelboy.creategradus.api;

import java.util.List;

import dev.travelboy.creategradus.stall.GradusKinetic;
import dev.travelboy.creategradus.stall.StallReason;
import dev.travelboy.creategradus.tier.Tier;
import dev.travelboy.creategradus.tier.Tiers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/**
 * Read-only helpers for other mods and scripts. In KubeJS this class is the binding {@code Gradus}. Tier numbers are
 * the effective ones (tier file plus server config). To change tiers use the data files, tags and config; to react
 * to stalls use the events in this package.
 */
public final class GradusAPI {
	private GradusAPI() {}

	/** All tier ids, weakest first, e.g. {@code ["creategradus:andesite", "creategradus:bronze", ...]}. */
	public static List<String> getTiers() {
		return Tiers.sorted().stream().map(e -> e.id().toString()).toList();
	}

	/** The tier of a block (by id, e.g. {@code "create:shaft"}), or null when it is in none. */
	public static String getTierOf(String blockId) {
		ResourceLocation id = ResourceLocation.tryParse(blockId);
		if (id == null || !BuiltInRegistries.BLOCK.containsKey(id))
			return null;
		return getTierOfBlock(BuiltInRegistries.BLOCK.get(id));
	}

	public static String getTierOfBlock(Block block) {
		return Tiers.of(block).map(e -> e.id().toString()).orElse(null);
	}

	/** The tier's top speed in RPM; 0 means no limit, -1 an unknown tier. */
	public static float getMaxRpm(String tierId) {
		Tier t = tier(tierId);
		return t == null ? -1 : t.maxRpm();
	}

	/** The tier's stress limit in SU; 0 means no limit, -1 an unknown tier. */
	public static float getMaxStress(String tierId) {
		Tier t = tier(tierId);
		return t == null ? -1 : t.maxStress();
	}

	/** Why the network of the kinetic block at this position is stalled, or null if it isn't (or isn't kinetic). */
	public static StallReason getStallReason(Level level, BlockPos pos) {
		return level.getBlockEntity(pos) instanceof GradusKinetic k ? k.gradus$stall() : null;
	}

	public static boolean isStalled(Level level, BlockPos pos) {
		return getStallReason(level, pos) != null;
	}

	private static Tier tier(String tierId) {
		ResourceLocation id = ResourceLocation.tryParse(tierId);
		return id == null ? null : Tiers.all().get(id);
	}
}
