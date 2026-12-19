package net.haeun.witchward.brew;

import net.haeun.witchward.moon.MoonPhaseRules;

/**
 * 마법 가마솥의 물 단계와 추출 수량을 계산합니다.
 * Minecraft 없이 단위 테스트할 수 있습니다.
 */
public final class CauldronRules {
	public static final int MAX_DEW = 3;
	public static final int MAX_INGREDIENTS = 4;
	public static final String MOON_DEW = "moon_dew";
	public static final String NIGHT_HERB = "night_herb";
	public static final String FIRE_SHARD = "fire_shard";
	public static final String WATER_SHARD = "water_shard";
	public static final String AIR_SHARD = "air_shard";
	public static final String EARTH_SHARD = "earth_shard";

	private CauldronRules() {
	}

	/**
	 * 달빛 이슬을 더 채울 수 있는지 확인합니다.
	 *
	 * @param dewLevel 현재 단계
	 * @return 3 미만이면 true
	 */
	public static boolean canFillDew(int dewLevel) {
		return dewLevel < MAX_DEW;
	}

	/**
	 * 달빛 이슬을 한 단계 채웁니다.
	 *
	 * @param dewLevel 현재 단계
	 * @return 최대 3까지의 새 단계
	 */
	public static int fillDew(int dewLevel) {
		if (!canFillDew(dewLevel)) {
			return MAX_DEW;
		}
		return Math.max(0, dewLevel) + 1;
	}

	/**
	 * 추출 후 물 단계를 1 줄입니다.
	 *
	 * @param dewLevel 현재 단계
	 * @return 0 미만으로 내려가지 않는 단계
	 */
	public static int consumeDew(int dewLevel) {
		return Math.max(0, dewLevel - 1);
	}

	/**
	 * 재료를 더 넣을 수 있는지 확인합니다.
	 *
	 * @param ingredientCount 현재 재료 수
	 * @return 4개 미만이면 true
	 */
	public static boolean canInsertIngredient(int ingredientCount) {
		return ingredientCount < MAX_INGREDIENTS;
	}

	/**
	 * 가마솥에 넣을 수 있는 재료인지 확인합니다.
	 *
	 * @param itemId 아이템 경로
	 * @return 허브나 원소 파편이면 true
	 */
	public static boolean isIngredient(String itemId) {
		return NIGHT_HERB.equals(itemId)
				|| FIRE_SHARD.equals(itemId)
				|| WATER_SHARD.equals(itemId)
				|| AIR_SHARD.equals(itemId)
				|| EARTH_SHARD.equals(itemId);
	}

	/**
	 * 보름달 밤에 추출 결과 수를 계산합니다.
	 *
	 * @param fullMoonNight 보름달 밤이면 true
	 * @return 평소 1, 보름달 밤 2
	 */
	public static int brewCount(boolean fullMoonNight) {
		return MoonPhaseRules.harvestCount(1, fullMoonNight);
	}
}
