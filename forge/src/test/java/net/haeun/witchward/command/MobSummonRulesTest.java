package net.haeun.witchward.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * 자체 몹 소환 명령어의 대상과 개수 범위를 검증합니다.
 */
class MobSummonRulesTest {
	@Test
	void knownMobsAndCountRangeMatch() {
		assertTrue(MobSummonRules.isKnown("eclipse_guardian"));
		assertTrue(MobSummonRules.isKnown("ashen_wraith"));
		assertTrue(MobSummonRules.isKnown("thorn_golem"));
		assertTrue(MobSummonRules.isKnown("familiar"));
		assertTrue(MobSummonRules.isKnown("cinder_imp"));
		assertTrue(MobSummonRules.isKnown("swamp_widow"));
		assertTrue(MobSummonRules.isKnown("frost_revenant"));
		assertTrue(MobSummonRules.isKnown("void_acolyte"));
		assertTrue(MobSummonRules.isKnown("mire_matriarch"));
		assertTrue(MobSummonRules.isKnown("boreal_monarch"));
		assertTrue(MobSummonRules.isKnown("solar_pharaoh"));
		assertFalse(MobSummonRules.isKnown("zombie"));
		assertFalse(MobSummonRules.isKnown(null));
		assertEquals(1, MobSummonRules.clampCount(0));
		assertEquals(4, MobSummonRules.clampCount(4));
		assertEquals(10, MobSummonRules.clampCount(20));
	}
}
