package net.haeun.witchward.registry;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.block.entity.AltarBlockEntity;
import net.haeun.witchward.block.entity.HerbDryingRackBlockEntity;
import net.haeun.witchward.block.entity.HerbPotBlockEntity;
import net.haeun.witchward.block.entity.IncenseBurnerBlockEntity;
import net.haeun.witchward.block.entity.WardStoneBlockEntity;
import net.haeun.witchward.block.entity.WitchCauldronBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;

/**
 * Witch Ward 블록 엔티티 등록소입니다.
 */
public final class ModBlockEntities {
	public static BlockEntityType<WardStoneBlockEntity> WARD_STONE;
	public static BlockEntityType<AltarBlockEntity> ALTAR;
	public static BlockEntityType<WitchCauldronBlockEntity> WITCH_CAULDRON;
	public static BlockEntityType<IncenseBurnerBlockEntity> INCENSE_BURNER;
	public static BlockEntityType<HerbDryingRackBlockEntity> HERB_DRYING_RACK;
	public static BlockEntityType<HerbPotBlockEntity> HERB_POT;

	private ModBlockEntities() {
	}

	/**
	 * 블록 엔티티 타입을 등록합니다.
	 *
	 * @param event 레지스트리 등록 이벤트
	 */
	public static void register(RegisterEvent event) {
		event.register(ForgeRegistries.Keys.BLOCK_ENTITY_TYPES, helper -> {
			WARD_STONE = BlockEntityType.Builder.of(WardStoneBlockEntity::new, ModBlocks.WARD_STONE).build(null);
			ALTAR = BlockEntityType.Builder.of(AltarBlockEntity::new, ModBlocks.ALTAR).build(null);
			WITCH_CAULDRON = BlockEntityType.Builder.of(WitchCauldronBlockEntity::new, ModBlocks.WITCH_CAULDRON).build(null);
			INCENSE_BURNER = BlockEntityType.Builder.of(IncenseBurnerBlockEntity::new, ModBlocks.INCENSE_BURNER).build(null);
			HERB_DRYING_RACK = BlockEntityType.Builder.of(HerbDryingRackBlockEntity::new, ModBlocks.HERB_DRYING_RACK).build(null);
			HERB_POT = BlockEntityType.Builder.of(HerbPotBlockEntity::new, ModBlocks.HERB_POT).build(null);
			helper.register(WitchWardMod.id("ward_stone"), WARD_STONE);
			helper.register(WitchWardMod.id("altar"), ALTAR);
			helper.register(WitchWardMod.id("witch_cauldron"), WITCH_CAULDRON);
			helper.register(WitchWardMod.id("incense_burner"), INCENSE_BURNER);
			helper.register(WitchWardMod.id("herb_drying_rack"), HERB_DRYING_RACK);
			helper.register(WitchWardMod.id("herb_pot"), HERB_POT);
			WitchWardMod.LOGGER.info("Registered Witch Ward block entities");
		});
	}
}
