package net.haeun.witchward.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * 늪지 수확자의 소환 한도와 이변에 섞이는 공허의 시종 수를 검증합니다.
 */
class EliteMobRulesTest {
	@Test
	void broodStopsAtLimit() {
		assertEquals(2, EliteMobRules.broodCount(0));
		assertEquals(1, EliteMobRules.broodCount(3));
		assertEquals(0, EliteMobRules.broodCount(4));
		assertEquals(0, EliteMobRules.broodCount(9));
	}

	@Test
	void acolytesJoinFromSecondWave() {
		assertEquals(0, EliteMobRules.acolyteCount(1, true));
		assertEquals(1, EliteMobRules.acolyteCount(2, false));
		assertEquals(2, EliteMobRules.acolyteCount(3, true));
	}
}
