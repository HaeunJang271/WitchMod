package net.haeun.witchward.registry;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.block.AltarBlock;
import net.haeun.witchward.block.ChalkCircleBlock;
import net.haeun.witchward.block.CrystalLampBlock;
import net.haeun.witchward.block.HerbDryingRackBlock;
import net.haeun.witchward.block.HerbPotBlock;
import net.haeun.witchward.block.IncenseBurnerBlock;
import net.haeun.witchward.furniture.FurnitureRules;
import net.haeun.witchward.block.ReadingTableBlock;
import net.haeun.witchward.block.WardStoneBlock;
import net.haeun.witchward.block.WitchCauldronBlock;
import net.haeun.witchward.item.TooltipBlockItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;

/**
 * Witch Ward 블록 등록소입니다.
 */
public final class ModBlocks {
	public static Block WARD_STONE;
	public static Block ALTAR;
	public static Block READING_TABLE;
	public static Block WITCH_CAULDRON;
	public static Block INCENSE_BURNER;
	public static Block CHALK_CIRCLE;
	public static Block HERB_DRYING_RACK;
	public static Block CRYSTAL_LAMP;
	public static Block HERB_POT;

	private ModBlocks() {
	}

	/**
	 * 블록 레지스트리 이벤트에서 Witch Ward 블록을 등록합니다.
	 *
	 * @param event 레지스트리 등록 이벤트
	 */
	public static void register(RegisterEvent event) {
		event.register(ForgeRegistries.Keys.BLOCKS, helper -> {
			WARD_STONE = register(helper, "ward_stone", new WardStoneBlock(
					BlockBehaviour.Properties.copy(Blocks.AMETHYST_BLOCK).strength(3.0F, 6.0F).requiresCorrectToolForDrops()));
			ALTAR = register(helper, "altar", new AltarBlock(
					BlockBehaviour.Properties.copy(Blocks.DARK_OAK_PLANKS).strength(2.5F, 6.0F).noOcclusion()));
			READING_TABLE = register(helper, "reading_table", new ReadingTableBlock(
					BlockBehaviour.Properties.copy(Blocks.DARK_OAK_PLANKS).strength(2.5F, 6.0F).noOcclusion()));
			WITCH_CAULDRON = register(helper, "witch_cauldron", new WitchCauldronBlock(
					BlockBehaviour.Properties.copy(Blocks.CAULDRON).strength(2.0F, 6.0F).requiresCorrectToolForDrops()));
			INCENSE_BURNER = register(helper, "incense_burner", new IncenseBurnerBlock(
					BlockBehaviour.Properties.copy(Blocks.COPPER_BLOCK).strength(3.0F, 6.0F).requiresCorrectToolForDrops()));
			HERB_DRYING_RACK = register(helper, "herb_drying_rack", new HerbDryingRackBlock(
					BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS).strength(1.5F).noOcclusion()));
			CRYSTAL_LAMP = register(helper, "crystal_lamp", new CrystalLampBlock(
					BlockBehaviour.Properties.copy(Blocks.AMETHYST_BLOCK)
							.strength(0.8F)
							.noOcclusion()
							.lightLevel(state -> state.getValue(CrystalLampBlock.LIT) ? FurnitureRules.LAMP_LIGHT : 0)));
			HERB_POT = register(helper, "herb_pot", new HerbPotBlock(
					BlockBehaviour.Properties.copy(Blocks.FLOWER_POT).strength(0.6F).noOcclusion().lightLevel(state -> FurnitureRules.POT_LIGHT)));
			CHALK_CIRCLE = register(helper, "chalk_circle", new ChalkCircleBlock(
					BlockBehaviour.Properties.copy(Blocks.WHITE_CARPET)
							.noCollission()
							.noOcclusion()
							.strength(0.1F)
							.sound(SoundType.WOOL)
							.noLootTable()));
			WitchWardMod.LOGGER.info("Registered Witch Ward blocks");
		});
	}

	/**
	 * 블록에 대응하는 블록 아이템을 등록합니다.
	 *
	 * @param helper 아이템 레지스트리 도우미
	 */
	public static void registerBlockItems(RegisterEvent.RegisterHelper<Item> helper) {
		registerItem(helper, "ward_stone", WARD_STONE);
		registerItem(helper, "altar", ALTAR);
		registerItem(helper, "reading_table", READING_TABLE);
		registerItem(helper, "witch_cauldron", WITCH_CAULDRON);
		registerItem(helper, "incense_burner", INCENSE_BURNER);
		registerItem(helper, "herb_drying_rack", HERB_DRYING_RACK);
		registerItem(helper, "crystal_lamp", CRYSTAL_LAMP);
		registerItem(helper, "herb_pot", HERB_POT);
	}

	private static Block register(RegisterEvent.RegisterHelper<Block> helper, String path, Block block) {
		helper.register(WitchWardMod.id(path), block);
		return block;
	}

	private static void registerItem(RegisterEvent.RegisterHelper<Item> helper, String path, Block block) {
		Item item = needsTooltip(path)
				? new TooltipBlockItem(block, new Item.Properties(), path)
				: new BlockItem(block, new Item.Properties());
		helper.register(WitchWardMod.id(path), item);
	}

	private static boolean needsTooltip(String path) {
		return "ward_stone".equals(path)
				|| "altar".equals(path)
				|| "witch_cauldron".equals(path)
				|| "incense_burner".equals(path)
				|| "herb_drying_rack".equals(path)
				|| "crystal_lamp".equals(path)
				|| "herb_pot".equals(path);
	}
}
