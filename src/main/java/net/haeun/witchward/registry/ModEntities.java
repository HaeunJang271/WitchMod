package net.haeun.witchward.registry;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.entity.AshenWraithEntity;
import net.haeun.witchward.entity.BroomEntity;
import net.haeun.witchward.entity.EclipseGuardianEntity;
import net.haeun.witchward.entity.EclipseGuardianRules;
import net.haeun.witchward.entity.FamiliarEntity;
import net.haeun.witchward.entity.MidBossRules;
import net.haeun.witchward.entity.ThornGolemEntity;
import net.haeun.witchward.entity.PurifyingPotionEntity;
import net.haeun.witchward.entity.WandFireballEntity;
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
	public static final EntityType<WandFireballEntity> WAND_FIREBALL = Registry.register(
			Registries.ENTITY_TYPE,
			WitchWardMod.id("wand_fireball"),
			EntityType.Builder.<WandFireballEntity>create(WandFireballEntity::new, SpawnGroup.MISC)
					.setDimensions(0.3125F, 0.3125F)
					.maxTrackingRange(4)
					.trackingTickInterval(10)
					.build("wand_fireball")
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
	public static final EntityType<EclipseGuardianEntity> ECLIPSE_GUARDIAN = Registry.register(
			Registries.ENTITY_TYPE,
			WitchWardMod.id(EclipseGuardianRules.ENTITY_ID),
			EntityType.Builder.create(EclipseGuardianEntity::new, SpawnGroup.MONSTER)
					.setDimensions(EclipseGuardianRules.WIDTH, EclipseGuardianRules.HEIGHT)
					.maxTrackingRange(10)
					.trackingTickInterval(3)
					.build(EclipseGuardianRules.ENTITY_ID)
	);
	public static final EntityType<AshenWraithEntity> ASHEN_WRAITH = Registry.register(
			Registries.ENTITY_TYPE,
			WitchWardMod.id(MidBossRules.WRAITH_ID),
			EntityType.Builder.create(AshenWraithEntity::new, SpawnGroup.MONSTER)
					.setDimensions(MidBossRules.WRAITH_WIDTH, MidBossRules.WRAITH_HEIGHT)
					.maxTrackingRange(10)
					.trackingTickInterval(3)
					.build(MidBossRules.WRAITH_ID)
	);
	public static final EntityType<ThornGolemEntity> THORN_GOLEM = Registry.register(
			Registries.ENTITY_TYPE,
			WitchWardMod.id(MidBossRules.GOLEM_ID),
			EntityType.Builder.create(ThornGolemEntity::new, SpawnGroup.MONSTER)
					.setDimensions(MidBossRules.GOLEM_WIDTH, MidBossRules.GOLEM_HEIGHT)
					.maxTrackingRange(10)
					.trackingTickInterval(3)
					.build(MidBossRules.GOLEM_ID)
	);

	private ModEntities() {
	}

	/**
	 * 정적 필드 초기화를 통해 엔티티를 등록합니다.
	 */
	public static void register() {
		FabricDefaultAttributeRegistry.register(FAMILIAR, FamiliarEntity.createFamiliarAttributes());
		FabricDefaultAttributeRegistry.register(ECLIPSE_GUARDIAN, EclipseGuardianEntity.createGuardianAttributes());
		FabricDefaultAttributeRegistry.register(ASHEN_WRAITH, AshenWraithEntity.createWraithAttributes());
		FabricDefaultAttributeRegistry.register(THORN_GOLEM, ThornGolemEntity.createGolemAttributes());
		WitchWardMod.LOGGER.info("Registered Witch Ward entities");
	}
}
