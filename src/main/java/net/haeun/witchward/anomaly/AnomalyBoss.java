package net.haeun.witchward.anomaly;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.entity.EclipseGuardianEntity;
import net.haeun.witchward.entity.EclipseGuardianRules;
import net.haeun.witchward.registry.ModEntities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;

/**
 * 마지막 웨이브에 나오는 밤의 균열 수호자를 만듭니다.
 */
public final class AnomalyBoss {
	public static final String BOSS_TAG = "witch_ward_rift_guardian";
	public static final double MAX_HEALTH = EclipseGuardianRules.MAX_HEALTH;

	private AnomalyBoss() {
	}

	/**
	 * 지정 위치에 전용 균열 수호자를 소환합니다.
	 *
	 * @param world 서버 월드
	 * @param pos 소환 위치
	 * @return 소환된 보스, 실패하면 null
	 */
	public static EclipseGuardianEntity spawn(ServerWorld world, BlockPos pos) {
		if (world == null || pos == null) {
			WitchWardMod.LOGGER.warn("Skipped rift guardian spawn because world or pos was null");
			return null;
		}
		EclipseGuardianEntity boss = ModEntities.ECLIPSE_GUARDIAN.create(world);
		if (boss == null) {
			WitchWardMod.LOGGER.warn("Failed to create rift guardian");
			return null;
		}
		boss.refreshPositionAndAngles(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, world.random.nextFloat() * 360.0F, 0.0F);
		boss.initialize(world, world.getLocalDifficulty(pos), SpawnReason.EVENT, null, null);
		boss.setPersistent();
		AnomalyMobTags.mark(boss);
		boss.addCommandTag(BOSS_TAG);
		applyStats(boss);
		boss.setCustomName(Text.translatable("entity.witch_ward.rift_guardian").formatted(Formatting.DARK_PURPLE));
		boss.setCustomNameVisible(true);
		boss.setGlowing(true);
		world.spawnEntity(boss);
		WitchWardMod.LOGGER.info("Spawned rift guardian at {}", pos);
		return boss;
	}

	/**
	 * 보스인지 확인합니다.
	 *
	 * @param entity 대상
	 * @return 보스 태그가 있거나 전용 균열 수호자이면 true
	 */
	public static boolean isBoss(Entity entity) {
		return entity instanceof EclipseGuardianEntity
				|| (entity != null && entity.getCommandTags().contains(BOSS_TAG));
	}

	private static void applyStats(EclipseGuardianEntity boss) {
		var health = boss.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
		if (health == null) {
			WitchWardMod.LOGGER.warn("Rift guardian is missing max health");
		} else {
			health.setBaseValue(EclipseGuardianRules.MAX_HEALTH);
			boss.setHealth(boss.getMaxHealth());
		}
		var damage = boss.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE);
		if (damage != null) {
			damage.setBaseValue(EclipseGuardianRules.ATTACK_DAMAGE);
		}
		var knockback = boss.getAttributeInstance(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE);
		if (knockback != null) {
			knockback.setBaseValue(EclipseGuardianRules.KNOCKBACK_RESISTANCE);
		}
		var speed = boss.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
		if (speed != null) {
			speed.setBaseValue(EclipseGuardianRules.MOVEMENT_SPEED);
		}
	}
}
