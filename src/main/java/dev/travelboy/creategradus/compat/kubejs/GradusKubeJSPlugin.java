package dev.travelboy.creategradus.compat.kubejs;

import dev.latvian.mods.kubejs.KubeJSPlugin;
import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.component.ItemComponents;
import dev.latvian.mods.kubejs.recipe.component.StringComponent;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import dev.latvian.mods.kubejs.recipe.schema.RegisterRecipeSchemasEvent;
import dev.latvian.mods.kubejs.script.BindingsEvent;
import dev.latvian.mods.kubejs.script.ScriptType;
import dev.latvian.mods.kubejs.item.InputItem;
import dev.travelboy.creategradus.api.GradusAPI;
import dev.travelboy.creategradus.api.NetworkStallClearedEvent;
import dev.travelboy.creategradus.api.NetworkStallEvent;
import dev.travelboy.creategradus.api.PartOverloadBreakEvent;
import net.minecraftforge.common.MinecraftForge;

/**
 * Optional KubeJS 6 integration. KubeJS finds this class through {@code kubejs.plugins.txt}, so nothing here is
 * loaded unless KubeJS is installed.
 * <ul>
 *   <li>Binding {@code Gradus}: read tiers, a block's tier and a network's stall reason ({@link GradusAPI}).</li>
 *   <li>Server events {@code GradusEvents.stall} (cancellable), {@code stallCleared} and {@code partBreaking}
 *       (cancellable), forwarded from the Forge events in the api package.</li>
 *   <li>Recipe schema {@code event.recipes.creategradus.crafting_shapeless_keep_catalyst(book, ingredients, catalyst)}.</li>
 * </ul>
 */
public class GradusKubeJSPlugin extends KubeJSPlugin {
	private static final RecipeKey<String> BOOK = StringComponent.ID.key("book");
	private static final RecipeKey<InputItem[]> INGREDIENTS = ItemComponents.UNWRAPPED_INPUT_ARRAY.key("ingredients");
	private static final RecipeKey<InputItem> CATALYST = ItemComponents.INPUT.key("catalyst");
	private static final RecipeSchema KEEP_CATALYST = new RecipeSchema(BOOK, INGREDIENTS, CATALYST);

	private static boolean listening;

	@Override
	public void init() {
		if (listening)
			return;
		listening = true;
		MinecraftForge.EVENT_BUS.addListener((NetworkStallEvent e) -> {
			if (GradusJSEvents.STALL.hasListeners()
				&& GradusJSEvents.STALL.post(ScriptType.SERVER, new StallKubeEvent(e.getLevel(), e.getReason())).interruptFalse())
				e.setCanceled(true);
		});
		MinecraftForge.EVENT_BUS.addListener((NetworkStallClearedEvent e) -> {
			if (GradusJSEvents.STALL_CLEARED.hasListeners())
				GradusJSEvents.STALL_CLEARED.post(ScriptType.SERVER, new StallKubeEvent(e.getLevel(), e.getPreviousReason()));
		});
		MinecraftForge.EVENT_BUS.addListener((PartOverloadBreakEvent e) -> {
			if (GradusJSEvents.PART_BREAKING.hasListeners()
				&& GradusJSEvents.PART_BREAKING.post(ScriptType.SERVER, new PartBreakingKubeEvent(e)).interruptFalse())
				e.setCanceled(true);
		});
	}

	@Override
	public void registerEvents() {
		GradusJSEvents.GROUP.register();
	}

	@Override
	public void registerBindings(BindingsEvent event) {
		event.add("Gradus", GradusAPI.class);
	}

	@Override
	public void registerRecipeSchemas(RegisterRecipeSchemasEvent event) {
		event.namespace("creategradus").register("crafting_shapeless_keep_catalyst", KEEP_CATALYST);
	}
}
