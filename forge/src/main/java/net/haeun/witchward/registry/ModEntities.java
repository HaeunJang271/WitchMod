package net.haeun.witchward.registry;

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
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;

/**
 * Witch Ward 엔티티 등록소입니다.
 */
public final class ModEntities {
	public static EntityType<BroomEntity> BROOM;
	public static EntityType<PurifyingPotionEntity> PURIFYING_POTION;
	public static EntityType<FamiliarEntity> FAMILIAR;
	public static EntityType<WandFireballEntity> WAND_FIREBALL;
	public static EntityType<EclipseSlashEntity> ECLIPSE_SLASH;
	public static EntityType<EclipseGuardianEntity> ECLIPSE_GUARDIAN;
	public static EntityType<AshenWraithEntity> ASHEN_WRAITH;
	public static EntityType<ThornGolemEntity> THORN_GOLEM;
	public static EntityType<CinderImpEntity> CINDER_IMP;
	public static EntityType<SwampWidowEntity> SWAMP_WIDOW;
	public static EntityType<FrostRevenantEntity> FROST_REVENANT;
	public static EntityType<VoidAcolyteEntity> VOID_ACOLYTE;
	public static EntityType<MireMatriarchEntity> MIRE_MATRIARCH;
	public static EntityType<BorealMonarchEntity> BOREAL_MONARCH;
	public static EntityType<SolarPharaohEntity> SOLAR_PHARAOH;
	public static EntityType<IcicleEntity> ICICLE;

	private ModEntities() {
	}

