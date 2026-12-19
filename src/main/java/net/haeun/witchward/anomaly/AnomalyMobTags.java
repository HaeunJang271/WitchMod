package net.haeun.witchward.anomaly;

import net.minecraft.entity.Entity;

/**
 * 이변 몹 식별 태그를 다룹니다.
 */
public final class AnomalyMobTags {
	private AnomalyMobTags() {
	}

	/**
	 * 엔티티에 이변 몹 태그를 붙입니다.
	 *
	 * @param entity 대상 엔티티
	 */
	public static void mark(Entity entity) {
		if (entity == null) {
			return;
		}
		entity.addCommandTag(AnomalyConstants.MOB_TAG);
	}

	/**
	 * 이변 몹인지 확인합니다.
	 *
	 * @param entity 대상 엔티티
	 * @return 태그가 있으면 true
	 */
	public static boolean isAnomalyMob(Entity entity) {
		return entity != null && entity.getCommandTags().contains(AnomalyConstants.MOB_TAG);
	}
}
