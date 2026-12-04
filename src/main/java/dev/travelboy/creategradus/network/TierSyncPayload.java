package dev.travelboy.creategradus.network;

import java.util.Map;

import dev.travelboy.creategradus.CreateGradus;
import dev.travelboy.creategradus.tier.Tiers;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Sends the datapack tiers (as JSON text) to clients for tooltips and goggles. */
public record TierSyncPayload(Map<ResourceLocation, String> tiers) implements CustomPacketPayload {
	public static final Type<TierSyncPayload> TYPE = new Type<>(CreateGradus.id("tiers"));

	public static final StreamCodec<ByteBuf, TierSyncPayload> STREAM_CODEC = ByteBufCodecs
		.<ByteBuf, ResourceLocation, String, Map<ResourceLocation, String>>map(java.util.HashMap::new,
			ResourceLocation.STREAM_CODEC, ByteBufCodecs.stringUtf8(65536))
		.map(TierSyncPayload::new, TierSyncPayload::tiers);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void register(RegisterPayloadHandlersEvent event) {
		event.registrar("1").optional().playToClient(TYPE, STREAM_CODEC, TierSyncPayload::handle);
	}

	private static void handle(TierSyncPayload payload, IPayloadContext context) {
		context.enqueueWork(() -> {
			// In single player the integrated server already filled the same map.
			if (net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer() != null)
				return;
			Tiers.load(payload.tiers());
		});
	}
}
