package net.haeun.witchward.ward;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.entity.Entity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.MobEntity;

/**
 * {@code MobEntity.initialize}에서 기록한 스폰 원인을 잠시 보관합니다.
 * {@code ServerEntityEvents.ENTITY_LOAD}가 자연 스폰만 골라내도록 돕습니다.
 */
public final class NaturalSpawnTracker {
	private static final Map<UUID, SpawnReason> REASONS = new ConcurrentHashMap<>();

	private NaturalSpawnTracker() {
	}

	/**
	 * 몹의 스폰 원인을 기록합니다.
	 *
	 * @param mob 대상 몹
	 * @param reason 스폰 원인
	 */
	public static void remember(MobEntity mob, SpawnReason reason) {
		if (mob == null || reason == null) {
			WitchWardLog.warnNullSpawn();
			return;
		}
		REASONS.put(mob.getUuid(), reason);
	}

	/**
	 * 기록된 원인이 자연 스폰인지 확인하고 기록을 제거합니다.
	 *
	 * @param entity 대상 엔티티
	 * @return 자연 스폰이면 true
	 */
	public static boolean consumeNatural(Entity entity) {
		if (entity == null) {
			return false;
		}
		SpawnReason reason = REASONS.remove(entity.getUuid());
		return reason == SpawnReason.NATURAL;
	}

	/**
	 * 로깅을 한곳으로 모으기 위한 작은 헬퍼입니다.
	 */
	private static final class WitchWardLog {
		private static void warnNullSpawn() {
			net.haeun.witchward.WitchWardMod.LOGGER.warn("Skipped spawn-reason tracking because mob or reason was null");
		}
	}
}
