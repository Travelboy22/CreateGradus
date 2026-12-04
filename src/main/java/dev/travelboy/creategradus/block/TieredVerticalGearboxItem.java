package dev.travelboy.creategradus.block;

import java.util.Map;

import com.simibubi.create.content.kinetics.base.IRotate;

import net.createmod.catnip.data.Iterate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Places a metal gearbox on a horizontal axis, the way Create's vertical gearbox does. */
public class TieredVerticalGearboxItem extends BlockItem {
	public TieredVerticalGearboxItem(Block gearbox, Properties properties) {
		super(gearbox, properties);
	}

	@Override
	public String getDescriptionId() {
		return getOrCreateDescriptionId();
	}

	@Override
	public void registerBlocks(Map<Block, Item> map, Item item) {
		// The plain gearbox item stands for the block.
	}

	@Override
	protected boolean updateCustomBlockEntityTag(BlockPos pos, Level level, Player player, ItemStack stack, BlockState state) {
		Axis preferred = null;
		for (Direction side : Iterate.horizontalDirections) {
			BlockState other = level.getBlockState(pos.relative(side));
			if (other.getBlock() instanceof IRotate rotate
				&& rotate.hasShaftTowards(level, pos.relative(side), other, side.getOpposite())) {
				if (preferred != null && preferred != side.getAxis()) {
					preferred = null;
					break;
				}
				preferred = side.getAxis();
			}
		}
		Axis axis = preferred == null
			? (player == null ? Axis.X : player.getDirection().getClockWise().getAxis())
			: (preferred == Axis.X ? Axis.Z : Axis.X);
		level.setBlockAndUpdate(pos, state.setValue(BlockStateProperties.AXIS, axis));
		return super.updateCustomBlockEntityTag(pos, level, player, stack, state);
	}
}
