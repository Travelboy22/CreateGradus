package dev.travelboy.creategradus.stall;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceLocation;

/**
 * Why a network is stalled: the part at {@code pos} (block {@code block}, tier {@code tier}) has a limit of
 * {@code limit} and sees {@code value}, in RPM ({@link Kind#SPEED}) or SU ({@link Kind#STRESS}).
 */
public record StallReason(Kind kind, ResourceLocation tier, ResourceLocation block, BlockPos pos, float value, float limit) {
	public enum Kind {
		SPEED, STRESS
	}

	public CompoundTag toTag() {
		CompoundTag t = new CompoundTag();
		t.putString("Kind", kind.name());
		t.putString("Tier", tier.toString());
		t.putString("Block", block.toString());
		t.put("Pos", NbtUtils.writeBlockPos(pos));
		t.putFloat("Value", value);
		t.putFloat("Limit", limit);
		return t;
	}

	public static StallReason fromTag(CompoundTag t) {
		Kind kind;
		try {
			kind = Kind.valueOf(t.getString("Kind"));
		} catch (IllegalArgumentException e) {
			kind = Kind.STRESS;
		}
		ResourceLocation tier = ResourceLocation.tryParse(t.getString("Tier"));
		ResourceLocation block = ResourceLocation.tryParse(t.getString("Block"));
		BlockPos pos = NbtUtils.readBlockPos(t, "Pos").orElse(BlockPos.ZERO);
		return new StallReason(kind, tier == null ? ResourceLocation.withDefaultNamespace("missing") : tier,
			block == null ? ResourceLocation.withDefaultNamespace("air") : block, pos, t.getFloat("Value"), t.getFloat("Limit"));
	}

	/** Same cause (ignores small changes of the measured value). */
	public boolean sameCause(StallReason o) {
		return o != null && kind == o.kind && tier.equals(o.tier) && block.equals(o.block) && pos.equals(o.pos)
			&& limit == o.limit && Math.abs(value - o.value) < 0.5f;
	}
}
