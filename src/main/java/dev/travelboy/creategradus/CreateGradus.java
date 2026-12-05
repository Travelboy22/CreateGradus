package dev.travelboy.creategradus;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import dev.travelboy.creategradus.book.BookRegistry;
import dev.travelboy.creategradus.client.GradusClient;
import dev.travelboy.creategradus.network.GradusPackets;
import dev.travelboy.creategradus.registry.GradusBlockEntities;
import dev.travelboy.creategradus.registry.GradusBlocks;
import dev.travelboy.creategradus.registry.GradusCreativeTab;
import dev.travelboy.creategradus.tier.TierTooltips;
import dev.travelboy.creategradus.tier.Tiers;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * Create: Gradus. Shafts, cogwheels and gearboxes come in tiers, and each tier has a top speed and a stress limit.
 * A kinetic network that pushes any of its parts past that part's tier stalls (it overstresses) until the part is
 * upgraded or the load or speed comes down. Tiers and the blocks in them are datapack files.
 */
@Mod(CreateGradus.MOD_ID)
public class CreateGradus {
	public static final String MOD_ID = "creategradus";
	public static final Logger LOGGER = LogUtils.getLogger();

	public CreateGradus() {
		IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
		GradusBlocks.BLOCKS.register(modBus);
		GradusBlocks.ITEMS.register(modBus);
		GradusBlockEntities.TYPES.register(modBus);
		GradusCreativeTab.TABS.register(modBus);
		BookRegistry.register(modBus);

		ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, GradusConfig.SPEC);
		ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, GradusClientConfig.SPEC);
		// The server config loads after the datapacks, and can be edited while the world runs: either way the
		// tiers are rebuilt with the new multipliers and overrides and sent to the players again.
		modBus.addListener((net.minecraftforge.fml.event.config.ModConfigEvent.Loading e) -> onConfig(e.getConfig()));
		modBus.addListener((net.minecraftforge.fml.event.config.ModConfigEvent.Reloading e) -> onConfig(e.getConfig()));

		modBus.addListener((FMLCommonSetupEvent e) -> e.enqueueWork(GradusPackets::register));
		modBus.addListener((FMLCommonSetupEvent e) -> e.enqueueWork(GradusBlocks::registerEncasing));
		MinecraftForge.EVENT_BUS.addListener(Tiers::onAddReloadListeners);
		MinecraftForge.EVENT_BUS.addListener(Tiers::onDatapackSync);
		MinecraftForge.EVENT_BUS.addListener(Tiers::onTagsUpdated);
		MinecraftForge.EVENT_BUS.addListener(TierTooltips::onItemTooltip);

		DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> GradusClient.init(modBus));
	}

	private static void onConfig(ModConfig config) {
		if (config.getSpec() == GradusConfig.SPEC)
			Tiers.onConfigChanged();
	}

	public static ResourceLocation id(String path) {
		return new ResourceLocation(MOD_ID, path);
	}
}
