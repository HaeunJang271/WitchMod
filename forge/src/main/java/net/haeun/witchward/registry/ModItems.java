package net.haeun.witchward.registry;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.item.BossCoreItem;
import net.haeun.witchward.item.BroomItem;
import net.haeun.witchward.item.DriedNightHerbItem;
import net.haeun.witchward.item.EclipseCoreItem;
import net.haeun.witchward.item.EclipseScytheItem;
import net.haeun.witchward.item.ElementalWandItem;
import net.haeun.witchward.item.ElementShardItem;
import net.haeun.witchward.item.ElementType;
import net.haeun.witchward.item.FamiliarContractItem;
import net.haeun.witchward.item.GrimoireItem;
import net.haeun.witchward.item.MoonDewItem;
import net.haeun.witchward.item.MoonMistIncenseItem;
import net.haeun.witchward.item.MoonlightTeaItem;
import net.haeun.witchward.item.NightHerbItem;
import net.haeun.witchward.item.NyxCharmItem;
import net.haeun.witchward.item.PurifyingPotionItem;
import net.haeun.witchward.item.RecallLanternItem;
import net.haeun.witchward.item.RitualChalkItem;
import net.haeun.witchward.item.RuneStoneItem;
import net.haeun.witchward.item.TarotDeckItem;
import net.haeun.witchward.item.WardOilItem;
import net.haeun.witchward.item.WitchArmorItem;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;

/**
 * Witch Ward 아이템 등록소입니다.
 */
public final class ModItems {
	public static Item FIRE_SHARD;
	public static Item WATER_SHARD;
	public static Item AIR_SHARD;
	public static Item EARTH_SHARD;
	public static Item RUNE_STONE;
	public static Item TAROT_DECK;
	public static Item WITCH_BROOM;
	public static Item NIGHT_HERB;
	public static Item DRIED_NIGHT_HERB;
	public static Item MOON_DEW;
	public static Item MOONLIGHT_TEA;
	public static Item NYX_CHARM;
	public static Item GRIMOIRE;
	public static Item PURIFYING_POTION;
	public static Item WARD_OIL;
	public static Item MOON_MIST_INCENSE;
	public static Item FAMILIAR_CONTRACT;
	public static Item RITUAL_CHALK;
	public static Item WITCH_HAT;
	public static Item WITCH_CLOAK;
	public static Item WITCH_BOOTS;
	public static Item ECLIPSE_CORE;
	public static Item ELEMENTAL_WAND;
	public static Item RECALL_LANTERN;
	public static Item EMBER_CORE;
	public static Item FOREST_HEART;
	public static Item ECLIPSE_SCYTHE;

	private ModItems() {
	}

	/**
	 * 아이템 레지스트리 이벤트에서 Witch Ward 아이템을 등록합니다.
	 *
	 * @param event 레지스트리 등록 이벤트
	 */
	public static void register(RegisterEvent event) {
		event.register(ForgeRegistries.Keys.ITEMS, helper -> {
			FIRE_SHARD = registerShard(helper, ElementType.FIRE);
			WATER_SHARD = registerShard(helper, ElementType.WATER);
			AIR_SHARD = registerShard(helper, ElementType.AIR);
			EARTH_SHARD = registerShard(helper, ElementType.EARTH);
			RUNE_STONE = register(helper, "rune_stone", new RuneStoneItem(new Item.Properties().stacksTo(1)));
			TAROT_DECK = register(helper, "tarot_deck", new TarotDeckItem(new Item.Properties().stacksTo(1)));
			WITCH_BROOM = register(helper, "witch_broom", new BroomItem(new Item.Properties().stacksTo(1)));
			NIGHT_HERB = register(helper, "night_herb", new NightHerbItem(new Item.Properties()));
			DRIED_NIGHT_HERB = register(helper, "dried_night_herb", new DriedNightHerbItem(new Item.Properties()));
			MOON_DEW = register(helper, "moon_dew", new MoonDewItem(new Item.Properties()));
			MOONLIGHT_TEA = register(helper, "moonlight_tea", new MoonlightTeaItem(new Item.Properties().stacksTo(16)));
			NYX_CHARM = register(helper, "nyx_charm", new NyxCharmItem(new Item.Properties().stacksTo(1)));
			GRIMOIRE = register(helper, "grimoire", new GrimoireItem(new Item.Properties().stacksTo(1)));
			PURIFYING_POTION = register(helper, "purifying_potion", new PurifyingPotionItem(new Item.Properties().stacksTo(16)));
			WARD_OIL = register(helper, "ward_oil", new WardOilItem(new Item.Properties().stacksTo(16)));
			MOON_MIST_INCENSE = register(helper, "moon_mist_incense", new MoonMistIncenseItem(new Item.Properties().stacksTo(16)));
			FAMILIAR_CONTRACT = register(helper, "familiar_contract", new FamiliarContractItem(new Item.Properties().stacksTo(1)));
			RITUAL_CHALK = register(helper, "ritual_chalk", new RitualChalkItem(new Item.Properties().durability(64)));
			WITCH_HAT = register(helper, "witch_hat", new WitchArmorItem(ArmorItem.Type.HELMET, new Item.Properties(), "tooltip.witch_ward.witch_hat"));
			WITCH_CLOAK = register(helper, "witch_cloak", new WitchArmorItem(ArmorItem.Type.CHESTPLATE, new Item.Properties(), "tooltip.witch_ward.witch_cloak"));
			WITCH_BOOTS = register(helper, "witch_boots", new WitchArmorItem(ArmorItem.Type.BOOTS, new Item.Properties(), "tooltip.witch_ward.witch_boots"));
			ECLIPSE_CORE = register(helper, "eclipse_core", new EclipseCoreItem(new Item.Properties().stacksTo(16)));
			ELEMENTAL_WAND = register(helper, "elemental_wand", new ElementalWandItem(new Item.Properties().stacksTo(1)));
			RECALL_LANTERN = register(helper, "recall_lantern", new RecallLanternItem(new Item.Properties().stacksTo(1)));
			EMBER_CORE = register(helper, "ember_core", new BossCoreItem(new Item.Properties().stacksTo(16), "ember_core"));
			FOREST_HEART = register(helper, "forest_heart", new BossCoreItem(new Item.Properties().stacksTo(16), "forest_heart"));
			ECLIPSE_SCYTHE = register(helper, "eclipse_scythe", new EclipseScytheItem(new Item.Properties().stacksTo(1)));
			ModBlocks.registerBlockItems(helper);
			WitchWardMod.LOGGER.info("Registered Witch Ward items");
		});
	}

	/**
	 * 주어진 아이템이 원소 파편 4종 중 하나인지 확인합니다.
	 *
	 * @param item 검사할 아이템
	 * @return 원소 파편이면 true
	 */
	public static boolean isElementShard(Item item) {
		return item instanceof ElementShardItem;
	}

	private static Item registerShard(RegisterEvent.RegisterHelper<Item> helper, ElementType elementType) {
		return register(helper, elementType.itemPath(), new ElementShardItem(new Item.Properties(), elementType));
	}

	private static Item register(RegisterEvent.RegisterHelper<Item> helper, String path, Item item) {
		helper.register(WitchWardMod.id(path), item);
		return item;
	}
}
