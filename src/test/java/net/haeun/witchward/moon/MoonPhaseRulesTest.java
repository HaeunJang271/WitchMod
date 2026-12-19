package net.haeun.witchward.moon;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * {@link MoonPhaseRules} 위상 판별과 보정을 검증합니다.
 */
class MoonPhaseRulesTest {
	@Test
	void fullAndNewMoonAreRecognized() {
		assertTrue(MoonPhaseRules.isFullMoon(0));
		assertTrue(MoonPhaseRules.isNewMoon(4));
		assertFalse(MoonPhaseRules.isFullMoon(4));
		assertEquals("보름달", MoonPhaseRules.koreanName(0));
		assertEquals("그믐달", MoonPhaseRules.koreanName(4));
		assertEquals("🌕", MoonPhaseRules.symbol(0));
		assertEquals("🌑", MoonPhaseRules.symbol(4));
	}

	@Test
	void fullMoonDoublesHarvestAndBuffs() {
		assertEquals(4, MoonPhaseRules.harvestCount(2, true));
		assertEquals(2, MoonPhaseRules.harvestCount(2, false));
		assertEquals(5400, MoonPhaseRules.buffDuration(3600, true));
	}

	@Test
	void newMoonScalesAnomalyAndNightJump() {
		assertEquals(4, MoonPhaseRules.anomalyCount(3, true));
		assertEquals(26.0F, MoonPhaseRules.anomalyHealth(20.0F, true));
		assertEquals(18000L + 4 * 24000L, MoonPhaseRules.nightTimeForPhase(1000L, 0, 4));
	}
}
