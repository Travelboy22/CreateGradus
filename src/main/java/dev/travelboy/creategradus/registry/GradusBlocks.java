package dev.travelboy.creategradus.registry;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.decoration.encasing.EncasingRegistry;
import com.simibubi.create.content.kinetics.simpleRelays.CogWheelBlock;
import com.simibubi.create.content.kinetics.simpleRelays.CogwheelBlockItem;
import com.simibubi.create.content.kinetics.simpleRelays.ShaftBlock;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogwheelBlock;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedShaftBlock;

import dev.travelboy.creategradus.CreateGradus;
import dev.travelboy.creategradus.block.PartTier;
import dev.travelboy.creategradus.block.TieredCogwheelBlock;
import dev.travelboy.creategradus.block.TieredEncasedCogwheelBlock;
import dev.travelboy.creategradus.block.TieredEncasedShaftBlock;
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
	/** The casings a metal part can be put in. */
	public static final List<String> CASINGS = List.of("andesite", "brass");

	/** The encased metal parts (no items: they come from a casing on a metal part, as with Create's). */
	public static final List<Encased> ENCASED = new ArrayList<>();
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

			for (String casing : CASINGS) {
				boolean brass = casing.equals("brass");
				Supplier<Block> casingBlock = brass ? AllBlocks.BRASS_CASING::get : AllBlocks.ANDESITE_CASING::get;
				MapColor casingColor = brass ? MapColor.TERRACOTTA_BROWN : MapColor.PODZOL;
				String prefix = casing + "_encased_" + t + "_";
				ENCASED.add(new Encased(tier, casing, Kind.SHAFT, shaft, BLOCKS.register(prefix + "shaft",
					() -> new TieredEncasedShaftBlock(tier, casingBlock, shaft::get, encased(casingColor)))));
				ENCASED.add(new Encased(tier, casing, Kind.COGWHEEL, cog, BLOCKS.register(prefix + "cogwheel",
					() -> new TieredEncasedCogwheelBlock(tier, false, casingBlock, cog::get, encased(casingColor)))));
				ENCASED.add(new Encased(tier, casing, Kind.LARGE_COGWHEEL, large, BLOCKS.register(prefix + "large_cogwheel",
					() -> new TieredEncasedCogwheelBlock(tier, true, casingBlock, large::get, encased(casingColor)))));
			}
		}
	}

	public enum Kind {
		SHAFT, COGWHEEL, LARGE_COGWHEEL
	}

	/** One encased metal part and the plain part it is made from. */
	public record Encased(PartTier tier, String casing, Kind kind, RegistryObject<? extends Block> part, RegistryObject<? extends Block> block) {}

	private static BlockBehaviour.Properties encased(MapColor color) {
		return BlockBehaviour.Properties.of().mapColor(color).sound(SoundType.WOOD).strength(2f, 6f).noOcclusion();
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

	/** Lets Create's casings encase the metal parts (call once, after registration). */
	public static void registerEncasing() {
		for (Encased e : ENCASED) {
			if (e.kind() == Kind.SHAFT)
				EncasingRegistry.addVariant((ShaftBlock) e.part().get(), (EncasedShaftBlock) e.block().get());
			else
				EncasingRegistry.addVariant((CogWheelBlock) e.part().get(), (EncasedCogwheelBlock) e.block().get());
		}
	}

	public static Block[] encased(Kind... kinds) {
		List<Kind> wanted = List.of(kinds);
		return ENCASED.stream().filter(e -> wanted.contains(e.kind())).map(e -> e.block().get()).toArray(Block[]::new);
	}

	public static Block[] gearboxes() {
		return GEARBOXES.values().stream().map(RegistryObject::get).toArray(Block[]::new);
	}

	private GradusBlocks() {}
}
