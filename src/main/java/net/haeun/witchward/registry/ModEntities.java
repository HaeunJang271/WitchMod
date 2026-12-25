package net.haeun.witchward.registry;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.entity.AshenWraithEntity;
import net.haeun.witchward.entity.BiomeBossRules;
import net.haeun.witchward.entity.BorealMonarchEntity;
import net.haeun.witchward.entity.BroomEntity;
import net.haeun.witchward.entity.CinderImpEntity;
import net.haeun.witchward.entity.EclipseGuardianEntity;
import net.haeun.witchward.entity.EclipseGuardianRules;
import net.haeun.witchward.entity.EclipseSlashEntity;
import net.haeun.witchward.entity.EliteMobRules;
import net.haeun.witchward.entity.FamiliarEntity;
import net.haeun.witchward.entity.FrostRevenantEntity;
import net.haeun.witchward.entity.IcicleEntity;
import net.haeun.witchward.entity.MidBossRules;
import net.haeun.witchward.entity.MireMatriarchEntity;
import net.haeun.witchward.entity.SolarPharaohEntity;
import net.haeun.witchward.entity.SwampWidowEntity;
import net.haeun.witchward.entity.ThornGolemEntity;
import net.haeun.witchward.entity.PurifyingPotionEntity;
import net.haeun.witchward.entity.VoidAcolyteEntity;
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
	public static final EntityType<EclipseSlashEntity> ECLIPSE_SLASH = Registry.register(
			Registries.ENTITY_TYPE,
			WitchWardMod.id("eclipse_slash"),
			EntityType.Builder.<EclipseSlashEntity>create(EclipseSlashEntity::new, SpawnGroup.MISC)
					.setDimensions(1.0F, 0.5F)
					.maxTrackingRange(6)
					.trackingTickInterval(10)
					.disableSaving()
					.build("eclipse_slash")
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
	public static final EntityType<CinderImpEntity> CINDER_IMP = Registry.register(
			Registries.ENTITY_TYPE,
			WitchWardMod.id(EliteMobRules.IMP_ID),
			EntityType.Builder.create(CinderImpEntity::new, SpawnGroup.MONSTER)
					.setDimensions(EliteMobRules.IMP_WIDTH, EliteMobRules.IMP_HEIGHT)
					.makeFireImmune()
					.maxTrackingRange(10)
					.trackingTickInterval(3)
					.build(EliteMobRules.IMP_ID)
	);
	public static final EntityType<SwampWidowEntity> SWAMP_WIDOW = Registry.register(
			Registries.ENTITY_TYPE,
			WitchWardMod.id(EliteMobRules.WIDOW_ID),
			EntityType.Builder.create(SwampWidowEntity::new, SpawnGroup.MONSTER)
					.setDimensions(EliteMobRules.WIDOW_WIDTH, EliteMobRules.WIDOW_HEIGHT)
					.maxTrackingRange(10)
					.trackingTickInterval(3)
					.build(EliteMobRules.WIDOW_ID)
	);
	public static final EntityType<FrostRevenantEntity> FROST_REVENANT = Registry.register(
			Registries.ENTITY_TYPE,
			WitchWardMod.id(EliteMobRules.REVENANT_ID),
			EntityType.Builder.create(FrostRevenantEntity::new, SpawnGroup.MONSTER)
					.setDimensions(EliteMobRules.REVENANT_WIDTH, EliteMobRules.REVENANT_HEIGHT)
					.maxTrackingRange(10)
					.trackingTickInterval(3)
					.build(EliteMobRules.REVENANT_ID)
	);
	public static final EntityType<VoidAcolyteEntity> VOID_ACOLYTE = Registry.register(
			Registries.ENTITY_TYPE,
			WitchWardMod.id(EliteMobRules.ACOLYTE_ID),
			EntityType.Builder.create(VoidAcolyteEntity::new, SpawnGroup.MONSTER)
					.setDimensions(EliteMobRules.ACOLYTE_WIDTH, EliteMobRules.ACOLYTE_HEIGHT)
					.maxTrackingRange(10)
					.trackingTickInterval(3)
					.build(EliteMobRules.ACOLYTE_ID)
	);
	public static final EntityType<MireMatriarchEntity> MIRE_MATRIARCH = Registry.register(
			Registries.ENTITY_TYPE,
			WitchWardMod.id(BiomeBossRules.MATRIARCH_ID),
			EntityType.Builder.create(MireMatriarchEntity::new, SpawnGroup.MONSTER)
					.setDimensions(BiomeBossRules.MATRIARCH_WIDTH, BiomeBossRules.MATRIARCH_HEIGHT)
					.maxTrackingRange(10)
					.trackingTickInterval(3)
					.build(BiomeBossRules.MATRIARCH_ID)
	);
	public static final EntityType<BorealMonarchEntity> BOREAL_MONARCH = Registry.register(
			Registries.ENTITY_TYPE,
			WitchWardMod.id(BiomeBossRules.MONARCH_ID),
			EntityType.Builder.create(BorealMonarchEntity::new, SpawnGroup.MONSTER)
					.setDimensions(BiomeBossRules.MONARCH_WIDTH, BiomeBossRules.MONARCH_HEIGHT)
					.maxTrackingRange(10)
					.trackingTickInterval(3)
					.build(BiomeBossRules.MONARCH_ID)
	);
	public static final EntityType<SolarPharaohEntity> SOLAR_PHARAOH = Registry.register(
			Registries.ENTITY_TYPE,
			WitchWardMod.id(BiomeBossRules.PHARAOH_ID),
			EntityType.Builder.create(SolarPharaohEntity::new, SpawnGroup.MONSTER)
					.setDimensions(BiomeBossRules.PHARAOH_WIDTH, BiomeBossRules.PHARAOH_HEIGHT)
					.makeFireImmune()
					.maxTrackingRange(10)
					.trackingTickInterval(3)
					.build(BiomeBossRules.PHARAOH_ID)
	);
	public static final EntityType<IcicleEntity> ICICLE = Registry.register(
			Registries.ENTITY_TYPE,
			WitchWardMod.id("icicle"),
			EntityType.Builder.<IcicleEntity>create(IcicleEntity::new, SpawnGroup.MISC)
					.setDimensions(0.3F, 0.3F)
					.maxTrackingRange(4)
					.trackingTickInterval(10)
					.build("icicle")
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
		FabricDefaultAttributeRegistry.register(CINDER_IMP, CinderImpEntity.createImpAttributes());
		FabricDefaultAttributeRegistry.register(SWAMP_WIDOW, SwampWidowEntity.createWidowAttributes());
		FabricDefaultAttributeRegistry.register(FROST_REVENANT, FrostRevenantEntity.createRevenantAttributes());
		FabricDefaultAttributeRegistry.register(VOID_ACOLYTE, VoidAcolyteEntity.createAcolyteAttributes());
		FabricDefaultAttributeRegistry.register(MIRE_MATRIARCH, MireMatriarchEntity.createMatriarchAttributes());
		FabricDefaultAttributeRegistry.register(BOREAL_MONARCH, BorealMonarchEntity.createMonarchAttributes());
		FabricDefaultAttributeRegistry.register(SOLAR_PHARAOH, SolarPharaohEntity.createPharaohAttributes());
		WitchWardMod.LOGGER.info("Registered Witch Ward entities");
	}
}
