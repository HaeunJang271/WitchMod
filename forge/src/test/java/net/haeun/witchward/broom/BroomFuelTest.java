package net.haeun.witchward.broom;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * {@link BroomFuel} 충전과 소모 규칙을 검증합니다.
 */
class BroomFuelTest {
	@Test
	void clampAndRechargeStayInRange() {
		assertEquals(0, BroomFuel.clamp(-4));
		assertEquals(100, BroomFuel.clamp(140));
		assertEquals(80, BroomFuel.recharge(50));
		assertEquals(100, BroomFuel.recharge(90));
		assertEquals(100, BroomFuel.recharge(50, BroomFuel.MOON_DEW_RECHARGE));
		assertEquals(70, BroomFuel.recharge(20, BroomFuel.MOON_DEW_RECHARGE));
	}

	@Test
	void consumeEveryFortyTicksAndBlockAscentAtZero() {
		assertFalse(BroomFuel.shouldConsume(0));
		assertFalse(BroomFuel.shouldConsume(39));
		assertTrue(BroomFuel.shouldConsume(40));
		assertEquals(49, BroomFuel.consume(50));
		assertEquals(0, BroomFuel.consume(0));
		assertFalse(BroomFuel.canAscend(0));
		assertTrue(BroomFuel.canAscend(1));
	}
}
