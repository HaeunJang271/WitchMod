package net.haeun.witchward.ward;

/**
 * 결계 경계 원을 계산합니다. Minecraft 없이 단위 테스트할 수 있습니다.
 */
public final class WardBoundary {
	public static final int SEGMENTS = 72;
	public static final int REVEAL_TICKS = 160;
	public static final int PULSE_INTERVAL_TICKS = 8;

	private WardBoundary() {
	}

	/**
	 * 결계 중심에서 경계 원 위의 X 좌표를 구합니다.
	 *
	 * @param centerX 결계 중심 X
	 * @param radius 반경
	 * @param index 점 번호
	 * @param segments 원 분할 수
	 * @return 경계 X
	 */
	public static double pointX(double centerX, double radius, int index, int segments) {
		return centerX + Math.cos(angle(index, segments)) * radius;
	}

	/**
	 * 결계 중심에서 경계 원 위의 Z 좌표를 구합니다.
	 *
	 * @param centerZ 결계 중심 Z
	 * @param radius 반경
	 * @param index 점 번호
	 * @param segments 원 분할 수
	 * @return 경계 Z
	 */
	public static double pointZ(double centerZ, double radius, int index, int segments) {
		return centerZ + Math.sin(angle(index, segments)) * radius;
	}

	/**
	 * 이번 틱에 경계 입자를 뿌릴지 확인합니다.
	 *
	 * @param remainingTicks 남은 표시 틱
	 * @return 표시 중이고 주기가 맞으면 true
	 */
	public static boolean shouldPulse(int remainingTicks) {
		return remainingTicks > 0 && remainingTicks % PULSE_INTERVAL_TICKS == 0;
	}

	private static double angle(int index, int segments) {
		int safeSegments = Math.max(1, segments);
		return (Math.PI * 2.0D * Math.floorMod(index, safeSegments)) / safeSegments;
	}
}
