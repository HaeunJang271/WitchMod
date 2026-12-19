package net.haeun.witchward.moon;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * {@link MoonPhaseHudRules} 표시 조건과 우측 상단 배치를 검증합니다.
 */
class MoonPhaseHudRulesTest {
	@Test
	void showsOnlyOnClearNightGameplay() {
		assertTrue(MoonPhaseHudRules.shouldShow(true, true, false, false));
		assertFalse(MoonPhaseHudRules.shouldShow(false, true, false, false));
		assertFalse(MoonPhaseHudRules.shouldShow(true, false, false, false));
		assertFalse(MoonPhaseHudRules.shouldShow(true, true, true, false));
		assertFalse(MoonPhaseHudRules.shouldShow(true, true, false, true));
	}

	@Test
	void panelStaysInsideTopRight() {
		int panelWidth = MoonPhaseHudRules.panelWidth(36);
		int left = MoonPhaseHudRules.panelLeft(320, panelWidth);
		assertEquals(32, MoonPhaseHudRules.panelTop());
		assertEquals(26, MoonPhaseHudRules.EFFECT_SLOT);
		assertTrue(left >= 2);
		assertTrue(left + panelWidth <= 320 - 6);
		assertTrue(MoonPhaseHudRules.textLeft(left) > MoonPhaseHudRules.discLeft(left));
		assertTrue(MoonPhaseHudRules.discTop(MoonPhaseHudRules.panelTop()) > MoonPhaseHudRules.panelTop());
	}
}
