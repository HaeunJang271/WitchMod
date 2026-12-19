package net.haeun.witchward.night;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * {@link NightConsumableRules} 섭취 수치를 검증합니다.
 */
class NightConsumableRulesTest {
	@Test
	void herbUsesRegenAtNightAndHungerByDay() {
		assertTrue(NightConsumableRules.herbGrantsRegen(true));
		assertFalse(NightConsumableRules.herbGrantsRegen(false));
		assertEquals(0, NightConsumableRules.herbDayHunger(true));
		assertEquals(2, NightConsumableRules.herbDayHunger(false));
	}

	@Test
	void drinkAndChargeConstantsMatchSpec() {
		assertEquals(4.0F, NightConsumableRules.DEW_HEAL);
		assertEquals(1200, NightConsumableRules.DEW_NIGHT_VISION_TICKS);
		assertEquals(400, NightConsumableRules.HERB_REGEN_TICKS);
		assertEquals(3600, NightConsumableRules.TEA_DURATION_TICKS);
		assertEquals(15, NightConsumableRules.HERB_WARD_GAIN);
		assertEquals(3, NightConsumableRules.ESSENCE_SHARD_COUNT);
		assertEquals(400, NightConsumableRules.CALM_TICKS);
	}
}
