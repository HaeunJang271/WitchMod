package net.haeun.witchward.ward;

/**
 * 결계 반경 판정입니다.
 * 블록 좌표만으로 계산하므로 이후 이변 이벤트나 밤 탐험에서도 재사용할 수 있습니다.
 */
public final class WardProtection {
	private WardProtection() {
	}

	/**
	 * 대상 좌표가 결계석 보호 반경 안에 있는지 확인합니다.
	 *
	 * @param wardX 결계석 X
	 * @param wardY 결계석 Y
	 * @param wardZ 결계석 Z
	 * @param targetX 대상 X
	 * @param targetY 대상 Y
	 * @param targetZ 대상 Z
	 * @param radius 보호 반경
	 * @return 유클리드 거리가 반경 이하이면 true
	 */
	public static boolean isInside(
			int wardX,
			int wardY,
			int wardZ,
			double targetX,
			double targetY,
			double targetZ,
			int radius
	) {
		double dx = (wardX + 0.5D) - targetX;
		double dy = (wardY + 0.5D) - targetY;
		double dz = (wardZ + 0.5D) - targetZ;
		return (dx * dx) + (dy * dy) + (dz * dz) <= (double) radius * (double) radius;
	}
}
