package net.haeun.witchward.registry;

import net.haeun.witchward.WitchWardMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.RegisterEvent;

/**
 * Witch Ward 크리에이티브 아이템 그룹입니다.
 */
public final class ModItemGroups {
	public static CreativeModeTab MAIN;

	private ModItemGroups() {
	}

	/**
	 * 크리에이티브 탭을 등록합니다.
	 *
	 * @param event 레지스트리 등록 이벤트
	 */
	public static void register(RegisterEvent event) {
		event.register(Registries.CREATIVE_MODE_TAB, helper -> {
			MAIN = CreativeModeTab.builder()
					.icon(() -> new ItemStack(ModItems.FIRE_SHARD))
					.title(Component.translatable("itemGroup.witch_ward.main"))
					.displayItems((context, entries) -> {
						entries.accept(ModItems.FIRE_SHARD);
						entries.accept(ModItems.WATER_SHARD);
						entries.accept(ModItems.AIR_SHARD);
						entries.accept(ModItems.EARTH_SHARD);
						entries.accept(ModBlocks.WARD_STONE);
						entries.accept(ModBlocks.ALTAR);
						entries.accept(ModBlocks.READING_TABLE);
						entries.accept(ModItems.RUNE_STONE);
						entries.accept(ModItems.TAROT_DECK);
						entries.accept(ModItems.WITCH_BROOM);
						entries.accept(ModItems.NIGHT_HERB);
						entries.accept(ModItems.DRIED_NIGHT_HERB);
						entries.accept(ModBlocks.HERB_DRYING_RACK);
						entries.accept(ModBlocks.CRYSTAL_LAMP);
						entries.accept(ModBlocks.HERB_POT);
						entries.accept(ModItems.MOON_DEW);
						entries.accept(ModItems.MOONLIGHT_TEA);
						entries.accept(ModItems.NYX_CHARM);
						entries.accept(ModItems.GRIMOIRE);
						entries.accept(ModBlocks.WITCH_CAULDRON);
						entries.accept(ModBlocks.INCENSE_BURNER);
						entries.accept(ModItems.PURIFYING_POTION);
						entries.accept(ModItems.WARD_OIL);
						entries.accept(ModItems.MOON_MIST_INCENSE);
						entries.accept(ModItems.FAMILIAR_CONTRACT);
						entries.accept(ModItems.RITUAL_CHALK);
						entries.accept(ModItems.WITCH_HAT);
						entries.accept(ModItems.WITCH_CLOAK);
						entries.accept(ModItems.WITCH_BOOTS);
						entries.accept(ModItems.ECLIPSE_CORE);
						entries.accept(ModItems.ELEMENTAL_WAND);
						entries.accept(ModItems.GREATER_ELEMENTAL_WAND);
						entries.accept(ModItems.RECALL_LANTERN);
						entries.accept(ModItems.EMBER_CORE);
						entries.accept(ModItems.FOREST_HEART);
						entries.accept(ModItems.ECLIPSE_SCYTHE);
						entries.accept(ModItems.ECLIPSE_SHARD);
						entries.accept(ModItems.MIRE_TOTEM);
						entries.accept(ModItems.FROST_CROWN);
						entries.accept(ModItems.SUN_SCARAB);
						entries.accept(ModItems.MIRE_FANG);
						entries.accept(ModItems.GLACIAL_SIGIL);
						entries.accept(ModItems.SOLAR_RELIC);
						entries.accept(ModItems.VENOM_GRIMOIRE_BLADE);
						entries.accept(ModItems.BOREAL_STAFF);
						entries.accept(ModItems.ECLIPSE_SUN_CROWN);
						entries.accept(ModItems.ECLIPSE_SUN_ARMOR);
						entries.accept(ModItems.ASTRAL_SCYTHE);
						entries.accept(ModItems.CINDER_IMP_SPAWN_EGG);
						entries.accept(ModItems.SWAMP_WIDOW_SPAWN_EGG);
						entries.accept(ModItems.FROST_REVENANT_SPAWN_EGG);
						entries.accept(ModItems.VOID_ACOLYTE_SPAWN_EGG);
					})
					.build();
			helper.register(WitchWardMod.id("main"), MAIN);
			WitchWardMod.LOGGER.info("Registered Witch Ward item group");
		});
	}
}
