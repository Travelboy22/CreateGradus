package dev.travelboy.creategradus.registry;

import dev.travelboy.creategradus.CreateGradus;
import dev.travelboy.creategradus.block.PartTier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The creative tab: every metal part, tier by tier, in {@link GradusBlocks#TAB_ORDER}. */
public final class GradusCreativeTab {
	public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CreateGradus.MOD_ID);

	public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = TABS.register("main", () -> CreativeModeTab.builder()
		.title(Component.translatable("itemGroup.creategradus"))
		.icon(() -> new ItemStack(GradusBlocks.LARGE_COGWHEELS.get(PartTier.STEEL).get()))
		.displayItems((params, out) -> GradusBlocks.TAB_ORDER.forEach(i -> out.accept(i.get())))
		.build());

	private GradusCreativeTab() {}
}
