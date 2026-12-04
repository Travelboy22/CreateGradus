package dev.travelboy.creategradus.tier;

import java.util.List;
import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;

/**
 * One transmission tier, from {@code data/<namespace>/gradus/tiers/<name>.json}:
 * <pre>
 * { "order": 2,               // higher = stronger; when a block is in several tiers the highest order wins
 *   "max_rpm": 96,            // 0 or missing: no speed limit
 *   "max_stress": 4096,       // 0 or missing: no stress limit
 *   "name": "Bronze",         // optional; otherwise the lang key creategradus.tier.<namespace>.<name>
 *   "color": "#C98A4B",       // optional, for tooltips
 *   "blocks": ["#creategradus:tiers/bronze", "create:shaft"] }  // optional, this is the default
 * </pre>
 */
public record Tier(int order, float maxRpm, float maxStress, Optional<String> name, Optional<String> color,
	Optional<List<String>> blocks) {

	public static final Codec<Tier> CODEC = RecordCodecBuilder.create(i -> i.group(
		Codec.INT.optionalFieldOf("order", 0).forGetter(Tier::order),
		Codec.FLOAT.optionalFieldOf("max_rpm", 0f).forGetter(Tier::maxRpm),
		Codec.FLOAT.optionalFieldOf("max_stress", 0f).forGetter(Tier::maxStress),
		Codec.STRING.optionalFieldOf("name").forGetter(Tier::name),
		Codec.STRING.optionalFieldOf("color").forGetter(Tier::color),
		Codec.STRING.listOf().optionalFieldOf("blocks").forGetter(Tier::blocks)
	).apply(i, Tier::new));

	public boolean limitsSpeed() {
		return maxRpm > 0;
	}

	public boolean limitsStress() {
		return maxStress > 0;
	}

	/** The block ids and {@code #tags} in this tier (default: the tag {@code creategradus:tiers/<name>}). */
	public List<String> blockEntries(ResourceLocation id) {
		return blocks.orElseGet(() -> List.of("#creategradus:tiers/" + id.getPath()));
	}

	public MutableComponent displayName(ResourceLocation id) {
		MutableComponent c = name.<MutableComponent>map(Component::literal)
			.orElseGet(() -> Component.translatable("creategradus.tier." + id.getNamespace() + "." + id.getPath()));
		color.flatMap(hex -> TextColor.parseColor(hex).result()).ifPresent(tc -> c.withStyle(s -> s.withColor(tc)));
		return c;
	}
}
