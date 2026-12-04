package dev.travelboy.creategradus.block;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.ShaftBlock;

import dev.travelboy.creategradus.registry.GradusBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;

/**
 * A metal shaft. Andesite and brass casings turn it into this mod's encased metal shaft of the same tier. Create's
 * metal girder is refused: its girder shaft is an andesite part, so it would quietly lower the tier.
 */
public class TieredShaftBlock extends ShaftBlock implements TieredPart {
	private final PartTier tier;

	public TieredShaftBlock(PartTier tier, Properties properties) {
		super(properties);
		this.tier = tier;
	}

	@Override
	public PartTier partTier() {
		return tier;
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		BlockState state = super.getStateForPlacement(context);
		// Create turns a shaft placed in front of a steam engine into its powered shaft; keep ours.
		if (state != null && AllBlocks.POWERED_SHAFT.has(state))
			return defaultBlockState().setValue(AXIS, state.getValue(AXIS))
				.setValue(BlockStateProperties.WATERLOGGED, state.getValue(BlockStateProperties.WATERLOGGED));
		return state;
	}

	@Override
	protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
		InteractionHand hand, BlockHitResult hitResult) {
		if (AllBlocks.METAL_GIRDER.isIn(stack))
			return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
		return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
	}

	@Override
	public BlockEntityType<? extends KineticBlockEntity> getBlockEntityType() {
		return GradusBlockEntities.TIERED_KINETIC.get();
	}
}
