package net.haeun.witchward.night;

/**
 * 밤 탐험 재료 수집 규칙입니다. Minecraft 없이 단위 테스트할 수 있습니다.
 */
public final class NightRules {
	public static final long NIGHT_START = 13000L;
	public static final long NIGHT_END = 23000L;
	public static final float HERB_DROP_CHANCE = 0.12F;
	public static final float DEW_CHANCE = 0.55F;
	public static final float DEW_WATER_CHANCE = 0.85F;
	public static final int DEW_COOLDOWN_TICKS = 200;
	public static final int NYX_COOLDOWN_TICKS = 2400;
	public static final int NYX_PULSE_TICKS = 400;
	public static final int NYX_EFFECT_TICKS = 300;
	public static final int WATER_RADIUS = 4;

	private NightRules() {
	}

	/**
	 * 하루 시간이 밤 탐험 구간인지 확인합니다.
	 *
	 * @param timeOfDay 월드 timeOfDay
	 * @return 13000~23000이면 true
	 */
	public static boolean isNight(long timeOfDay) {
		long wrapped = Math.floorMod(timeOfDay, 24000L);
		return wrapped >= NIGHT_START && wrapped <= NIGHT_END;
	}

	/**
	 * 밤의 허브가 추가로 떨어질지 확인합니다.
	 *
	 * @param night 밤인지
	 * @param foragePlant 잔디나 꽃인지
	 * @param roll 0 이상 1 미만 난수
	 * @return 드랍하면 true
	 */
	public static boolean shouldDropHerb(boolean night, boolean foragePlant, float roll) {
		return night && foragePlant && roll < HERB_DROP_CHANCE;
	}

	/**
	 * 달빛 이슬 획득에 성공하는지 확인합니다.
	 *
	 * @param night 밤인지
	 * @param skyVisible 하늘이 보이는지
	 * @param nearWater 물가인지
	 * @param roll 0 이상 1 미만 난수
	 * @return 성공하면 true
	 */
	public static boolean dewSucceeds(boolean night, boolean skyVisible, boolean nearWater, float roll) {
		if (!night || !skyVisible) {
			return false;
		}
		float chance = nearWater ? DEW_WATER_CHANCE : DEW_CHANCE;
		return roll < chance;
	}

	/**
	 * 달빛 이슬 획득 수량을 반환합니다.
	 *
	 * @param nearWater 물가인지
	 * @return 물가면 2, 아니면 1
	 */
	public static int dewCount(boolean nearWater) {
		return nearWater ? 2 : 1;
	}
}
