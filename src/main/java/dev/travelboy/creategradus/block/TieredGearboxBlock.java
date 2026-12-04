package dev.travelboy.creategradus.block;

import java.util.List;
import java.util.function.Supplier;

import com.simibubi.create.content.kinetics.gearbox.GearboxBlock;
import com.simibubi.create.content.kinetics.gearbox.GearboxBlockEntity;

import dev.travelboy.creategradus.registry.GradusBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.HitResult;

/** A metal gearbox; like Create's, a sideways gearbox drops the vertical gearbox item. */
public class TieredGearboxBlock extends GearboxBlock implements TieredPart {
	private final PartTier tier;
	private final Supplier<Item> verticalItem;

	public TieredGearboxBlock(PartTier tier, Supplier<Item> verticalItem, Properties properties) {
		super(properties);
		this.tier = tier;
		this.verticalItem = verticalItem;
	}

	@Override
	public PartTier partTier() {
		return tier;
	}

	@Override
	public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
		List<ItemStack> drops = super.getDrops(state, builder);
		if (state.getValue(AXIS) == Axis.Y)
			return drops;
		// Create's override swaps in its own vertical gearbox; use ours.
		return List.of(new ItemStack(verticalItem.get()));
	}

	@Override
	public ItemStack getCloneItemStack(BlockState state, HitResult target, BlockGetter level, BlockPos pos, Player player) {
		return state.getValue(AXIS) == Axis.Y ? new ItemStack(this) : new ItemStack(verticalItem.get());
	}

	@Override
	public BlockEntityType<? extends GearboxBlockEntity> getBlockEntityType() {
		return GradusBlockEntities.TIERED_GEARBOX.get();
	}
}
