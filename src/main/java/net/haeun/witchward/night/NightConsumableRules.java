package net.haeun.witchward.night;

/**
 * 밤 재료 섭취와 충전에 쓰는 고정 수치입니다.
 */
public final class NightConsumableRules {
	public static final float DEW_HEAL = 4.0F;
	public static final int DEW_NIGHT_VISION_TICKS = 1200;
	public static final int HERB_REGEN_TICKS = 400;
	public static final int HERB_DAY_HUNGER = 2;
	public static final float HERB_DAY_SATURATION = 0.4F;
	public static final int TEA_DURATION_TICKS = 3600;
	public static final int USE_TICKS = 32;
	public static final int HERB_WARD_GAIN = 15;
	public static final int ESSENCE_SHARD_COUNT = 3;
	public static final int CALM_TICKS = 400;

	private NightConsumableRules() {
	}

	/**
	 * 밤의 허브가 재생을 주는지 확인합니다.
	 *
	 * @param night 밤인지
	 * @return 밤이면 true
	 */
	public static boolean herbGrantsRegen(boolean night) {
		return night;
	}

	/**
	 * 낮에 허브가 주는 허기 회복량을 반환합니다.
	 *
	 * @param night 밤인지
	 * @return 낮이면 허기 회복량, 밤이면 0
	 */
	public static int herbDayHunger(boolean night) {
		return night ? 0 : HERB_DAY_HUNGER;
	}
}
