package net.haeun.witchward.worldgen;

/**
 * 구조물 생성 반경, 희귀도, 결계석 초기 마력을 정의합니다.
 */
public final class StructureRules {
	public static final int ALTAR_RADIUS = 2;
	public static final int COTTAGE_RADIUS = 3;
	public static final int MAX_HEIGHT_DELTA = 1;
	public static final int ALTAR_RARITY = 32;
	public static final int COTTAGE_RARITY = 72;
	public static final int COTTAGE_WARD_ENERGY = 30;

	private StructureRules() {
	}

	/**
	 * 표본 높이가 기준 높이에서 허용 범위 안인지 확인합니다.
	 *
	 * @param baseY 기준 Y
	 * @param sampleY 표본 Y
	 * @param maxDelta 허용 높이 차
	 * @return 허용 범위이면 true
	 */
	public static boolean withinHeightDelta(int baseY, int sampleY, int maxDelta) {
		return Math.abs(sampleY - baseY) <= maxDelta;
	}

	/**
	 * 마녀 오두막이 야생 제단보다 더 드물게 생성되는지 확인합니다.
	 *
	 * @return 오두막 희귀도가 더 크면 true
	 */
	public static boolean cottageRarerThanAltar() {
		return COTTAGE_RARITY > ALTAR_RARITY;
	}
}
