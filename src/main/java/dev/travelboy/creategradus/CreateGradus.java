package dev.travelboy.creategradus;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import dev.travelboy.creategradus.book.BookRegistry;
import dev.travelboy.creategradus.client.GradusClient;
import dev.travelboy.creategradus.network.TierSyncPayload;
import dev.travelboy.creategradus.registry.GradusBlockEntities;
import dev.travelboy.creategradus.registry.GradusBlocks;
import dev.travelboy.creategradus.registry.GradusCreativeTab;
import dev.travelboy.creategradus.tier.TierTooltips;
import dev.travelboy.creategradus.tier.Tiers;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Create: Gradus. Shafts, cogwheels and gearboxes come in tiers, and each tier has a top speed and a stress limit.
 * A kinetic network that pushes any of its parts past that part's tier stalls (it overstresses) until the part is
 * upgraded or the load or speed comes down. Tiers and the blocks in them are datapack files.
 */
@Mod(CreateGradus.MOD_ID)
public class CreateGradus {
	public static final String MOD_ID = "creategradus";
	public static final Logger LOGGER = LogUtils.getLogger();

	public CreateGradus(IEventBus modBus, ModContainer container) {
		GradusBlocks.BLOCKS.register(modBus);
		GradusBlocks.ITEMS.register(modBus);
		GradusBlockEntities.TYPES.register(modBus);
		GradusCreativeTab.TABS.register(modBus);
		BookRegistry.register(modBus);

		container.registerConfig(ModConfig.Type.SERVER, GradusConfig.SPEC);
		container.registerConfig(ModConfig.Type.CLIENT, GradusClientConfig.SPEC);
		// The server config loads after the datapacks, and can be edited while the world runs: either way the
		// tiers are rebuilt with the new multipliers and overrides and sent to the players again.
		modBus.addListener((net.neoforged.fml.event.config.ModConfigEvent.Loading e) -> onConfig(e.getConfig()));
		modBus.addListener((net.neoforged.fml.event.config.ModConfigEvent.Reloading e) -> onConfig(e.getConfig()));

		modBus.addListener(TierSyncPayload::register);
		modBus.addListener((FMLCommonSetupEvent e) -> e.enqueueWork(GradusBlocks::registerEncasing));
		NeoForge.EVENT_BUS.addListener(Tiers::onAddReloadListeners);
		NeoForge.EVENT_BUS.addListener(Tiers::onDatapackSync);
		NeoForge.EVENT_BUS.addListener(Tiers::onTagsUpdated);
		NeoForge.EVENT_BUS.addListener(TierTooltips::onItemTooltip);

		if (FMLEnvironment.dist.isClient())
			GradusClient.init(modBus);
	}

	private static void onConfig(ModConfig config) {
		if (config.getSpec() == GradusConfig.SPEC)
			Tiers.onConfigChanged();
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
