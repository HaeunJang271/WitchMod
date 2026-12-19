package net.haeun.witchward.moon;

/**
 * 위상별 달 원반 픽셀을 계산합니다.
 * 글꼴 이모지에 의존하지 않고 HUD에 달을 그릴 수 있습니다.
 */
public final class MoonPhaseDisc {
	public static final int SIZE = 16;

	/**
	 * 원반 픽셀의 밝기 종류입니다.
	 */
	public enum Pixel {
		EMPTY,
		LIT,
		SHADE,
		RIM
	}

	private MoonPhaseDisc() {
	}

	/**
	 * 지정 좌표의 달 픽셀을 반환합니다.
	 *
	 * @param phase 달 위상
	 * @param x 원반 안 X
	 * @param y 원반 안 Y
	 * @return 픽셀 종류
	 */
	public static Pixel pixel(int phase, int x, int y) {
		int wrapped = MoonPhaseRules.wrap(phase);
		double center = (SIZE - 1) / 2.0D;
		double radius = 6.4D;
		double dx = x - center;
		double dy = y - center;
		double distance = Math.hypot(dx, dy);
		if (distance > radius + 0.55D) {
			return Pixel.EMPTY;
		}
		boolean rim = distance >= radius - 0.85D;
		if (wrapped == MoonPhaseRules.FULL_MOON) {
			return rim ? Pixel.RIM : Pixel.LIT;
		}
		if (wrapped == MoonPhaseRules.NEW_MOON) {
			return rim ? Pixel.RIM : Pixel.SHADE;
		}
		double shift = shadowShift(wrapped);
		boolean shadowed = Math.hypot(dx - shift, dy) <= radius;
		if (shadowed) {
			return rim ? Pixel.RIM : Pixel.SHADE;
		}
		return rim ? Pixel.RIM : Pixel.LIT;
	}

	/**
	 * 밝은 달 픽셀 수를 셉니다.
	 *
	 * @param phase 달 위상
	 * @return LIT 픽셀 수
	 */
	public static int litCount(int phase) {
		int count = 0;
		for (int y = 0; y < SIZE; y++) {
			for (int x = 0; x < SIZE; x++) {
				if (pixel(phase, x, y) == Pixel.LIT) {
					count++;
				}
			}
		}
		return count;
	}

	/**
	 * 그려지는 픽셀 수를 셉니다.
	 *
	 * @param phase 달 위상
	 * @return EMPTY가 아닌 픽셀 수
	 */
	public static int visibleCount(int phase) {
		int count = 0;
		for (int y = 0; y < SIZE; y++) {
			for (int x = 0; x < SIZE; x++) {
				if (pixel(phase, x, y) != Pixel.EMPTY) {
					count++;
				}
			}
		}
		return count;
	}

	private static double shadowShift(int phase) {
		return switch (phase) {
			case 1 -> -9.0D;
			case 2 -> 6.2D;
			case 3 -> 3.0D;
			case 5 -> -3.0D;
			case 6 -> -6.2D;
			case 7 -> 9.0D;
			default -> 0.0D;
		};
	}
}
