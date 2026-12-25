package net.haeun.witchward.registry;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.haeun.witchward.WitchWardMod;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;

/**
 * Witch Ward 크리에이티브 아이템 그룹입니다.
 */
public final class ModItemGroups {
	public static final ItemGroup MAIN = Registry.register(
			Registries.ITEM_GROUP,
			WitchWardMod.id("main"),
			FabricItemGroup.builder()
					.icon(() -> new ItemStack(ModItems.FIRE_SHARD))
					.displayName(Text.translatable("itemGroup.witch_ward.main"))
					.entries((context, entries) -> {
						entries.add(ModItems.FIRE_SHARD);
						entries.add(ModItems.WATER_SHARD);
						entries.add(ModItems.AIR_SHARD);
						entries.add(ModItems.EARTH_SHARD);
						entries.add(ModBlocks.WARD_STONE);
						entries.add(ModBlocks.ALTAR);
						entries.add(ModBlocks.READING_TABLE);
						entries.add(ModItems.RUNE_STONE);
						entries.add(ModItems.TAROT_DECK);
						entries.add(ModItems.WITCH_BROOM);
						entries.add(ModItems.NIGHT_HERB);
						entries.add(ModItems.DRIED_NIGHT_HERB);
						entries.add(ModBlocks.HERB_DRYING_RACK);
						entries.add(ModBlocks.CRYSTAL_LAMP);
						entries.add(ModBlocks.HERB_POT);
						entries.add(ModItems.MOON_DEW);
						entries.add(ModItems.MOONLIGHT_TEA);
						entries.add(ModItems.NYX_CHARM);
						entries.add(ModItems.GRIMOIRE);
						entries.add(ModBlocks.WITCH_CAULDRON);
						entries.add(ModBlocks.INCENSE_BURNER);
						entries.add(ModItems.PURIFYING_POTION);
						entries.add(ModItems.WARD_OIL);
						entries.add(ModItems.MOON_MIST_INCENSE);
						entries.add(ModItems.FAMILIAR_CONTRACT);
						entries.add(ModItems.RITUAL_CHALK);
						entries.add(ModItems.WITCH_HAT);
						entries.add(ModItems.WITCH_CLOAK);
						entries.add(ModItems.WITCH_BOOTS);
						entries.add(ModItems.ECLIPSE_CORE);
						entries.add(ModItems.ELEMENTAL_WAND);
						entries.add(ModItems.GREATER_ELEMENTAL_WAND);
						entries.add(ModItems.RECALL_LANTERN);
						entries.add(ModItems.EMBER_CORE);
						entries.add(ModItems.FOREST_HEART);
						entries.add(ModItems.ECLIPSE_SCYTHE);
						entries.add(ModItems.ECLIPSE_SHARD);
						entries.add(ModItems.MIRE_TOTEM);
						entries.add(ModItems.FROST_CROWN);
						entries.add(ModItems.SUN_SCARAB);
						entries.add(ModItems.MIRE_FANG);
						entries.add(ModItems.GLACIAL_SIGIL);
						entries.add(ModItems.SOLAR_RELIC);
						entries.add(ModItems.VENOM_GRIMOIRE_BLADE);
						entries.add(ModItems.BOREAL_STAFF);
						entries.add(ModItems.ECLIPSE_SUN_CROWN);
						entries.add(ModItems.ECLIPSE_SUN_ARMOR);
						entries.add(ModItems.ASTRAL_SCYTHE);
						entries.add(ModItems.CINDER_IMP_SPAWN_EGG);
						entries.add(ModItems.SWAMP_WIDOW_SPAWN_EGG);
						entries.add(ModItems.FROST_REVENANT_SPAWN_EGG);
						entries.add(ModItems.VOID_ACOLYTE_SPAWN_EGG);
					})
					.build()
	);

	private ModItemGroups() {
	}

	/**
	 * 정적 필드 초기화를 통해 아이템 그룹을 등록합니다.
	 */
	public static void register() {
		WitchWardMod.LOGGER.info("Registered Witch Ward item group");
	}
}
