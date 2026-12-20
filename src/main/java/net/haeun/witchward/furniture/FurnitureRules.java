package net.haeun.witchward.furniture;

/**
 * 가구 블록과 말린 밤의 허브에 쓰는 고정 수치입니다.
 */
public final class FurnitureRules {
	public static final int DRY_TICKS = 1200;
	public static final int POT_GROW_TICKS = 1200;
	public static final int POT_HARVEST_COUNT = 2;
	public static final int DRIED_REGEN_TICKS = 600;
	public static final int DRIED_HUNGER = 4;
	public static final float DRIED_SATURATION = 0.6F;
	public static final int DRIED_WARD_GAIN = 25;
	public static final int LAMP_LIGHT = 14;
	public static final int POT_LIGHT = 4;
	public static final int DRY_EMPTY = 0;
	public static final int DRY_READY = 4;

	private FurnitureRules() {
	}

	/**
	 * 건조 진행량을 반환합니다. 보름달 밤에는 두 배로 마릅니다.
	 *
	 * @param fullMoonNight 보름달 밤인지
	 * @return 이번 틱에 더할 진행량
	 */
	public static int dryStep(boolean fullMoonNight) {
		return fullMoonNight ? 2 : 1;
	}

	/**
	 * 건조가 끝났는지 확인합니다.
	 *
	 * @param progress 누적 진행 틱
	 * @return 완료되었으면 true
	 */
	public static boolean dryFinished(int progress) {
		return progress >= DRY_TICKS;
	}

	/**
	 * 건조 모습을 0~4 단계로 바꿉니다. 0은 빈 건조대, 4는 완성입니다.
	 *
	 * @param drying 건조 중인지
	 * @param ready 완성되었는지
	 * @param progress 누적 진행 틱
	 * @return 표시 단계
	 */
	public static int dryStage(boolean drying, boolean ready, int progress) {
		if (ready) {
			return DRY_READY;
		}
		if (!drying) {
			return DRY_EMPTY;
		}
		int clamped = Math.max(0, Math.min(progress, DRY_TICKS - 1));
		return 1 + (clamped * 3) / DRY_TICKS;
	}

	/**
	 * 화분 성장이 끝났는지 확인합니다.
	 *
	 * @param progress 누적 성장 틱
	 * @return 수확 가능하면 true
	 */
	public static boolean potMature(int progress) {
		return progress >= POT_GROW_TICKS;
	}

	/**
	 * 말린 허브의 결계 충전량이 생허브보다 큰지 확인합니다.
	 *
	 * @param driedGain 말린 허브 충전량
	 * @param freshGain 생허브 충전량
	 * @return 말린 허브가 더 크면 true
	 */
	public static boolean driedChargesMore(int driedGain, int freshGain) {
		return driedGain > freshGain;
	}
}
