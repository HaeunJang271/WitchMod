package net.haeun.witchward.broom;

/**
 * 빗자루 조종 입력을 속도로 바꿉니다.
 */
public final class BroomFlight {
	public static final double SPEED = 0.42D;
	public static final double ASCEND = 0.18D;
	public static final double HOVER_SINK = 0.025D;
	public static final double EMPTY_SINK = 0.06D;
	public static final double DRAG = 0.82D;

	private BroomFlight() {
	}

	/**
	 * 시선 yaw와 입력으로 다음 속도를 계산합니다.
	 *
	 * @param yaw 탑승자 yaw
	 * @param forward 전진 입력
	 * @param sideways 좌우 입력, 왼쪽이 양수
	 * @param jump 상승 입력
	 * @param fuel 현재 연료
	 * @param velX 현재 X 속도
	 * @param velY 현재 Y 속도
	 * @param velZ 현재 Z 속도
	 * @return [x, y, z] 속도
	 */
	public static double[] nextVelocity(
			float yaw,
			float forward,
			float sideways,
			boolean jump,
			int fuel,
			double velX,
			double velY,
			double velZ
	) {
		double yawRad = Math.toRadians(yaw);
		double lookX = -Math.sin(yawRad);
		double lookZ = Math.cos(yawRad);
		double leftX = -Math.sin(yawRad - Math.PI / 2.0D);
		double leftZ = Math.cos(yawRad - Math.PI / 2.0D);

		double nextX = velX * DRAG;
		double nextZ = velZ * DRAG;
		double nextY = velY * DRAG;

		boolean hasMove = Math.abs(forward) > 0.01F || Math.abs(sideways) > 0.01F;
		if (hasMove) {
			nextX += (lookX * forward + leftX * sideways) * SPEED;
			nextZ += (lookZ * forward + leftZ * sideways) * SPEED;
		}

		if (jump && BroomFuel.canAscend(fuel)) {
			nextY = ASCEND;
		} else if (!BroomFuel.canAscend(fuel)) {
			nextY = -EMPTY_SINK;
		} else if (!hasMove && !jump) {
			nextY = -HOVER_SINK;
		}

		return new double[] {nextX, nextY, nextZ};
	}
}
