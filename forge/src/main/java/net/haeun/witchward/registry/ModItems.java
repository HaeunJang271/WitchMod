package net.haeun.witchward.registry;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.entity.BiomeBossKind;
import net.haeun.witchward.item.AstralScytheItem;
import net.haeun.witchward.item.BorealStaffItem;
import net.haeun.witchward.item.BossCoreItem;
import net.haeun.witchward.item.BossGearRules;
import net.haeun.witchward.item.BossSummonItem;
import net.haeun.witchward.item.BroomItem;
import net.haeun.witchward.item.DriedNightHerbItem;
import net.haeun.witchward.item.EclipseCoreItem;
import net.haeun.witchward.item.EclipseScytheItem;
import net.haeun.witchward.item.EclipseSunArmorItem;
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
import net.haeun.witchward.item.VenomBladeItem;
import net.haeun.witchward.item.WardOilItem;
import net.haeun.witchward.item.WitchArmorItem;
import net.haeun.witchward.wand.WandTier;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.common.ForgeSpawnEggItem;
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
	public static Item GREATER_ELEMENTAL_WAND;
	public static Item RECALL_LANTERN;
	public static Item EMBER_CORE;
	public static Item FOREST_HEART;
	public static Item ECLIPSE_SCYTHE;
	public static Item ECLIPSE_SHARD;
	public static Item MIRE_TOTEM;
	public static Item FROST_CROWN;
	public static Item SUN_SCARAB;
	public static Item MIRE_FANG;
	public static Item GLACIAL_SIGIL;
	public static Item SOLAR_RELIC;
	public static Item VENOM_GRIMOIRE_BLADE;
	public static Item BOREAL_STAFF;
	public static Item ECLIPSE_SUN_ARMOR;
	public static Item ECLIPSE_SUN_CROWN;
	public static Item ASTRAL_SCYTHE;
	public static Item CINDER_IMP_SPAWN_EGG;
	public static Item SWAMP_WIDOW_SPAWN_EGG;
	public static Item FROST_REVENANT_SPAWN_EGG;
	public static Item VOID_ACOLYTE_SPAWN_EGG;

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
			ELEMENTAL_WAND = register(helper, "elemental_wand", new ElementalWandItem(new Item.Properties().stacksTo(1), WandTier.BASIC));
			GREATER_ELEMENTAL_WAND = register(
					helper,
					"greater_elemental_wand",
					new ElementalWandItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE), WandTier.GREATER)
			);
			RECALL_LANTERN = register(helper, "recall_lantern", new RecallLanternItem(new Item.Properties().stacksTo(1)));
			EMBER_CORE = register(helper, "ember_core", new BossCoreItem(new Item.Properties().stacksTo(16), "ember_core"));
			FOREST_HEART = register(helper, "forest_heart", new BossCoreItem(new Item.Properties().stacksTo(16), "forest_heart"));
			ECLIPSE_SCYTHE = register(helper, "eclipse_scythe", new EclipseScytheItem(new Item.Properties().stacksTo(1)));
			ECLIPSE_SHARD = register(helper, "eclipse_shard", new BossCoreItem(new Item.Properties(), "eclipse_shard"));
			MIRE_TOTEM = register(helper, "mire_totem", new BossSummonItem(new Item.Properties().stacksTo(16), BiomeBossKind.MIRE));
			FROST_CROWN = register(helper, "frost_crown", new BossSummonItem(new Item.Properties().stacksTo(16), BiomeBossKind.BOREAL));
			SUN_SCARAB = register(helper, "sun_scarab", new BossSummonItem(new Item.Properties().stacksTo(16), BiomeBossKind.SOLAR));
			MIRE_FANG = register(helper, "mire_fang", new BossCoreItem(trophy(), "mire_fang"));
			GLACIAL_SIGIL = register(helper, "glacial_sigil", new BossCoreItem(trophy(), "glacial_sigil"));
			SOLAR_RELIC = register(helper, "solar_relic", new BossCoreItem(trophy(), "solar_relic"));
			VENOM_GRIMOIRE_BLADE = register(helper, "venom_grimoire_blade", new VenomBladeItem(gear()));
			BOREAL_STAFF = register(helper, "boreal_staff", new BorealStaffItem(gear().durability(BossGearRules.STAFF_DURABILITY)));
			ECLIPSE_SUN_ARMOR = register(helper, "eclipse_sun_armor", new EclipseSunArmorItem(ArmorItem.Type.CHESTPLATE, gear(), "eclipse_sun_armor"));
			ECLIPSE_SUN_CROWN = register(helper, "eclipse_sun_crown", new EclipseSunArmorItem(ArmorItem.Type.HELMET, gear(), "eclipse_sun_crown"));
			ASTRAL_SCYTHE = register(helper, "astral_scythe", new AstralScytheItem(gear()));
			CINDER_IMP_SPAWN_EGG = register(helper, "cinder_imp_spawn_egg", new ForgeSpawnEggItem(() -> ModEntities.CINDER_IMP, 0x962A1C, 0xFFAA32, new Item.Properties()));
			SWAMP_WIDOW_SPAWN_EGG = register(helper, "swamp_widow_spawn_egg", new ForgeSpawnEggItem(() -> ModEntities.SWAMP_WIDOW, 0x2C3A28, 0x7DFF6B, new Item.Properties()));
			FROST_REVENANT_SPAWN_EGG = register(helper, "frost_revenant_spawn_egg", new ForgeSpawnEggItem(() -> ModEntities.FROST_REVENANT, 0x42587A, 0x86D6F0, new Item.Properties()));
			VOID_ACOLYTE_SPAWN_EGG = register(helper, "void_acolyte_spawn_egg", new ForgeSpawnEggItem(() -> ModEntities.VOID_ACOLYTE, 0x2C1E42, 0xB26EF0, new Item.Properties()));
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

	private static Item.Properties trophy() {
		return new Item.Properties().stacksTo(16).rarity(Rarity.RARE).fireResistant();
	}

	private static Item.Properties gear() {
		return new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant();
	}

	private static Item registerShard(RegisterEvent.RegisterHelper<Item> helper, ElementType elementType) {
		return register(helper, elementType.itemPath(), new ElementShardItem(new Item.Properties(), elementType));
	}

	private static Item register(RegisterEvent.RegisterHelper<Item> helper, String path, Item item) {
		helper.register(WitchWardMod.id(path), item);
		return item;
	}
}
