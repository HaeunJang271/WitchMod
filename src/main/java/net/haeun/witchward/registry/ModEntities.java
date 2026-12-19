package net.haeun.witchward.registry;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.entity.BroomEntity;
import net.haeun.witchward.entity.FamiliarEntity;
import net.haeun.witchward.entity.PurifyingPotionEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/**
 * Witch Ward 엔티티 등록소입니다.
 */
public final class ModEntities {
	public static final EntityType<BroomEntity> BROOM = Registry.register(
			Registries.ENTITY_TYPE,
			WitchWardMod.id("broom"),
			EntityType.Builder.create(BroomEntity::new, SpawnGroup.MISC)
					.setDimensions(1.1F, 0.5F)
					.maxTrackingRange(10)
					.trackingTickInterval(1)
					.build("broom")
	);
	public static final EntityType<PurifyingPotionEntity> PURIFYING_POTION = Registry.register(
			Registries.ENTITY_TYPE,
			WitchWardMod.id("purifying_potion"),
			EntityType.Builder.<PurifyingPotionEntity>create(PurifyingPotionEntity::new, SpawnGroup.MISC)
					.setDimensions(0.25F, 0.25F)
					.maxTrackingRange(4)
					.trackingTickInterval(10)
					.build("purifying_potion")
	);
	public static final EntityType<FamiliarEntity> FAMILIAR = Registry.register(
			Registries.ENTITY_TYPE,
			WitchWardMod.id("familiar"),
			EntityType.Builder.create(FamiliarEntity::new, SpawnGroup.CREATURE)
					.setDimensions(0.6F, 0.7F)
					.maxTrackingRange(10)
					.trackingTickInterval(2)
					.build("familiar")
	);

	private ModEntities() {
	}

	/**
	 * 정적 필드 초기화를 통해 엔티티를 등록합니다.
	 */
	public static void register() {
		FabricDefaultAttributeRegistry.register(FAMILIAR, FamiliarEntity.createFamiliarAttributes());
		WitchWardMod.LOGGER.info("Registered Witch Ward entities");
	}
}
