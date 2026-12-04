package dev.travelboy.creategradus.book;

import com.google.gson.JsonObject;

import dev.travelboy.creategradus.CreateGradus;
import net.minecraft.advancements.critereon.AbstractCriterionTriggerInstance;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.advancements.critereon.SerializationContext;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * Advancement criterion {@code creategradus:gradus} with an {@code event} name, used by the tasks in The Wright's
 * Gradus. Events: network_stalled (a network near the player stalls on a tier limit), stall_cleared (it runs again).
 */
public class GradusTrigger extends SimpleCriterionTrigger<GradusTrigger.Instance> {
	public static final ResourceLocation ID = CreateGradus.id("gradus");
	public static final GradusTrigger INSTANCE = new GradusTrigger();
	private static final double NEARBY = 32;

	public static class Instance extends AbstractCriterionTriggerInstance {
		private final String event;

		public Instance(ContextAwarePredicate player, String event) {
			super(ID, player);
			this.event = event;
		}

		@Override
		public JsonObject serializeToJson(SerializationContext ctx) {
			JsonObject json = super.serializeToJson(ctx);
			json.addProperty("event", event);
			return json;
		}
	}

	@Override
	public ResourceLocation getId() {
		return ID;
	}

	@Override
	protected Instance createInstance(JsonObject json, ContextAwarePredicate player, DeserializationContext ctx) {
		return new Instance(player, GsonHelper.getAsString(json, "event"));
	}

	public void trigger(ServerPlayer player, String event) {
		trigger(player, inst -> inst.event.equals(event));
	}

	/** Fires {@code event} for every real player near {@code pos}. */
	public static void fireNear(Level level, BlockPos pos, String event) {
		if (!(level instanceof ServerLevel server) || pos == null)
			return;
		for (ServerPlayer p : server.getEntitiesOfClass(ServerPlayer.class, new AABB(pos).inflate(NEARBY)))
			if (!(p instanceof net.minecraftforge.common.util.FakePlayer))
				INSTANCE.trigger(p, event);
	}
}
