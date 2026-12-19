package net.haeun.witchward.anomaly;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * {@link AnomalyRules} 스케줄과 마릿수 계산을 검증합니다.
 */
class AnomalyRulesTest {
	@Test
	void warningWindowMatchesNightTicks() {
		assertTrue(AnomalyRules.isWarningWindow(13000));
		assertTrue(AnomalyRules.isWarningWindow(14000));
		assertFalse(AnomalyRules.isWarningWindow(12999));
		assertFalse(AnomalyRules.isWarningWindow(14001));
	}

	@Test
	void cycleRequiresThreeDays() {
		assertFalse(AnomalyRules.isCycleReady(71999, -1));
		assertTrue(AnomalyRules.isCycleReady(72000, -1));
		assertFalse(AnomalyRules.isCycleReady(100000, 40000));
		assertTrue(AnomalyRules.isCycleReady(112000, 40000));
	}

	@Test
	void naturalStartNeedsIdleNightAndPlayers() {
		assertTrue(AnomalyRules.shouldStartNaturally(72000, 13000, -1, true, true));
		assertFalse(AnomalyRules.shouldStartNaturally(72000, 13000, -1, false, true));
		assertFalse(AnomalyRules.shouldStartNaturally(72000, 1000, -1, true, true));
	}

	@Test
	void surfaceSpawnRejectsCavesAndFluids() {
		assertTrue(AnomalyRules.isSurfaceSpawn(true, true, true, true, false, 72, 63));
		assertFalse(AnomalyRules.isSurfaceSpawn(false, true, true, true, false, 72, 63));
		assertFalse(AnomalyRules.isSurfaceSpawn(true, true, true, true, true, 72, 63));
		assertFalse(AnomalyRules.isSurfaceSpawn(true, true, true, true, false, 54, 63));
	}

	@Test
	void remainingCycleAndForecastKinds() {
		assertEquals(72000L, AnomalyRules.ticksUntilNextCycle(0L, -1L));
		assertEquals(0L, AnomalyRules.ticksUntilNextCycle(72000L, -1L));
		assertEquals(3, AnomalyRules.remainingDaysCeil(72000L));
		assertEquals(1, AnomalyRules.remainingDaysCeil(1L));
		assertEquals(AnomalyRules.ForecastKind.DAYS, AnomalyRules.forecastKind(true, 24000L));
		assertEquals(AnomalyRules.ForecastKind.TONIGHT, AnomalyRules.forecastKind(true, 0L));
		assertEquals(AnomalyRules.ForecastKind.IN_PROGRESS, AnomalyRules.forecastKind(false, 0L));
	}

	@Test
	void mobCountScalesWithPlayersAndWave() {
		assertEquals(3, AnomalyRules.mobCount(1, 1));
		assertEquals(5, AnomalyRules.mobCount(2, 1));
		assertEquals(4, AnomalyRules.mobCount(1, 2));
		assertEquals(16, AnomalyRules.mobCount(20, 2));
	}
}
