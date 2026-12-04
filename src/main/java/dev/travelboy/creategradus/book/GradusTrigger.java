package dev.travelboy.creategradus.book;

import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * Advancement criterion {@code creategradus:gradus} with an {@code event} name, used by the tasks in The Wright's
 * Gradus. Events: network_stalled (a network near the player stalls on a tier limit), stall_cleared (it runs again).
 */
public class GradusTrigger extends SimpleCriterionTrigger<GradusTrigger.Instance> {
	private static final double NEARBY = 32;

	public record Instance(Optional<ContextAwarePredicate> player, String event) implements SimpleInstance {
		public static final Codec<Instance> CODEC = RecordCodecBuilder.create(i -> i.group(
			EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(Instance::player),
			Codec.STRING.fieldOf("event").forGetter(Instance::event)
		).apply(i, Instance::new));
	}

	@Override
	public Codec<Instance> codec() {
		return Instance.CODEC;
	}

	public void trigger(ServerPlayer player, String event) {
		trigger(player, inst -> inst.event().equals(event));
	}

	/** Fires {@code event} for every real player near {@code pos}. */
	public static void fireNear(Level level, BlockPos pos, String event) {
		if (!(level instanceof ServerLevel server) || pos == null)
			return;
		for (ServerPlayer p : server.getEntitiesOfClass(ServerPlayer.class, new AABB(pos).inflate(NEARBY)))
			if (!(p instanceof net.neoforged.neoforge.common.util.FakePlayer))
				BookRegistry.GRADUS_TRIGGER.get().trigger(p, event);
	}
}
