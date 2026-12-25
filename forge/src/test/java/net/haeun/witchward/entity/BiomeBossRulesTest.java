package net.haeun.witchward.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * 바이옴 보스의 체력, 페이즈 전환, 피해 보정, 광선 판정을 검증합니다.
 */
class BiomeBossRulesTest {
	@Test
	void healthMatchesSpec() {
		assertEquals(420.0D, BiomeBossRules.MATRIARCH_HEALTH);
		assertEquals(480.0D, BiomeBossRules.MONARCH_HEALTH);
		assertEquals(520.0D, BiomeBossRules.PHARAOH_HEALTH);
	}

	@Test
	void phaseTwoStartsAtHalfHealth() {
		assertFalse(BiomeBossRules.isPhaseTwo(420.0F, 420.0F));
		assertFalse(BiomeBossRules.isPhaseTwo(210.5F, 420.0F));
		assertTrue(BiomeBossRules.isPhaseTwo(210.0F, 420.0F));
		assertTrue(BiomeBossRules.isPhaseTwo(1.0F, 420.0F));
		assertFalse(BiomeBossRules.isPhaseTwo(0.0F, 420.0F));
	}

	@Test
	void phaseTwoShortensIntervals() {
		assertEquals(120, BiomeBossRules.abilityInterval(120, false));
		assertEquals(90, BiomeBossRules.abilityInterval(120, true));
	}

	@Test
	void iceShieldIsWeakToRangedAndFire() {
		assertEquals(3.5F, BiomeBossRules.shieldedDamage(10.0F, false, false), 0.001F);
		assertEquals(12.5F, BiomeBossRules.shieldedDamage(10.0F, true, false), 0.001F);
		assertEquals(17.5F, BiomeBossRules.shieldedDamage(10.0F, false, true), 0.001F);
		assertEquals(17.5F, BiomeBossRules.shieldedDamage(10.0F, true, true), 0.001F);
	}

	@Test
	void beamDistanceClampsToSegmentEnds() {
		assertEquals(4.0D, BiomeBossRules.segmentDistanceSquared(5, 2, 0, 0, 0, 0, 10, 0, 0), 1.0E-9D);
		assertEquals(9.0D, BiomeBossRules.segmentDistanceSquared(13, 0, 0, 0, 0, 0, 10, 0, 0), 1.0E-9D);
		assertEquals(4.0D, BiomeBossRules.segmentDistanceSquared(-2, 0, 0, 0, 0, 0, 10, 0, 0), 1.0E-9D);
		assertEquals(1.0D, BiomeBossRules.segmentDistanceSquared(1, 0, 0, 0, 0, 0, 0, 0, 0), 1.0E-9D);
	}
}