	/**
	 * 엔티티 타입을 등록합니다.
	 *
	 * @param event 레지스트리 등록 이벤트
	 */
	public static void register(RegisterEvent event) {
		event.register(ForgeRegistries.Keys.ENTITY_TYPES, helper -> {
			BROOM = EntityType.Builder.of(BroomEntity::new, MobCategory.MISC)
					.sized(1.1F, 0.5F)
					.clientTrackingRange(10)
					.updateInterval(1)
					.build("broom");
			PURIFYING_POTION = EntityType.Builder.<PurifyingPotionEntity>of(PurifyingPotionEntity::new, MobCategory.MISC)
					.sized(0.25F, 0.25F)
					.clientTrackingRange(4)
					.updateInterval(10)
					.build("purifying_potion");
			FAMILIAR = EntityType.Builder.of(FamiliarEntity::new, MobCategory.CREATURE)
					.sized(0.6F, 0.7F)
					.clientTrackingRange(10)
					.updateInterval(2)
					.build("familiar");
			WAND_FIREBALL = EntityType.Builder.<WandFireballEntity>of(WandFireballEntity::new, MobCategory.MISC)
					.sized(0.3125F, 0.3125F)
					.clientTrackingRange(4)
					.updateInterval(10)
					.build("wand_fireball");
			ECLIPSE_SLASH = EntityType.Builder.<EclipseSlashEntity>of(EclipseSlashEntity::new, MobCategory.MISC)
					.sized(1.0F, 0.5F)
					.clientTrackingRange(6)
					.updateInterval(10)
					.noSave()
					.build("eclipse_slash");
			ECLIPSE_GUARDIAN = EntityType.Builder.of(EclipseGuardianEntity::new, MobCategory.MONSTER)
					.sized(EclipseGuardianRules.WIDTH, EclipseGuardianRules.HEIGHT)
					.clientTrackingRange(10)
					.updateInterval(3)
					.build(EclipseGuardianRules.ENTITY_ID);
			ASHEN_WRAITH = EntityType.Builder.of(AshenWraithEntity::new, MobCategory.MONSTER)
					.sized(MidBossRules.WRAITH_WIDTH, MidBossRules.WRAITH_HEIGHT)
					.clientTrackingRange(10)
					.updateInterval(3)
					.build(MidBossRules.WRAITH_ID);
			THORN_GOLEM = EntityType.Builder.of(ThornGolemEntity::new, MobCategory.MONSTER)
					.sized(MidBossRules.GOLEM_WIDTH, MidBossRules.GOLEM_HEIGHT)
					.clientTrackingRange(10)
					.updateInterval(3)
					.build(MidBossRules.GOLEM_ID);
			CINDER_IMP = EntityType.Builder.of(CinderImpEntity::new, MobCategory.MONSTER)
					.sized(EliteMobRules.IMP_WIDTH, EliteMobRules.IMP_HEIGHT)
					.fireImmune()
					.clientTrackingRange(10)
					.updateInterval(3)
					.build(EliteMobRules.IMP_ID);
			SWAMP_WIDOW = EntityType.Builder.of(SwampWidowEntity::new, MobCategory.MONSTER)
					.sized(EliteMobRules.WIDOW_WIDTH, EliteMobRules.WIDOW_HEIGHT)
					.clientTrackingRange(10)
					.updateInterval(3)
					.build(EliteMobRules.WIDOW_ID);
			FROST_REVENANT = EntityType.Builder.of(FrostRevenantEntity::new, MobCategory.MONSTER)
					.sized(EliteMobRules.REVENANT_WIDTH, EliteMobRules.REVENANT_HEIGHT)
					.clientTrackingRange(10)
					.updateInterval(3)
					.build(EliteMobRules.REVENANT_ID);
			VOID_ACOLYTE = EntityType.Builder.of(VoidAcolyteEntity::new, MobCategory.MONSTER)
					.sized(EliteMobRules.ACOLYTE_WIDTH, EliteMobRules.ACOLYTE_HEIGHT)
					.clientTrackingRange(10)
					.updateInterval(3)
					.build(EliteMobRules.ACOLYTE_ID);
			MIRE_MATRIARCH = EntityType.Builder.of(MireMatriarchEntity::new, MobCategory.MONSTER)
					.sized(BiomeBossRules.MATRIARCH_WIDTH, BiomeBossRules.MATRIARCH_HEIGHT)
					.clientTrackingRange(10)
					.updateInterval(3)
					.build(BiomeBossRules.MATRIARCH_ID);
			BOREAL_MONARCH = EntityType.Builder.of(BorealMonarchEntity::new, MobCategory.MONSTER)
					.sized(BiomeBossRules.MONARCH_WIDTH, BiomeBossRules.MONARCH_HEIGHT)
					.clientTrackingRange(10)
					.updateInterval(3)
					.build(BiomeBossRules.MONARCH_ID);
			SOLAR_PHARAOH = EntityType.Builder.of(SolarPharaohEntity::new, MobCategory.MONSTER)
					.sized(BiomeBossRules.PHARAOH_WIDTH, BiomeBossRules.PHARAOH_HEIGHT)
					.fireImmune()
					.clientTrackingRange(10)
					.updateInterval(3)
					.build(BiomeBossRules.PHARAOH_ID);
			ICICLE = EntityType.Builder.<IcicleEntity>of(IcicleEntity::new, MobCategory.MISC)
					.sized(0.3F, 0.3F)
					.clientTrackingRange(4)
					.updateInterval(10)
					.build("icicle");
			helper.register(WitchWardMod.id("broom"), BROOM);
			helper.register(WitchWardMod.id("purifying_potion"), PURIFYING_POTION);
			helper.register(WitchWardMod.id("familiar"), FAMILIAR);
			helper.register(WitchWardMod.id("wand_fireball"), WAND_FIREBALL);
			helper.register(WitchWardMod.id("eclipse_slash"), ECLIPSE_SLASH);
			helper.register(WitchWardMod.id(EclipseGuardianRules.ENTITY_ID), ECLIPSE_GUARDIAN);
			helper.register(WitchWardMod.id(MidBossRules.WRAITH_ID), ASHEN_WRAITH);
			helper.register(WitchWardMod.id(MidBossRules.GOLEM_ID), THORN_GOLEM);
			helper.register(WitchWardMod.id(EliteMobRules.IMP_ID), CINDER_IMP);
			helper.register(WitchWardMod.id(EliteMobRules.WIDOW_ID), SWAMP_WIDOW);
			helper.register(WitchWardMod.id(EliteMobRules.REVENANT_ID), FROST_REVENANT);
			helper.register(WitchWardMod.id(EliteMobRules.ACOLYTE_ID), VOID_ACOLYTE);
			helper.register(WitchWardMod.id(BiomeBossRules.MATRIARCH_ID), MIRE_MATRIARCH);
			helper.register(WitchWardMod.id(BiomeBossRules.MONARCH_ID), BOREAL_MONARCH);
			helper.register(WitchWardMod.id(BiomeBossRules.PHARAOH_ID), SOLAR_PHARAOH);
			helper.register(WitchWardMod.id("icicle"), ICICLE);
			WitchWardMod.LOGGER.info("Registered Witch Ward entities");
		});
	}

	/**
	 * 사역마와 균열 수호자의 기본 능력치를 등록합니다.
	 *
	 * @param event 엔티티 능력치 이벤트
	 */
	public static void onAttributeCreation(EntityAttributeCreationEvent event) {
		event.put(FAMILIAR, FamiliarEntity.createFamiliarAttributes().build());
		event.put(ECLIPSE_GUARDIAN, EclipseGuardianEntity.createGuardianAttributes().build());
		event.put(ASHEN_WRAITH, AshenWraithEntity.createWraithAttributes().build());
		event.put(THORN_GOLEM, ThornGolemEntity.createGolemAttributes().build());
		event.put(CINDER_IMP, CinderImpEntity.createImpAttributes().build());
		event.put(SWAMP_WIDOW, SwampWidowEntity.createWidowAttributes().build());
		event.put(FROST_REVENANT, FrostRevenantEntity.createRevenantAttributes().build());
		event.put(VOID_ACOLYTE, VoidAcolyteEntity.createAcolyteAttributes().build());
		event.put(MIRE_MATRIARCH, MireMatriarchEntity.createMatriarchAttributes().build());
		event.put(BOREAL_MONARCH, BorealMonarchEntity.createMonarchAttributes().build());
		event.put(SOLAR_PHARAOH, SolarPharaohEntity.createPharaohAttributes().build());
	}
}
