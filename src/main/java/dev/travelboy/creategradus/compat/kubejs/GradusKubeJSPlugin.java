package dev.travelboy.creategradus.compat.kubejs;

import dev.latvian.mods.kubejs.event.EventGroupRegistry;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.script.BindingRegistry;
import dev.latvian.mods.kubejs.script.ScriptType;
import dev.travelboy.creategradus.api.GradusAPI;
import dev.travelboy.creategradus.api.NetworkStallClearedEvent;
import dev.travelboy.creategradus.api.NetworkStallEvent;
import dev.travelboy.creategradus.api.PartOverloadBreakEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Optional KubeJS 7 integration. KubeJS finds this class through {@code kubejs.plugins.txt}, so nothing here is
 * loaded unless KubeJS is installed.
 * <ul>
 *   <li>Binding {@code Gradus}: read tiers, a block's tier and a network's stall reason ({@link GradusAPI}).</li>
 *   <li>Server events {@code GradusEvents.stall} (cancellable), {@code stallCleared} and {@code partBreaking}
 *       (cancellable), forwarded from the NeoForge events in the api package.</li>
 *   <li>The recipe schema for {@code creategradus:crafting_shapeless_keep_catalyst} is a data file
 *       ({@code data/creategradus/kubejs/recipe_schema}), read by KubeJS itself.</li>
 * </ul>
 */
public class GradusKubeJSPlugin implements KubeJSPlugin {
	private static boolean listening;

	@Override
	public void init() {
		if (listening)
			return;
		listening = true;
		NeoForge.EVENT_BUS.addListener((NetworkStallEvent e) -> {
			if (GradusJSEvents.STALL.hasListeners())
				GradusJSEvents.STALL.post(ScriptType.SERVER, new StallKubeEvent(e.getLevel(), e.getReason())).applyCancel(e);
		});
		NeoForge.EVENT_BUS.addListener((NetworkStallClearedEvent e) -> {
			if (GradusJSEvents.STALL_CLEARED.hasListeners())
				GradusJSEvents.STALL_CLEARED.post(ScriptType.SERVER, new StallKubeEvent(e.getLevel(), e.getPreviousReason()));
		});
		NeoForge.EVENT_BUS.addListener((PartOverloadBreakEvent e) -> {
			if (!GradusJSEvents.PART_BREAKING.hasListeners())
				return;
			PartBreakingKubeEvent k = new PartBreakingKubeEvent(e);
			GradusJSEvents.PART_BREAKING.post(ScriptType.SERVER, k).applyCancel(e);
		});
	}

	@Override
	public void registerEvents(EventGroupRegistry registry) {
		registry.register(GradusJSEvents.GROUP);
	}

	@Override
	public void registerBindings(BindingRegistry bindings) {
		bindings.add("Gradus", GradusAPI.class);
	}
}
