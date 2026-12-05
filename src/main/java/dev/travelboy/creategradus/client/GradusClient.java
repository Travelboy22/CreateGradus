package dev.travelboy.creategradus.client;

import com.simibubi.create.AllSpriteShifts;
import com.simibubi.create.CreateClient;
import com.simibubi.create.content.decoration.encasing.EncasedCTBehaviour;
import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
import com.simibubi.create.content.kinetics.simpleRelays.BracketedKineticBlockModel;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogCTBehaviour;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogwheelBlock;
import com.simibubi.create.foundation.block.connected.CTModel;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.ConnectedTextureBehaviour;

import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import dev.travelboy.creategradus.registry.GradusBlockEntities;
import dev.travelboy.creategradus.registry.GradusBlocks;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;

/**
 * Client-side setup: block entity renderers and Flywheel visuals for the metal parts (each tier draws its own shaft,
 * cog and gearbox models through {@link GradusPartials}), connected casing textures and render layers for the
 * encased parts, the baked-model wrappers that match Create's bracketed shafts, the Ponder plugin and the guide
 * book's recipe flags. Only called on the physical client.
 */
public final class GradusClient {
	private GradusClient() {}

	public static void init(IEventBus modBus) {
		GradusPartials.init();
		BookFlags.init();
		net.createmod.ponder.foundation.PonderIndex.addPlugin(new dev.travelboy.creategradus.client.ponder.GradusPonderPlugin());
		net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(BookFlags::onRecipesUpdated);
		modBus.addListener(GradusClient::registerRenderers);
		modBus.addListener(GradusClient::clientSetup);
		modBus.addListener(GradusClient::wrapModels);
	}

	private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerBlockEntityRenderer(GradusBlockEntities.TIERED_KINETIC.get(), TieredKineticRenderer::new);
		event.registerBlockEntityRenderer(GradusBlockEntities.TIERED_GEARBOX.get(), TieredGearboxRenderer::new);
		event.registerBlockEntityRenderer(GradusBlockEntities.TIERED_ENCASED_SHAFT.get(), TieredEncasedRenderer::new);
		event.registerBlockEntityRenderer(GradusBlockEntities.TIERED_ENCASED_COGWHEEL.get(), TieredEncasedRenderer::new);
	}

	private static void clientSetup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> {
			SimpleBlockEntityVisualizer.builder(GradusBlockEntities.TIERED_KINETIC.get())
				.factory(TieredKineticVisual::create)
				.skipVanillaRender(be -> false)
				.apply();
			SimpleBlockEntityVisualizer.builder(GradusBlockEntities.TIERED_GEARBOX.get())
				.factory(TieredGearboxVisual::new)
				.skipVanillaRender(be -> false)
				.apply();
			SimpleBlockEntityVisualizer.builder(GradusBlockEntities.TIERED_ENCASED_SHAFT.get())
				.factory((ctx, be, pt) -> new SingleAxisRotatingVisual<>(ctx, be, pt, Models.partial(GradusPartials.of(be.getBlockState()).shaft())))
				.skipVanillaRender(be -> false)
				.apply();
			SimpleBlockEntityVisualizer.builder(GradusBlockEntities.TIERED_ENCASED_COGWHEEL.get())
				.factory(TieredEncasedCogVisual::new)
				.skipVanillaRender(be -> false)
				.apply();
			// Casings next to each other join up, as Create's encased parts do.
			for (GradusBlocks.Encased e : GradusBlocks.ENCASED) {
				if (e.kind() != GradusBlocks.Kind.SHAFT) // the cog shows through the casing's cut-out sides
					net.minecraft.client.renderer.ItemBlockRenderTypes.setRenderLayer(e.block().get(),
						net.minecraft.client.renderer.RenderType.cutoutMipped());
				CTSpriteShiftEntry shift = casingShift(e);
				if (e.kind() == GradusBlocks.Kind.SHAFT)
					CreateClient.CASING_CONNECTIVITY.make(e.block().get(), shift,
						(s, f) -> f.getAxis() != s.getValue(RotatedPillarKineticBlock.AXIS));
				else
					CreateClient.CASING_CONNECTIVITY.make(e.block().get(), shift,
						(s, f) -> f.getAxis() == s.getValue(EncasedCogwheelBlock.AXIS) && !s.getValue(
							f.getAxisDirection() == AxisDirection.POSITIVE ? EncasedCogwheelBlock.TOP_SHAFT : EncasedCogwheelBlock.BOTTOM_SHAFT));
			}
		});
	}

	private static CTSpriteShiftEntry casingShift(GradusBlocks.Encased e) {
		return e.casing().equals("brass") ? AllSpriteShifts.BRASS_CASING : AllSpriteShifts.ANDESITE_CASING;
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
		// Connected casing textures, as on Create's encased shafts and large cogwheels (small ones have none).
		for (GradusBlocks.Encased e : GradusBlocks.ENCASED) {
			if (e.kind() == GradusBlocks.Kind.COGWHEEL)
				continue;
			ConnectedTextureBehaviour ct = e.kind() == GradusBlocks.Kind.SHAFT ? new EncasedCTBehaviour(casingShift(e))
				: new EncasedCogCTBehaviour(casingShift(e));
			for (BlockState state : e.block().get().getStateDefinition().getPossibleStates()) {
				ModelResourceLocation loc = BlockModelShaper.stateToModelLocation(state);
				BakedModel model = models.get(loc);
				if (model != null && !(model instanceof CTModel))
					models.put(loc, new CTModel(model, ct));
			}
		}
	}
}
