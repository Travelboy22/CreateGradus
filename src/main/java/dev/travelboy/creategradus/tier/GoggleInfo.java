package dev.travelboy.creategradus.tier;

import java.util.List;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.item.TooltipHelper;
import com.simibubi.create.foundation.utility.CreateLang;

import dev.travelboy.creategradus.GradusConfig;
import dev.travelboy.creategradus.stall.StallReason;
import net.createmod.catnip.lang.FontHelper.Palette;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** The goggle lines for tiered parts and for stalled networks. */
public final class GoggleInfo {
	private GoggleInfo() {}

	/** Adds the part's tier, its speed and the network stress against the tier's limits. */
	public static boolean addTier(List<Component> tooltip, KineticBlockEntity be, float stress, float capacity, boolean headerAdded) {
		if (!dev.travelboy.creategradus.GradusClientConfig.goggleTier())
			return false;
		var entry = Tiers.of(be.getBlockState().getBlock());
		if (entry.isEmpty())
			return false;
		Tier t = entry.get().tier();
		if (!headerAdded)
			CreateLang.translate("gui.goggles.kinetic_stats").forGoggles(tooltip);
		CreateLang.builder().add(Component.translatable("creategradus.goggles.tier", entry.get().tier().displayName(entry.get().id())))
			.style(ChatFormatting.GRAY).forGoggles(tooltip);
		float rpm = Math.abs(be.getTheoreticalSpeed());
		CreateLang.builder().add(t.limitsSpeed()
				? Component.translatable("creategradus.goggles.speed", value(rpm, rpm > t.maxRpm()), TierTooltips.rpm(t.maxRpm()))
				: Component.translatable("creategradus.goggles.speed_free", value(rpm, false)))
			.style(ChatFormatting.DARK_GRAY).forGoggles(tooltip, 1);
		boolean byCapacity = GradusConfig.stressBasis() == GradusConfig.StressBasis.CAPACITY;
		float basis = byCapacity ? capacity : stress;
		String key = byCapacity ? "creategradus.goggles.capacity" : "creategradus.goggles.stress";
		CreateLang.builder().add(t.limitsStress()
				? Component.translatable(key, value(basis, basis > t.maxStress()), TierTooltips.su(t.maxStress()))
				: Component.translatable(key + "_free", value(basis, false)))
			.style(ChatFormatting.DARK_GRAY).forGoggles(tooltip, 1);
		return true;
	}

	private static MutableComponent value(float v, boolean over) {
		return Component.literal(CreateLang.number(v).string()).withStyle(over ? ChatFormatting.RED : ChatFormatting.AQUA);
	}

	/** Replaces Create's "network overstressed" hint with the part and the limit that stalled it. */
	public static void addStall(List<Component> tooltip, StallReason r) {
		CreateLang.builder().add(Component.translatable("creategradus.goggles.stalled")).style(ChatFormatting.GOLD).forGoggles(tooltip);
		Component block = BuiltInRegistries.BLOCK.get(r.block()).getName();
		Component tier = Tiers.all().containsKey(r.tier())
			? Tiers.all().get(r.tier()).displayName(r.tier())
			: Component.literal(r.tier().getPath());
		String at = r.pos().getX() + ", " + r.pos().getY() + ", " + r.pos().getZ();
		Component hint = r.kind() == StallReason.Kind.SPEED
			? Component.translatable("creategradus.goggles.stalled.speed", block, at, TierTooltips.rpm(r.value()), tier, TierTooltips.rpm(r.limit()))
			: Component.translatable("creategradus.goggles.stalled.stress", TierTooltips.su(r.value()), block, at, tier, TierTooltips.su(r.limit()));
		for (Component line : TooltipHelper.cutTextComponent(hint, Palette.GRAY_AND_WHITE))
			CreateLang.builder().add(line.copy()).forGoggles(tooltip);
		for (Component line : TooltipHelper.cutTextComponent(Component.translatable("creategradus.goggles.stalled.fix"), Palette.GRAY_AND_WHITE))
			CreateLang.builder().add(line.copy()).forGoggles(tooltip);
	}
}
