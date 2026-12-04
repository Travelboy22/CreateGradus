package dev.travelboy.creategradus.client.ponder;

import java.util.ArrayList;
import java.util.List;

import dev.travelboy.creategradus.CreateGradus;
import dev.travelboy.creategradus.block.PartTier;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

/**
 * Ponder scenes (hold W over an item) for the tiered parts, and for Create's own andesite-tier parts, which now have
 * limits too.
 */
public class GradusPonderPlugin implements PonderPlugin {
	/** Groups the metal parts in the ponder index. */
	public static final ResourceLocation TAG = id("tiered_parts");
	/** Create's own tag for shafts, cogwheels, gearboxes and the like. */
	private static final ResourceLocation CREATE_RELAYS = ResourceLocation.fromNamespaceAndPath("create", "kinetic_relays");

	/** Create's parts in the andesite tier that have an item. */
	private static final List<String> CREATE_PARTS = List.of("shaft", "cogwheel", "large_cogwheel", "gearbox",
		"vertical_gearbox", "belt_connector", "encased_chain_drive", "adjustable_chain_gearshift", "clutch",
		"gearshift", "sequenced_gearshift", "rotation_speed_controller", "chain_conveyor");

	@Override
	public String getModId() {
		return CreateGradus.MOD_ID;
	}

	@Override
	public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
		List<ResourceLocation> all = new ArrayList<>(ours("shaft", "cogwheel", "large_cogwheel", "gearbox", "vertical_gearbox"));
		all.addAll(create(CREATE_PARTS));
		helper.forComponents(all)
			.addStoryBoard("speed_limit", GradusScenes::speedLimit, TAG)
			.addStoryBoard("stress_limit", GradusScenes::stressLimit, TAG);

		List<ResourceLocation> cogs = new ArrayList<>(ours("cogwheel", "large_cogwheel"));
		cogs.addAll(create(List.of("cogwheel", "large_cogwheel")));
		helper.forComponents(cogs)
			.addStoryBoard("cog_speedup", GradusScenes::cogSpeedup, TAG);

		helper.forComponents(ours("shaft", "cogwheel", "large_cogwheel"))
			.addStoryBoard("encasing", GradusScenes::encasing, TAG);
	}

	@Override
	public void registerTags(PonderTagRegistrationHelper<ResourceLocation> helper) {
		helper.registerTag(TAG)
			.addToIndex()
			.item(BuiltInRegistries.ITEM.get(id("bronze_large_cogwheel")), true, false)
			.title("Tiered Kinetic Parts")
			.description("Shafts, cogwheels and gearboxes with a top speed and a stress limit")
			.register();
		var tag = helper.addToTag(TAG);
		var relays = helper.addToTag(CREATE_RELAYS);
		for (ResourceLocation part : ours("shaft", "cogwheel", "large_cogwheel", "gearbox", "vertical_gearbox")) {
			tag.add(part);
			relays.add(part);
		}
	}

	private static List<ResourceLocation> ours(String... parts) {
		List<ResourceLocation> list = new ArrayList<>();
		for (PartTier tier : PartTier.values())
			for (String part : parts)
				list.add(id(tier.id() + "_" + part));
		return list;
	}

	/** Create's items by name, leaving out any this version of Create doesn't have. */
	private static List<ResourceLocation> create(List<String> names) {
		List<ResourceLocation> list = new ArrayList<>();
		for (String name : names) {
			ResourceLocation rl = ResourceLocation.fromNamespaceAndPath("create", name);
			if (BuiltInRegistries.ITEM.containsKey(rl))
				list.add(rl);
		}
		return list;
	}

	static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(CreateGradus.MOD_ID, path);
	}
}
