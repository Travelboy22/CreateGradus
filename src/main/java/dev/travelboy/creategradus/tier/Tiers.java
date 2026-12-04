package dev.travelboy.creategradus.tier;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;

import dev.travelboy.creategradus.CreateGradus;
import dev.travelboy.creategradus.network.GradusPackets;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.tags.TagKey;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.event.TagsUpdatedEvent;
import net.minecraftforge.network.PacketDistributor;

/**
 * All transmission tiers from datapacks ({@code data/<namespace>/gradus/tiers/*.json}). The server loads them;
 * clients get a copy on join and on /reload for tooltips and goggles. Which tier a block is in is worked out from
 * each tier's {@code blocks} list (ids and #tags) and cached until the next reload or tag update.
 */
public final class Tiers extends SimpleJsonResourceReloadListener {
	public static final String DIRECTORY = "gradus/tiers";

	public record Entry(ResourceLocation id, Tier tier) {}

	private static volatile Map<ResourceLocation, Tier> tiers = Map.of();
	private static volatile Map<ResourceLocation, String> rawJson = Map.of();
	private static final Map<Block, Optional<Entry>> BY_BLOCK = new ConcurrentHashMap<>();

	private Tiers() {
		super(new Gson(), DIRECTORY);
	}

	public static void onAddReloadListeners(AddReloadListenerEvent event) {
		event.addListener(new Tiers());
	}

	public static void onDatapackSync(OnDatapackSyncEvent event) {
		GradusPackets.TierSync msg = new GradusPackets.TierSync(rawJson);
		ServerPlayer player = event.getPlayer();
		GradusPackets.CHANNEL.send(player != null ? PacketDistributor.PLAYER.with(() -> player) : PacketDistributor.ALL.noArg(), msg);
	}

	public static void onTagsUpdated(TagsUpdatedEvent event) {
		BY_BLOCK.clear();
	}

	@Override
	protected void apply(Map<ResourceLocation, JsonElement> jsons, ResourceManager manager, ProfilerFiller profiler) {
		Map<ResourceLocation, String> raw = new LinkedHashMap<>();
		jsons.forEach((id, json) -> raw.put(id, json.toString()));
		load(raw);
		CreateGradus.LOGGER.info("Loaded {} transmission tiers", tiers.size());
	}

	/** Parses tiers from JSON text (datapack load on the server, sync payload on clients). */
	public static void load(Map<ResourceLocation, String> raw) {
		Map<ResourceLocation, Tier> parsed = new LinkedHashMap<>();
		raw.forEach((id, text) -> {
			JsonElement json = JsonParser.parseString(text);
			Tier.CODEC.parse(JsonOps.INSTANCE, json)
				.resultOrPartial(err -> CreateGradus.LOGGER.error("Bad transmission tier {}: {}", id, err))
				.ifPresent(t -> parsed.put(id, t));
		});
		tiers = Map.copyOf(parsed);
		rawJson = Map.copyOf(raw);
		BY_BLOCK.clear();
	}

	/** The tier files as loaded (JSON text), for tests. */
	public static Map<ResourceLocation, String> rawForTests() {
		return rawJson;
	}

	public static Map<ResourceLocation, Tier> all() {
		return tiers;
	}

	/** Weakest first. */
	public static List<Entry> sorted() {
		return tiers.entrySet().stream()
			.map(e -> new Entry(e.getKey(), e.getValue()))
			.sorted(Comparator.<Entry>comparingInt(e -> e.tier().order()).thenComparing(e -> e.id().toString()))
			.toList();
	}

	/** The tier of a block, if it is in one (the highest order wins). */
	public static Optional<Entry> of(Block block) {
		return BY_BLOCK.computeIfAbsent(block, Tiers::resolve);
	}

	private static Optional<Entry> resolve(Block block) {
		ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(block);
		List<Entry> list = sorted();
		for (int i = list.size() - 1; i >= 0; i--) {
			Entry e = list.get(i);
			for (String s : e.tier().blockEntries(e.id())) {
				if (s.startsWith("#")) {
					ResourceLocation tag = ResourceLocation.tryParse(s.substring(1));
					if (tag != null && block.builtInRegistryHolder().is(TagKey.create(Registries.BLOCK, tag)))
						return Optional.of(e);
				} else if (blockId.toString().equals(s) || blockId.equals(ResourceLocation.tryParse(s))) {
					return Optional.of(e);
				}
			}
		}
		return Optional.empty();
	}
}
