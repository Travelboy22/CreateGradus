package dev.travelboy.creategradus.tier;

import java.util.List;

import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.BlockItem;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** Tooltip lines and goggle lines that show a part's tier and its limits. */
public final class TierTooltips {
	private TierTooltips() {}

	public static void onItemTooltip(ItemTooltipEvent event) {
		if (!dev.travelboy.creategradus.GradusClientConfig.itemTooltips() || !(event.getItemStack().getItem() instanceof BlockItem bi))
			return;
		Tiers.of(bi.getBlock()).ifPresent(e -> {
			List<Component> lines = event.getToolTip();
			lines.add(Component.translatable("creategradus.tooltip.tier", e.tier().displayName(e.id()))
				.withStyle(ChatFormatting.GRAY));
			lines.add(Component.literal(" ").append(limits(e.tier())).withStyle(ChatFormatting.DARK_GRAY));
		});
	}

	/** "Up to 96 RPM and 4,096 SU" (or "No limit"). */
	public static MutableComponent limits(Tier t) {
		if (!t.limitsSpeed() && !t.limitsStress())
			return Component.translatable("creategradus.tooltip.no_limit");
		if (!t.limitsStress())
			return Component.translatable("creategradus.tooltip.limit_rpm", rpm(t.maxRpm()));
		if (!t.limitsSpeed())
			return Component.translatable("creategradus.tooltip.limit_stress", su(t.maxStress()));
		return Component.translatable("creategradus.tooltip.limit_both", rpm(t.maxRpm()), su(t.maxStress()));
	}

	public static String rpm(float v) {
		return CreateLang.number(v).string();
	}

	public static String su(float v) {
		return CreateLang.number(v).string();
	}
}
