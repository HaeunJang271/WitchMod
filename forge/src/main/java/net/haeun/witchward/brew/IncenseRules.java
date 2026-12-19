package net.haeun.witchward.brew;

/**
 * 향로 지속 시간과 반경입니다.
 * Minecraft 없이 단위 테스트할 수 있습니다.
 */
public final class IncenseRules {
	public static final int DURATION_TICKS = 12000;
	public static final int RADIUS = 20;
	public static final int EFFECT_TICKS = 300;
	public static final int EFFECT_INTERVAL_TICKS = 20;

	private IncenseRules() {
	}

	/**
	 * 향로를 켰을 때 남은 시간을 반환합니다.
	 *
	 * @return 10분 틱
	 */
	public static int startDuration() {
		return DURATION_TICKS;
	}

	/**
	 * 한 틱이 지난 뒤의 남은 시간을 계산합니다.
	 *
	 * @param remaining 현재 남은 틱
	 * @return 0 미만으로 내려가지 않는 틱
	 */
	public static int tickDown(int remaining) {
		return Math.max(0, remaining - 1);
	}

	/**
	 * 향로가 켜져 있는지 확인합니다.
	 *
	 * @param remaining 남은 틱
	 * @return 1 이상이면 true
	 */
	public static boolean isBurning(int remaining) {
		return remaining > 0;
	}
}
