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
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/**
 * Witch Ward 아이템 등록소입니다.
 */
public final class ModItems {
	public static final Item FIRE_SHARD = registerShard(ElementType.FIRE);
	public static final Item WATER_SHARD = registerShard(ElementType.WATER);
	public static final Item AIR_SHARD = registerShard(ElementType.AIR);
	public static final Item EARTH_SHARD = registerShard(ElementType.EARTH);
	public static final Item RUNE_STONE = register("rune_stone", new RuneStoneItem(new Item.Settings().maxCount(1)));
	public static final Item TAROT_DECK = register("tarot_deck", new TarotDeckItem(new Item.Settings().maxCount(1)));
	public static final Item WITCH_BROOM = register("witch_broom", new BroomItem(new Item.Settings().maxCount(1)));
	public static final Item NIGHT_HERB = register("night_herb", new NightHerbItem(new Item.Settings()));
	public static final Item DRIED_NIGHT_HERB = register("dried_night_herb", new DriedNightHerbItem(new Item.Settings()));
	public static final Item MOON_DEW = register("moon_dew", new MoonDewItem(new Item.Settings()));
	public static final Item MOONLIGHT_TEA = register("moonlight_tea", new MoonlightTeaItem(new Item.Settings().maxCount(16)));
	public static final Item NYX_CHARM = register("nyx_charm", new NyxCharmItem(new Item.Settings().maxCount(1)));
	public static final Item GRIMOIRE = register("grimoire", new GrimoireItem(new Item.Settings().maxCount(1)));
	public static final Item PURIFYING_POTION = register("purifying_potion", new PurifyingPotionItem(new Item.Settings().maxCount(16)));
	public static final Item WARD_OIL = register("ward_oil", new WardOilItem(new Item.Settings().maxCount(16)));
	public static final Item MOON_MIST_INCENSE = register("moon_mist_incense", new MoonMistIncenseItem(new Item.Settings().maxCount(16)));
	public static final Item FAMILIAR_CONTRACT = register("familiar_contract", new FamiliarContractItem(new Item.Settings().maxCount(1)));
	public static final Item RITUAL_CHALK = register("ritual_chalk", new RitualChalkItem(new Item.Settings().maxDamage(64)));
	public static final Item WITCH_HAT = register(
			"witch_hat",
			new WitchArmorItem(ArmorItem.Type.HELMET, new Item.Settings(), "tooltip.witch_ward.witch_hat")
	);
	public static final Item WITCH_CLOAK = register(
			"witch_cloak",
			new WitchArmorItem(ArmorItem.Type.CHESTPLATE, new Item.Settings(), "tooltip.witch_ward.witch_cloak")
	);
	public static final Item ECLIPSE_CORE = register("eclipse_core", new EclipseCoreItem(new Item.Settings().maxCount(16)));
	public static final Item ELEMENTAL_WAND = register("elemental_wand", new ElementalWandItem(new Item.Settings().maxCount(1)));
	public static final Item RECALL_LANTERN = register("recall_lantern", new RecallLanternItem(new Item.Settings().maxCount(1)));
	public static final Item EMBER_CORE = register("ember_core", new BossCoreItem(new Item.Settings().maxCount(16), "ember_core"));
	public static final Item FOREST_HEART = register("forest_heart", new BossCoreItem(new Item.Settings().maxCount(16), "forest_heart"));
	public static final Item ECLIPSE_SCYTHE = register("eclipse_scythe", new EclipseScytheItem(new Item.Settings().maxCount(1)));
	public static final Item WITCH_BOOTS = register(
			"witch_boots",
			new WitchArmorItem(ArmorItem.Type.BOOTS, new Item.Settings(), "tooltip.witch_ward.witch_boots")
	);

	private ModItems() {
	}

	/**
	 * 정적 필드 초기화를 통해 아이템을 등록합니다.
	 */
	public static void register() {
		WitchWardMod.LOGGER.info("Registered Witch Ward items");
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

	private static Item registerShard(ElementType elementType) {
		return register(elementType.itemPath(), new ElementShardItem(new Item.Settings(), elementType));
	}

	private static Item register(String path, Item item) {
		return Registry.register(Registries.ITEM, WitchWardMod.id(path), item);
	}
}
