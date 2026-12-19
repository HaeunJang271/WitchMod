package net.haeun.witchward.ward;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * {@link WardBoundary} 원 좌표와 표시 주기를 검증합니다.
 */
class WardBoundaryTest {
	@Test
	void firstPointLiesOnThePositiveXEdge() {
		assertEquals(24.5D, WardBoundary.pointX(0.5D, 24.0D, 0, 72), 1.0E-6D);
		assertEquals(0.5D, WardBoundary.pointZ(0.5D, 24.0D, 0, 72), 1.0E-6D);
	}

	@Test
	void quarterTurnLiesOnThePositiveZEdge() {
		assertEquals(0.5D, WardBoundary.pointX(0.5D, 24.0D, 18, 72), 1.0E-6D);
		assertEquals(24.5D, WardBoundary.pointZ(0.5D, 24.0D, 18, 72), 1.0E-6D);
	}

	@Test
	void pulseOnlyDuringRevealWindow() {
		assertTrue(WardBoundary.shouldPulse(160));
		assertTrue(WardBoundary.shouldPulse(8));
		assertFalse(WardBoundary.shouldPulse(7));
		assertFalse(WardBoundary.shouldPulse(0));
	}
}
