package net.haeun.witchward.divination;

/**
 * 점술 추첨과 역방향 지속 시간처럼 Minecraft 없이 검증할 수 있는 규칙입니다.
 */
public final class DivinationRules {
	public static final int RUNE_COOLDOWN_TICKS = 600;
	public static final int TAROT_COOLDOWN_TICKS = 1200;
	public static final int RUNE_BUFF_TICKS = 3600;
	public static final int TAROT_BUFF_TICKS = 4800;
	public static final int REVERSED_MIN_SECONDS = 10;
	public static final int REVERSED_MAX_SECONDS = 15;

	private DivinationRules() {
	}

	/**
	 * 난수와 목록 크기로 뽑기 인덱스를 고릅니다.
	 *
	 * @param randomValue 0 이상 난수
	 * @param size 목록 크기
	 * @return 0 이상 size 미만 인덱스
	 */
	public static int pickIndex(int randomValue, int size) {
		if (size <= 0) {
			throw new IllegalArgumentException("size must be positive");
		}
		return Math.floorMod(randomValue, size);
	}

	/**
	 * 역방향 디버프 지속 틱을 계산합니다.
	 *
	 * @param extraSeconds 0~5 추가 초
	 * @return 10~15초 틱
	 */
	public static int reversedDurationTicks(int extraSeconds) {
		int extra = Math.floorMod(extraSeconds, REVERSED_MAX_SECONDS - REVERSED_MIN_SECONDS + 1);
		return (REVERSED_MIN_SECONDS + extra) * 20;
	}
}
