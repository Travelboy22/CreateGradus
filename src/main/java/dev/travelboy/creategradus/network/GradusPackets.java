package dev.travelboy.creategradus.network;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import dev.travelboy.creategradus.CreateGradus;
import dev.travelboy.creategradus.tier.Tiers;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

/** Sends the datapack tiers (as JSON text) to clients for tooltips and goggles. */
public final class GradusPackets {
	private static final String VERSION = "1";
	public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(CreateGradus.id("main"),
		() -> VERSION, v -> true, v -> true);

	private GradusPackets() {}

	public static void register() {
		CHANNEL.messageBuilder(TierSync.class, 0, NetworkDirection.PLAY_TO_CLIENT)
			.encoder(TierSync::encode)
			.decoder(TierSync::decode)
			.consumerMainThread(TierSync::handle)
			.add();
	}

	public record TierSync(Map<ResourceLocation, String> tiers) {
		void encode(FriendlyByteBuf buf) {
			buf.writeMap(tiers, FriendlyByteBuf::writeResourceLocation, (b, s) -> b.writeUtf(s, 65536));
		}

		static TierSync decode(FriendlyByteBuf buf) {
			return new TierSync(buf.readMap(HashMap::new, FriendlyByteBuf::readResourceLocation, b -> b.readUtf(65536)));
		}

		void handle(Supplier<NetworkEvent.Context> ctx) {
			// In single player the integrated server already filled the same map.
			if (net.minecraftforge.server.ServerLifecycleHooks.getCurrentServer() == null)
				Tiers.load(tiers);
			ctx.get().setPacketHandled(true);
		}
	}
}
