package dev.travelboy.creategradus.registry;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.simibubi.create.content.kinetics.simpleRelays.CogwheelBlockItem;

import dev.travelboy.creategradus.CreateGradus;
import dev.travelboy.creategradus.block.PartTier;
import dev.travelboy.creategradus.block.TieredCogwheelBlock;
import dev.travelboy.creategradus.block.TieredGearboxBlock;
import dev.travelboy.creategradus.block.TieredShaftBlock;
import dev.travelboy.creategradus.block.TieredVerticalGearboxItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * For every metal tier: a shaft, a cogwheel, a large cogwheel and a gearbox (with its vertical gearbox item).
 * Ids: {@code <tier>_shaft}, {@code <tier>_cogwheel}, {@code <tier>_large_cogwheel}, {@code <tier>_gearbox},
 * {@code <tier>_vertical_gearbox}.
 */
public final class GradusBlocks {
	public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, CreateGradus.MOD_ID);
	public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, CreateGradus.MOD_ID);

	public static final Map<PartTier, RegistryObject<TieredShaftBlock>> SHAFTS = new EnumMap<>(PartTier.class);
	public static final Map<PartTier, RegistryObject<TieredCogwheelBlock>> COGWHEELS = new EnumMap<>(PartTier.class);
	public static final Map<PartTier, RegistryObject<TieredCogwheelBlock>> LARGE_COGWHEELS = new EnumMap<>(PartTier.class);
	public static final Map<PartTier, RegistryObject<TieredGearboxBlock>> GEARBOXES = new EnumMap<>(PartTier.class);
	public static final Map<PartTier, RegistryObject<Item>> VERTICAL_GEARBOXES = new EnumMap<>(PartTier.class);
	/** Every item, in creative tab order. */
	public static final List<RegistryObject<? extends Item>> TAB_ORDER = new ArrayList<>();

	static {
		for (PartTier tier : PartTier.values()) {
			String t = tier.id();
			MapColor color = switch (tier) {
				case BRONZE -> MapColor.TERRACOTTA_ORANGE;
				case WROUGHT_IRON -> MapColor.METAL;
				case STEEL -> MapColor.COLOR_GRAY;
				case BLACK_STEEL -> MapColor.COLOR_BLACK;
			};
			var shaft = BLOCKS.register(t + "_shaft", () -> new TieredShaftBlock(tier, part(color)));
			var cog = BLOCKS.register(t + "_cogwheel", () -> new TieredCogwheelBlock(tier, false, part(color)));
			var large = BLOCKS.register(t + "_large_cogwheel", () -> new TieredCogwheelBlock(tier, true, part(color)));
			RegistryObject<Item>[] vertical = new RegistryObject[1];
			var gearbox = BLOCKS.register(t + "_gearbox", () -> new TieredGearboxBlock(tier, () -> vertical[0].get(),
				BlockBehaviour.Properties.of().mapColor(color).sound(SoundType.METAL).strength(2f, 6f).noOcclusion()));
			SHAFTS.put(tier, shaft);
			COGWHEELS.put(tier, cog);
			LARGE_COGWHEELS.put(tier, large);
			GEARBOXES.put(tier, gearbox);

			TAB_ORDER.add(ITEMS.register(t + "_shaft", () -> new BlockItem(shaft.get(), new Item.Properties())));
			TAB_ORDER.add(ITEMS.register(t + "_cogwheel", () -> new CogwheelBlockItem(cog.get(), new Item.Properties())));
			TAB_ORDER.add(ITEMS.register(t + "_large_cogwheel", () -> new CogwheelBlockItem(large.get(), new Item.Properties())));
			TAB_ORDER.add(ITEMS.register(t + "_gearbox", () -> new BlockItem(gearbox.get(), new Item.Properties())));
			vertical[0] = ITEMS.register(t + "_vertical_gearbox", () -> new TieredVerticalGearboxItem(gearbox.get(), new Item.Properties()));
			VERTICAL_GEARBOXES.put(tier, vertical[0]);
			TAB_ORDER.add(vertical[0]);
		}
	}

	private static BlockBehaviour.Properties part(MapColor color) {
		return BlockBehaviour.Properties.of().mapColor(color).sound(SoundType.METAL).strength(1.5f, 6f).noOcclusion()
			.isRedstoneConductor((s, l, p) -> false);
	}

	/** All shafts and cogwheels (they share one block entity type). */
	public static Block[] simpleParts() {
		List<Block> list = new ArrayList<>();
		for (PartTier tier : PartTier.values()) {
			list.add(SHAFTS.get(tier).get());
			list.add(COGWHEELS.get(tier).get());
			list.add(LARGE_COGWHEELS.get(tier).get());
		}
		return list.toArray(Block[]::new);
	}

	public static Block[] gearboxes() {
		return GEARBOXES.values().stream().map(RegistryObject::get).toArray(Block[]::new);
	}

	private GradusBlocks() {}
}
