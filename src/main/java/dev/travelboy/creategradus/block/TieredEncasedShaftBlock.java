package dev.travelboy.creategradus.block;

import java.util.function.Supplier;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedShaftBlock;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;

import dev.travelboy.creategradus.registry.GradusBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** A metal shaft in an andesite or brass casing. Keeps its tier; taking the casing off gives the metal shaft back. */
public class TieredEncasedShaftBlock extends EncasedShaftBlock implements TieredPart {
	private final PartTier tier;
	private final Supplier<Block> shaft;

	public TieredEncasedShaftBlock(PartTier tier, Supplier<Block> casing, Supplier<Block> shaft, Properties properties) {
		super(properties, casing);
		this.tier = tier;
		this.shaft = shaft;
	}

	@Override
	public PartTier partTier() {
		return tier;
	}

	@Override
	public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
		if (context.getLevel().isClientSide)
			return InteractionResult.SUCCESS;
		context.getLevel().levelEvent(2001, context.getClickedPos(), Block.getId(state));
		KineticBlockEntity.switchToBlockState(context.getLevel(), context.getClickedPos(),
			shaft.get().defaultBlockState().setValue(AXIS, state.getValue(AXIS)));
		return InteractionResult.SUCCESS;
	}

	@Override
	public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player) {
		if (target instanceof BlockHitResult hit)
			return hit.getDirection().getAxis() == getRotationAxis(state) ? new ItemStack(shaft.get())
				: new ItemStack(getCasing());
		return new ItemStack(shaft.get());
	}

	@Override
	public ItemRequirement getRequiredItems(BlockState state, BlockEntity be) {
		return ItemRequirement.of(shaft.get().defaultBlockState(), be);
	}

	@Override
	public BlockEntityType<? extends KineticBlockEntity> getBlockEntityType() {
		return GradusBlockEntities.TIERED_ENCASED_SHAFT.get();
	}
}
