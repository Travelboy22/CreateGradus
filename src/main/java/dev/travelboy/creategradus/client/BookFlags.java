package dev.travelboy.creategradus.client;

import dev.travelboy.creategradus.CreateGradus;
import dev.travelboy.creategradus.block.PartTier;
import net.neoforged.neoforge.client.event.RecipesUpdatedEvent;
import vazkii.patchouli.api.PatchouliAPI;

/**
 * Every metal part has a main recipe (from the metal's ingots) and a fallback (vanilla items); only one loads. The
 * book has a page for each, behind the Patchouli flag {@code creategradus:main_<tier>}, which is set here from the
 * recipes the client actually received. Patchouli then only looks up the recipe that exists.
 */
public final class BookFlags {
	private BookFlags() {}

	public static String flag(PartTier tier) {
		return CreateGradus.MOD_ID + ":main_" + tier.id();
	}

	/** Known before any book is built, so Patchouli never warns about an unknown flag. */
	public static void init() {
		for (PartTier tier : PartTier.values())
			PatchouliAPI.get().setConfigFlag(flag(tier), false);
	}

	public static void onRecipesUpdated(RecipesUpdatedEvent event) {
		boolean changed = false;
		for (PartTier tier : PartTier.values()) {
			boolean main = event.getRecipeManager().byKey(CreateGradus.id(tier.id() + "_shaft")).isPresent();
			if (PatchouliAPI.get().getConfigFlag(flag(tier)) != main) {
				PatchouliAPI.get().setConfigFlag(flag(tier), main);
				changed = true;
			}
		}
		if (!changed)
			return;
		// Rebuild the books with the new flags (Patchouli's API has no call for this; its client registry does).
		try {
			vazkii.patchouli.client.book.ClientBookRegistry.INSTANCE.reload();
		} catch (LinkageError | RuntimeException e) {
			CreateGradus.LOGGER.warn("Could not rebuild The Wright's Gradus after a recipe change", e);
		}
	}
}
