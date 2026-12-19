package net.haeun.witchward.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * {@link WitchGearRules} 장비 보정을 검증합니다.
 */
class WitchGearRulesTest {
	@Test
	void hatReducesDivinationCooldownByThirtyPercent() {
		assertEquals(600, WitchGearRules.divinationCooldown(600, false));
		assertEquals(420, WitchGearRules.divinationCooldown(600, true));
		assertEquals(840, WitchGearRules.divinationCooldown(1200, true));
	}

	@Test
	void cloakSavesFuelAndSoftensFalls() {
		assertEquals(40, WitchGearRules.broomConsumeInterval(40, false));
		assertEquals(80, WitchGearRules.broomConsumeInterval(40, true));
		assertEquals(10.0F, WitchGearRules.fallDistance(10.0F, false));
		assertEquals(5.0F, WitchGearRules.fallDistance(10.0F, true));
	}

	@Test
	void fullSetBoostsWardChargeAndCutsAnomalyDamage() {
		assertTrue(WitchGearRules.isFullSet(true, true, true));
		assertFalse(WitchGearRules.isFullSet(true, true, false));
		assertEquals(30, WitchGearRules.boostWardCharge(20, true));
		assertEquals(20, WitchGearRules.boostWardCharge(20, false));
		assertEquals(8.0F, WitchGearRules.anomalyDamage(10.0F, true, true));
		assertEquals(10.0F, WitchGearRules.anomalyDamage(10.0F, true, false));
		assertTrue(WitchGearRules.grantsNightVision(true, true));
		assertFalse(WitchGearRules.grantsNightSpeed(true, false));
		assertTrue(WitchGearRules.shouldTick(40));
	}
}
