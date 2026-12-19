package net.haeun.witchward.divination;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * 점술 테이블 리딩 거리 규칙을 검증합니다.
 */
class ReadingRulesTest {
	@Test
	void tableReadingRangeIsEightBlocks() {
		assertEquals(8.0D, ReadingTargetFinder.RANGE);
		assertTrue(ReadingTargetFinder.RANGE > 0.0D);
	}
}
