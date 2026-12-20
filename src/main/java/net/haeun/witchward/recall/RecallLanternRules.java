package net.haeun.witchward.recall;

/**
 * 귀환 등불의 고정 수치와 판정입니다.
 */
public final class RecallLanternRules {
	public static final int COOLDOWN_TICKS = 400;
	public static final String DIMENSION_KEY = "dimension";
	public static final String X_KEY = "x";
	public static final String Y_KEY = "y";
	public static final String Z_KEY = "z";
	public static final String NAME_KEY = "name";

	private RecallLanternRules() {
	}

	/**
	 * 저장된 차원과 현재 차원이 같은지 확인합니다.
	 *
	 * @param boundDimension 귀속 차원
	 * @param currentDimension 현재 차원
	 * @return 같으면 true
	 */
	public static boolean sameDimension(String boundDimension, String currentDimension) {
		return boundDimension != null && boundDimension.equals(currentDimension);
	}

	/**
	 * 쿨다운이 끝났는지 확인합니다.
	 *
	 * @param coolingDown 아직 쿨다운 중인지
	 * @return 다시 쓸 수 있으면 true
	 */
	public static boolean canRecall(boolean coolingDown) {
		return !coolingDown;
	}

	/**
	 * 귀속 좌표 위에 설 수 있는 기본 높이를 반환합니다.
	 *
	 * @param boundY 귀속 블록 Y
	 * @return 블록 바로 위 Y
	 */
	public static int standY(int boundY) {
		return boundY + 1;
	}
}
