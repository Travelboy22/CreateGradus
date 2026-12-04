package dev.travelboy.creategradus.client;

import com.simibubi.create.content.kinetics.gearbox.GearboxRenderer;
import com.simibubi.create.content.kinetics.gearbox.GearboxVisual;
import com.simibubi.create.content.kinetics.simpleRelays.BracketedKineticBlockModel;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import dev.travelboy.creategradus.registry.GradusBlockEntities;
import dev.travelboy.creategradus.registry.GradusBlocks;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;

public final class GradusClient {
	private GradusClient() {}

	public static void init(IEventBus modBus) {
		GradusPartials.init();
		modBus.addListener(GradusClient::registerRenderers);
		modBus.addListener(GradusClient::clientSetup);
		modBus.addListener(GradusClient::wrapModels);
	}

	private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerBlockEntityRenderer(GradusBlockEntities.TIERED_KINETIC.get(), TieredKineticRenderer::new);
		event.registerBlockEntityRenderer(GradusBlockEntities.TIERED_GEARBOX.get(), GearboxRenderer::new);
	}

	private static void clientSetup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> {
			SimpleBlockEntityVisualizer.builder(GradusBlockEntities.TIERED_KINETIC.get())
				.factory(TieredKineticVisual::create)
				.skipVanillaRender(be -> false)
				.apply();
			SimpleBlockEntityVisualizer.builder(GradusBlockEntities.TIERED_GEARBOX.get())
				.factory(GearboxVisual::new)
				.skipVanillaRender(be -> false)
				.apply();
		});
	}

	/**
	 * Like Create's shafts and cogs, the block models only draw a bracket in the world (the part itself is drawn
	 * turning by the visual); items, contraptions and ponder still get the whole model.
	 */
	private static void wrapModels(ModelEvent.ModifyBakingResult event) {
		var models = event.getModels();
		for (Block block : GradusBlocks.simpleParts()) {
			for (BlockState state : block.getStateDefinition().getPossibleStates()) {
				ModelResourceLocation loc = BlockModelShaper.stateToModelLocation(state);
				BakedModel model = models.get(loc);
				if (model != null && !(model instanceof BracketedKineticBlockModel))
					models.put(loc, new BracketedKineticBlockModel(model));
			}
		}
	}
}
