package net.haeun.witchward.divination;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * {@link DivinationRules} 추첨과 역방향 지속 시간을 검증합니다.
 */
class DivinationRulesTest {
	@Test
	void pickIndexWrapsIntoRange() {
		assertEquals(0, DivinationRules.pickIndex(6, 6));
		assertEquals(5, DivinationRules.pickIndex(5, 6));
		assertEquals(1, DivinationRules.pickIndex(-5, 6));
	}

	@Test
	void pickIndexRejectsEmptyPool() {
		assertThrows(IllegalArgumentException.class, () -> DivinationRules.pickIndex(0, 0));
	}

	@Test
	void reversedDurationStaysBetweenTenAndFifteenSeconds() {
		for (int extra = 0; extra < 12; extra++) {
			int ticks = DivinationRules.reversedDurationTicks(extra);
			assertTrue(ticks >= 200 && ticks <= 300);
		}
	}
}
