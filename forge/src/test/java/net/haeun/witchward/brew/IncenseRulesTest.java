package net.haeun.witchward.brew;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * {@link IncenseRules} 지속 시간과 반경을 검증합니다.
 */
class IncenseRulesTest {
	@Test
	void burnerLastsTenMinutesAndStopsAtZero() {
		assertEquals(12000, IncenseRules.startDuration());
		assertEquals(20, IncenseRules.RADIUS);
		assertEquals(300, IncenseRules.EFFECT_TICKS);
		assertEquals(11999, IncenseRules.tickDown(12000));
		assertEquals(0, IncenseRules.tickDown(0));
		assertTrue(IncenseRules.isBurning(1));
		assertFalse(IncenseRules.isBurning(0));
	}
}
