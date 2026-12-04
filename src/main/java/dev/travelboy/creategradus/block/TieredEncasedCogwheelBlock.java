package dev.travelboy.creategradus.block;

import java.util.function.Supplier;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.SimpleKineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogwheelBlock;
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

/** A metal cogwheel (small or large) in an andesite or brass casing. Keeps its tier. */
public class TieredEncasedCogwheelBlock extends EncasedCogwheelBlock implements TieredPart {
	private final PartTier tier;
	private final Supplier<Block> cog;

	public TieredEncasedCogwheelBlock(PartTier tier, boolean large, Supplier<Block> casing, Supplier<Block> cog, Properties properties) {
		super(properties, large, casing);
		this.tier = tier;
		this.cog = cog;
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
			cog.get().defaultBlockState().setValue(AXIS, state.getValue(AXIS)));
		return InteractionResult.SUCCESS;
	}

	@Override
	public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player) {
		if (target instanceof BlockHitResult hit)
			return hit.getDirection().getAxis() != getRotationAxis(state) ? new ItemStack(cog.get())
				: new ItemStack(getCasing());
		return new ItemStack(cog.get());
	}

	@Override
	public ItemRequirement getRequiredItems(BlockState state, BlockEntity be) {
		return ItemRequirement.of(cog.get().defaultBlockState(), be);
	}

	@Override
	public BlockEntityType<? extends SimpleKineticBlockEntity> getBlockEntityType() {
		return GradusBlockEntities.TIERED_ENCASED_COGWHEEL.get();
	}
}
