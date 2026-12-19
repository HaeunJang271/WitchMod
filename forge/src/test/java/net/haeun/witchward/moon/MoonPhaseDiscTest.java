package net.haeun.witchward.moon;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * {@link MoonPhaseDisc}가 보름달과 그믐달을 구분해 그리는지 검증합니다.
 */
class MoonPhaseDiscTest {
	@Test
	void fullMoonIsBrightAndNewMoonKeepsARim() {
		assertEquals(MoonPhaseDisc.Pixel.LIT, MoonPhaseDisc.pixel(0, 8, 8));
		assertEquals(MoonPhaseDisc.Pixel.SHADE, MoonPhaseDisc.pixel(4, 8, 8));
		assertTrue(MoonPhaseDisc.litCount(0) > MoonPhaseDisc.litCount(1));
		assertTrue(MoonPhaseDisc.litCount(1) > MoonPhaseDisc.litCount(2));
		assertTrue(MoonPhaseDisc.litCount(2) > MoonPhaseDisc.litCount(3));
		assertTrue(MoonPhaseDisc.litCount(3) > MoonPhaseDisc.litCount(4));
		assertEquals(0, MoonPhaseDisc.litCount(4));
		assertTrue(MoonPhaseDisc.visibleCount(0) > 40);
		assertTrue(MoonPhaseDisc.visibleCount(4) > 40);
	}

	@Test
	void quartersLightOppositeSides() {
		int lastQuarterLeft = litOnSide(2, true);
		int lastQuarterRight = litOnSide(2, false);
		int firstQuarterLeft = litOnSide(6, true);
		int firstQuarterRight = litOnSide(6, false);
		assertTrue(lastQuarterLeft > lastQuarterRight);
		assertTrue(firstQuarterRight > firstQuarterLeft);
	}

	private static int litOnSide(int phase, boolean leftSide) {
		int count = 0;
		int mid = MoonPhaseDisc.SIZE / 2;
		for (int y = 0; y < MoonPhaseDisc.SIZE; y++) {
			for (int x = 0; x < MoonPhaseDisc.SIZE; x++) {
				boolean onLeft = x < mid;
				if (onLeft == leftSide && MoonPhaseDisc.pixel(phase, x, y) == MoonPhaseDisc.Pixel.LIT) {
					count++;
				}
			}
		}
		return count;
	}
}
