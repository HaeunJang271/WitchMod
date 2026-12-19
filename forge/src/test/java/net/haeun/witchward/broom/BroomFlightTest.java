package net.haeun.witchward.broom;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * {@link BroomFlight} 조종 속도 계산을 검증합니다.
 */
class BroomFlightTest {
	@Test
	void jumpAscendsWhenFueledAndSinksWhenEmpty() {
		double[] fueled = BroomFlight.nextVelocity(0.0F, 0.0F, 0.0F, true, 10, 0.0D, 0.0D, 0.0D);
		assertEquals(BroomFlight.ASCEND, fueled[1], 0.0001D);

		double[] empty = BroomFlight.nextVelocity(0.0F, 0.0F, 0.0F, true, 0, 0.0D, 0.0D, 0.0D);
		assertEquals(-BroomFlight.EMPTY_SINK, empty[1], 0.0001D);
	}

	@Test
	void idleHoverSinksSlightly() {
		double[] hover = BroomFlight.nextVelocity(0.0F, 0.0F, 0.0F, false, 20, 0.0D, 0.0D, 0.0D);
		assertEquals(-BroomFlight.HOVER_SINK, hover[1], 0.0001D);
	}

	@Test
	void forwardMovesAlongYawZeroSouth() {
		double[] moved = BroomFlight.nextVelocity(0.0F, 1.0F, 0.0F, false, 20, 0.0D, 0.0D, 0.0D);
		assertTrue(moved[2] > 0.0D);
		assertEquals(0.0D, moved[0], 0.0001D);
	}
}
