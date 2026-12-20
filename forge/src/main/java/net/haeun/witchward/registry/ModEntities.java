package net.haeun.witchward.registry;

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
	public static EntityType<EclipseGuardianEntity> ECLIPSE_GUARDIAN;
	public static EntityType<AshenWraithEntity> ASHEN_WRAITH;
	public static EntityType<ThornGolemEntity> THORN_GOLEM;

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
			helper.register(WitchWardMod.id("broom"), BROOM);
			helper.register(WitchWardMod.id("purifying_potion"), PURIFYING_POTION);
			helper.register(WitchWardMod.id("familiar"), FAMILIAR);
			helper.register(WitchWardMod.id("wand_fireball"), WAND_FIREBALL);
			helper.register(WitchWardMod.id(EclipseGuardianRules.ENTITY_ID), ECLIPSE_GUARDIAN);
			helper.register(WitchWardMod.id(MidBossRules.WRAITH_ID), ASHEN_WRAITH);
			helper.register(WitchWardMod.id(MidBossRules.GOLEM_ID), THORN_GOLEM);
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
	}
}
