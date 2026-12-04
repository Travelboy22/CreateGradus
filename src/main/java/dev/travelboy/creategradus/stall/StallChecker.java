package dev.travelboy.creategradus.stall;

import java.util.Collection;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import dev.travelboy.creategradus.GradusConfig;
import dev.travelboy.creategradus.tier.Tier;
import dev.travelboy.creategradus.tier.Tiers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.Level;

/** Finds the part of a network that is past its tier's limits. */
public final class StallChecker {
	private static final float EPSILON = 0.01f;

	private StallChecker() {}

	/**
	 * The reason the network must stall, or null. When several parts are over, the one of the weakest tier wins
	 * (speed before stress), so the message points at the part to upgrade first.
	 */
	public static StallReason check(Collection<KineticBlockEntity> members, float stress, float capacity) {
		boolean speed = GradusConfig.limitSpeed();
		boolean stressOn = GradusConfig.limitStress();
		if (!speed && !stressOn)
			return null;
		float basis = GradusConfig.stressBasis() == GradusConfig.StressBasis.CAPACITY ? capacity : stress;
		StallReason best = null;
		int bestOrder = Integer.MAX_VALUE;
		for (KineticBlockEntity be : members) {
			Level level = be.getLevel();
			if (level == null || level.isClientSide || be.isRemoved())
				continue;
			var entry = Tiers.of(be.getBlockState().getBlock());
			if (entry.isEmpty())
				continue;
			Tier t = entry.get().tier();
			StallReason r = null;
			float rpm = Math.abs(be.getTheoreticalSpeed());
			if (speed && t.limitsSpeed() && rpm > t.maxRpm() + EPSILON)
				r = new StallReason(StallReason.Kind.SPEED, entry.get().id(),
					BuiltInRegistries.BLOCK.getKey(be.getBlockState().getBlock()), be.getBlockPos(), rpm, t.maxRpm());
			else if (stressOn && t.limitsStress() && basis > t.maxStress() + EPSILON)
				r = new StallReason(StallReason.Kind.STRESS, entry.get().id(),
					BuiltInRegistries.BLOCK.getKey(be.getBlockState().getBlock()), be.getBlockPos(), basis, t.maxStress());
			if (r == null)
				continue;
			int order = t.order() * 2 + (r.kind() == StallReason.Kind.SPEED ? 0 : 1);
			if (best == null || order < bestOrder || (order == bestOrder && r.pos().asLong() < best.pos().asLong())) {
				best = r;
				bestOrder = order;
			}
		}
		return best;
	}
}
