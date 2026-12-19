package net.haeun.witchward.anomaly;

/**
 * 이변 이벤트의 진행 단계입니다.
 */
public enum AnomalyPhase {
	IDLE,
	WARNING,
	WAVE;

	/**
	 * 저장된 이름에서 단계를 복원합니다.
	 *
	 * @param name 단계 이름
	 * @return 일치하는 단계, 없으면 IDLE
	 */
	public static AnomalyPhase fromName(String name) {
		if (name == null || name.isBlank()) {
			return IDLE;
		}
		try {
			return AnomalyPhase.valueOf(name);
		} catch (IllegalArgumentException exception) {
			return IDLE;
		}
	}
}
