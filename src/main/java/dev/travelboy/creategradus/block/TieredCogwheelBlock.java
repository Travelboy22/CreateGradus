package dev.travelboy.creategradus.block;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.CogWheelBlock;

import dev.travelboy.creategradus.registry.GradusBlockEntities;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** A metal cogwheel, small or large. */
public class TieredCogwheelBlock extends CogWheelBlock implements TieredPart {
	private final PartTier tier;

	public TieredCogwheelBlock(PartTier tier, boolean large, Properties properties) {
		super(large, properties);
		this.tier = tier;
	}

	@Override
	public PartTier partTier() {
		return tier;
	}

	@Override
	public BlockEntityType<? extends KineticBlockEntity> getBlockEntityType() {
		return GradusBlockEntities.TIERED_KINETIC.get();
	}
}
