package net.haeun.witchward.night;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * {@link NightRules} 밤 판정과 채집 확률을 검증합니다.
 */
class NightRulesTest {
	@Test
	void nightWindowMatchesExplorationHours() {
		assertTrue(NightRules.isNight(13000));
		assertTrue(NightRules.isNight(23000));
		assertFalse(NightRules.isNight(12999));
		assertFalse(NightRules.isNight(23001));
		assertFalse(NightRules.isNight(1000));
	}

	@Test
	void herbDropsOnlyAtNightOnForagePlants() {
		assertTrue(NightRules.shouldDropHerb(true, true, 0.11F));
		assertFalse(NightRules.shouldDropHerb(true, true, 0.12F));
		assertFalse(NightRules.shouldDropHerb(false, true, 0.01F));
		assertFalse(NightRules.shouldDropHerb(true, false, 0.01F));
	}

	@Test
	void dewNeedsNightSkyAndImprovesNearWater() {
		assertFalse(NightRules.dewSucceeds(false, true, false, 0.0F));
		assertFalse(NightRules.dewSucceeds(true, false, true, 0.0F));
		assertTrue(NightRules.dewSucceeds(true, true, false, 0.54F));
		assertFalse(NightRules.dewSucceeds(true, true, false, 0.55F));
		assertTrue(NightRules.dewSucceeds(true, true, true, 0.84F));
		assertEquals(1, NightRules.dewCount(false));
		assertEquals(2, NightRules.dewCount(true));
	}
}
