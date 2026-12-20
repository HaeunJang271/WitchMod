package net.haeun.witchward.registry;

import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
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
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/**
 * Witch Ward 블록 등록소입니다.
 */
public final class ModBlocks {
	public static final Block WARD_STONE = register(
			"ward_stone",
			new WardStoneBlock(FabricBlockSettings.copyOf(Blocks.AMETHYST_BLOCK).strength(3.0F, 6.0F).requiresTool())
	);
	public static final Block ALTAR = register(
			"altar",
			new AltarBlock(FabricBlockSettings.copyOf(Blocks.DARK_OAK_PLANKS).strength(2.5F, 6.0F).nonOpaque())
	);
	public static final Block READING_TABLE = register(
			"reading_table",
			new ReadingTableBlock(FabricBlockSettings.copyOf(Blocks.DARK_OAK_PLANKS).strength(2.5F, 6.0F).nonOpaque())
	);
	public static final Block WITCH_CAULDRON = register(
			"witch_cauldron",
			new WitchCauldronBlock(FabricBlockSettings.copyOf(Blocks.CAULDRON).strength(2.0F, 6.0F).requiresTool())
	);
	public static final Block INCENSE_BURNER = register(
			"incense_burner",
			new IncenseBurnerBlock(FabricBlockSettings.copyOf(Blocks.COPPER_BLOCK).strength(3.0F, 6.0F).requiresTool())
	);
	public static final Block HERB_DRYING_RACK = register(
			"herb_drying_rack",
			new HerbDryingRackBlock(FabricBlockSettings.copyOf(Blocks.OAK_PLANKS).strength(1.5F).nonOpaque())
	);
	public static final Block CRYSTAL_LAMP = register(
			"crystal_lamp",
			new CrystalLampBlock(
					FabricBlockSettings.copyOf(Blocks.AMETHYST_BLOCK)
							.strength(0.8F)
							.nonOpaque()
							.luminance(state -> state.get(CrystalLampBlock.LIT) ? FurnitureRules.LAMP_LIGHT : 0)
			)
	);
	public static final Block HERB_POT = register(
			"herb_pot",
			new HerbPotBlock(FabricBlockSettings.copyOf(Blocks.FLOWER_POT).strength(0.6F).nonOpaque().luminance(state -> FurnitureRules.POT_LIGHT))
	);
	public static final Block CHALK_CIRCLE = registerWithoutItem(
			"chalk_circle",
			new ChalkCircleBlock(
					FabricBlockSettings.copyOf(Blocks.WHITE_CARPET)
							.noCollision()
							.nonOpaque()
							.strength(0.1F)
							.sounds(net.minecraft.sound.BlockSoundGroup.WOOL)
							.dropsNothing()
			)
	);

	private ModBlocks() {
	}

	/**
	 * 정적 필드 초기화를 통해 블록을 등록합니다.
	 */
	public static void register() {
		WitchWardMod.LOGGER.info("Registered Witch Ward blocks");
	}

	private static Block register(String path, Block block) {
		Registry.register(Registries.BLOCK, WitchWardMod.id(path), block);
		Item item = needsTooltip(path)
				? new TooltipBlockItem(block, new FabricItemSettings(), path)
				: new BlockItem(block, new FabricItemSettings());
		Registry.register(Registries.ITEM, WitchWardMod.id(path), item);
		return block;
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

	/**
	 * 블록 아이템 없이 블록만 등록합니다.
	 *
	 * @param path 레지스트리 경로
	 * @param block 블록
	 * @return 등록된 블록
	 */
	private static Block registerWithoutItem(String path, Block block) {
		Registry.register(Registries.BLOCK, WitchWardMod.id(path), block);
		return block;
	}
}
