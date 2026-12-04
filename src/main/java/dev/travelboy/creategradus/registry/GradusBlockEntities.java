package dev.travelboy.creategradus.registry;

import com.simibubi.create.content.kinetics.gearbox.GearboxBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.BracketedKineticBlockEntity;

import dev.travelboy.creategradus.CreateGradus;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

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

	private GradusBlockEntities() {}
}
