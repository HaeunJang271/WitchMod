package net.haeun.witchward.guide;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import net.haeun.witchward.moon.MoonPhaseHudRules;

/**
 * 가이드 HUD의 표시 방식과 배치를 검증합니다.
 */
class GuideHudLayoutTest {
	@Test
	void keyCyclesThroughModes() {
		assertEquals(GuideHudMode.COLLAPSED, GuideHudMode.EXPANDED.next());
		assertEquals(GuideHudMode.HIDDEN, GuideHudMode.COLLAPSED.next());
		assertEquals(GuideHudMode.EXPANDED, GuideHudMode.HIDDEN.next());
		assertEquals(GuideHudMode.EXPANDED, GuideHudMode.fromName(null));
		assertEquals(GuideHudMode.HIDDEN, GuideHudMode.fromName("hidden"));
	}

	@Test
	void hidesBehindOtherScreens() {
		assertTrue(GuideHudLayout.shouldShow(GuideHudMode.COLLAPSED, true, false, false, false));
		assertFalse(GuideHudLayout.shouldShow(GuideHudMode.HIDDEN, true, false, false, false));
		assertFalse(GuideHudLayout.shouldShow(GuideHudMode.EXPANDED, false, false, false, false));
		assertFalse(GuideHudLayout.shouldShow(GuideHudMode.EXPANDED, true, true, false, false));
		assertFalse(GuideHudLayout.shouldShow(GuideHudMode.EXPANDED, true, false, true, false));
		assertFalse(GuideHudLayout.shouldShow(GuideHudMode.EXPANDED, true, false, false, true));
	}

	@Test
	void staysBelowEffectsAndMoonPanel() {
		int moonBottom = MoonPhaseHudRules.panelTop() + MoonPhaseHudRules.PANEL_HEIGHT;
		for (int height = 240; height <= 1080; height += 30) {
			int top = GuideHudLayout.panelTop(height, 90, 0);
			assertTrue(top > moonBottom);
			assertTrue(top + 90 <= height);
		}
	}

	@Test
	void avoidsTheScoreboard() {
		for (int lines = 1; lines <= 15; lines++) {
			int top = GuideHudLayout.panelTop(540, 90, lines);
			boolean below = top >= GuideHudLayout.sidebarBottom(540, lines);
			boolean above = top + 90 <= GuideHudLayout.sidebarTop(540, lines);
			assertTrue(below || above);
		}
	}

	@Test
	void staysSlim() {
		assertEquals(GuideHudLayout.MAX_WIDTH - GuideHudLayout.PADDING * 2, GuideHudLayout.maxTextWidth(640));
		assertTrue(GuideHudLayout.maxTextWidth(320) < GuideHudLayout.maxTextWidth(640));
	}
}
