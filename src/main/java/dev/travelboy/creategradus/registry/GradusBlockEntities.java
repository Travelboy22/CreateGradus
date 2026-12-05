package dev.travelboy.creategradus.registry;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.gearbox.GearboxBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.SimpleKineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.BracketedKineticBlockEntity;

import dev.travelboy.creategradus.CreateGradus;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Block entity types for the metal parts. They reuse Create's block entity classes (simple kinetic, gearbox and
 * encased parts) so networks, goggles and contraptions treat them exactly like Create's own; only the renderers
 * and visuals differ, to draw the tier's textures.
 */
public final class GradusBlockEntities {
	public static final DeferredRegister<BlockEntityType<?>> TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, CreateGradus.MOD_ID);

	/** Metal shafts and cogwheels: Create's bracketed kinetic block entity (brackets work as on Create's parts). */
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BracketedKineticBlockEntity>> TIERED_KINETIC =
		TYPES.register("tiered_kinetic", () -> BlockEntityType.Builder
			.of((pos, state) -> new BracketedKineticBlockEntity(GradusBlockEntities.TIERED_KINETIC.get(), pos, state),
				GradusBlocks.simpleParts())
			.build(null));

	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GearboxBlockEntity>> TIERED_GEARBOX =
		TYPES.register("tiered_gearbox", () -> BlockEntityType.Builder
			.of((pos, state) -> new GearboxBlockEntity(GradusBlockEntities.TIERED_GEARBOX.get(), pos, state),
				GradusBlocks.gearboxes())
			.build(null));

	/** Encased metal shafts (as Create's encased shafts). */
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KineticBlockEntity>> TIERED_ENCASED_SHAFT =
		TYPES.register("tiered_encased_shaft", () -> BlockEntityType.Builder
			.of((pos, state) -> new KineticBlockEntity(GradusBlockEntities.TIERED_ENCASED_SHAFT.get(), pos, state),
				GradusBlocks.encased(GradusBlocks.Kind.SHAFT))
			.build(null));

	/** Encased metal cogwheels, small and large (as Create's encased cogwheels). */
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SimpleKineticBlockEntity>> TIERED_ENCASED_COGWHEEL =
		TYPES.register("tiered_encased_cogwheel", () -> BlockEntityType.Builder
			.of((pos, state) -> new SimpleKineticBlockEntity(GradusBlockEntities.TIERED_ENCASED_COGWHEEL.get(), pos, state),
				GradusBlocks.encased(GradusBlocks.Kind.COGWHEEL, GradusBlocks.Kind.LARGE_COGWHEEL))
			.build(null));

	private GradusBlockEntities() {}
}
