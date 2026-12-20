package net.haeun.witchward.registry;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.block.entity.AltarBlockEntity;
import net.haeun.witchward.block.entity.HerbDryingRackBlockEntity;
import net.haeun.witchward.block.entity.HerbPotBlockEntity;
import net.haeun.witchward.block.entity.IncenseBurnerBlockEntity;
import net.haeun.witchward.block.entity.WardStoneBlockEntity;
import net.haeun.witchward.block.entity.WitchCauldronBlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/**
 * Witch Ward 블록 엔티티 등록소입니다.
 */
public final class ModBlockEntities {
	public static final BlockEntityType<WardStoneBlockEntity> WARD_STONE = Registry.register(
			Registries.BLOCK_ENTITY_TYPE,
			WitchWardMod.id("ward_stone"),
			FabricBlockEntityTypeBuilder.create(WardStoneBlockEntity::new, ModBlocks.WARD_STONE).build()
	);
	public static final BlockEntityType<AltarBlockEntity> ALTAR = Registry.register(
			Registries.BLOCK_ENTITY_TYPE,
			WitchWardMod.id("altar"),
			FabricBlockEntityTypeBuilder.create(AltarBlockEntity::new, ModBlocks.ALTAR).build()
	);
	public static final BlockEntityType<WitchCauldronBlockEntity> WITCH_CAULDRON = Registry.register(
			Registries.BLOCK_ENTITY_TYPE,
			WitchWardMod.id("witch_cauldron"),
			FabricBlockEntityTypeBuilder.create(WitchCauldronBlockEntity::new, ModBlocks.WITCH_CAULDRON).build()
	);
	public static final BlockEntityType<IncenseBurnerBlockEntity> INCENSE_BURNER = Registry.register(
			Registries.BLOCK_ENTITY_TYPE,
			WitchWardMod.id("incense_burner"),
			FabricBlockEntityTypeBuilder.create(IncenseBurnerBlockEntity::new, ModBlocks.INCENSE_BURNER).build()
	);
	public static final BlockEntityType<HerbDryingRackBlockEntity> HERB_DRYING_RACK = Registry.register(
			Registries.BLOCK_ENTITY_TYPE,
			WitchWardMod.id("herb_drying_rack"),
			FabricBlockEntityTypeBuilder.create(HerbDryingRackBlockEntity::new, ModBlocks.HERB_DRYING_RACK).build()
	);
	public static final BlockEntityType<HerbPotBlockEntity> HERB_POT = Registry.register(
			Registries.BLOCK_ENTITY_TYPE,
			WitchWardMod.id("herb_pot"),
			FabricBlockEntityTypeBuilder.create(HerbPotBlockEntity::new, ModBlocks.HERB_POT).build()
	);

	private ModBlockEntities() {
	}

	/**
	 * 정적 필드 초기화를 통해 블록 엔티티를 등록합니다.
	 */
	public static void register() {
		WitchWardMod.LOGGER.info("Registered Witch Ward block entities");
	}
}
