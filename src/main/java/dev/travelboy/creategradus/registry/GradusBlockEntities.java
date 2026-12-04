package dev.travelboy.creategradus.registry;

import com.simibubi.create.content.kinetics.gearbox.GearboxBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.BracketedKineticBlockEntity;

import dev.travelboy.creategradus.CreateGradus;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class GradusBlockEntities {
	public static final DeferredRegister<BlockEntityType<?>> TYPES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, CreateGradus.MOD_ID);

	/** Metal shafts and cogwheels: Create's bracketed kinetic block entity (brackets work as on Create's parts). */
	public static final RegistryObject<BlockEntityType<BracketedKineticBlockEntity>> TIERED_KINETIC =
		TYPES.register("tiered_kinetic", () -> BlockEntityType.Builder
			.of((pos, state) -> new BracketedKineticBlockEntity(GradusBlockEntities.TIERED_KINETIC.get(), pos, state),
				GradusBlocks.simpleParts())
			.build(null));

	public static final RegistryObject<BlockEntityType<GearboxBlockEntity>> TIERED_GEARBOX =
		TYPES.register("tiered_gearbox", () -> BlockEntityType.Builder
			.of((pos, state) -> new GearboxBlockEntity(GradusBlockEntities.TIERED_GEARBOX.get(), pos, state),
				GradusBlocks.gearboxes())
			.build(null));

	private GradusBlockEntities() {}
}
