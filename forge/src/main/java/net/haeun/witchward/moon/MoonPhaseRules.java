package net.haeun.witchward.moon;

/**
 * 달 위상 번호와 보름달·그믐달 보정을 계산합니다.
 * Minecraft 없이 단위 테스트할 수 있습니다.
 */
public final class MoonPhaseRules {
	public static final int FULL_MOON = 0;
	public static final int NEW_MOON = 4;
	public static final int PHASE_COUNT = 8;
	public static final long NIGHT_TIME = 18000L;
	public static final long DAY_TICKS = 24000L;

	private MoonPhaseRules() {
	}

	/**
	 * 위상을 0~7로 맞춥니다.
	 *
	 * @param phase 원본 위상
	 * @return 보정된 위상
	 */
	public static int wrap(int phase) {
		return Math.floorMod(phase, PHASE_COUNT);
	}

	/**
	 * 보름달인지 확인합니다.
	 *
	 * @param phase 달 위상
	 * @return 0이면 true
	 */
	public static boolean isFullMoon(int phase) {
		return wrap(phase) == FULL_MOON;
	}

	/**
	 * 그믐달인지 확인합니다.
	 *
	 * @param phase 달 위상
	 * @return 4이면 true
	 */
	public static boolean isNewMoon(int phase) {
		return wrap(phase) == NEW_MOON;
	}

	/**
	 * 위상 한글 이름을 반환합니다.
	 *
	 * @param phase 달 위상
	 * @return 한글 이름
	 */
	public static String koreanName(int phase) {
		return switch (wrap(phase)) {
			case 0 -> "보름달";
			case 1 -> "기울어가는 달";
			case 2 -> "하현달";
			case 3 -> "그믐 직전";
			case 4 -> "그믐달";
			case 5 -> "초승달";
			case 6 -> "상현달";
			default -> "차오르는 달";
		};
	}

	/**
	 * HUD에 쓸 달 심볼을 반환합니다.
	 *
	 * @param phase 달 위상
	 * @return 이모지 심볼
	 */
	public static String symbol(int phase) {
		return switch (wrap(phase)) {
			case 0 -> "🌕";
			case 1 -> "🌖";
			case 2 -> "🌗";
			case 3 -> "🌘";
			case 4 -> "🌑";
			case 5 -> "🌒";
			case 6 -> "🌓";
			default -> "🌔";
		};
	}

	/**
	 * 번역 키를 반환합니다.
	 *
	 * @param phase 달 위상
	 * @return 번역 키
	 */
	public static String nameKey(int phase) {
		return "moon.witch_ward.phase." + wrap(phase);
	}

	/**
	 * 보름달 밤에 수량을 2배로 만듭니다.
	 *
	 * @param amount 기본 수량
	 * @param fullMoonNight 보름달 밤이면 true
	 * @return 보정 수량
	 */
	public static int harvestCount(int amount, boolean fullMoonNight) {
		return fullMoonNight ? net.haeun.witchward.config.WitchWardConfig.get().scaleFullMoon(amount) : amount;
	}

	/**
	 * 보름달 밤에 버프 지속 시간을 1.5배로 만듭니다.
	 *
	 * @param ticks 기본 틱
	 * @param fullMoonNight 보름달 밤이면 true
	 * @return 보정 틱
	 */
	public static int buffDuration(int ticks, boolean fullMoonNight) {
		return fullMoonNight ? Math.round(ticks * 1.5F) : ticks;
	}

	/**
	 * 그믐달 대이변의 마릿수를 30% 늘립니다.
	 *
	 * @param count 기본 마릿수
	 * @param greater 대이변이면 true
	 * @return 보정 마릿수
	 */
	public static int anomalyCount(int count, boolean greater) {
		return greater ? Math.max(1, Math.round(count * 1.3F)) : count;
	}

	/**
	 * 그믐달 대이변의 체력을 30% 늘립니다.
	 *
	 * @param health 기본 체력
	 * @param greater 대이변이면 true
	 * @return 보정 체력
	 */
	public static float anomalyHealth(float health, boolean greater) {
		return greater ? health * 1.3F : health;
	}

	/**
	 * 목표 위상의 밤 시각을 계산합니다.
	 *
	 * @param timeOfDay 현재 하루 시간
	 * @param currentPhase 현재 위상
	 * @param targetPhase 목표 위상
	 * @return 목표 밤의 timeOfDay
	 */
	public static long nightTimeForPhase(long timeOfDay, int currentPhase, int targetPhase) {
		int delta = Math.floorMod(wrap(targetPhase) - wrap(currentPhase), PHASE_COUNT);
		long dayStart = Math.floorDiv(timeOfDay, DAY_TICKS) * DAY_TICKS;
		return dayStart + delta * DAY_TICKS + NIGHT_TIME;
	}
}
