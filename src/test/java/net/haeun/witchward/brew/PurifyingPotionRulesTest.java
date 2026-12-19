package net.haeun.witchward.brew;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * {@link PurifyingPotionRules} 효과 수치를 검증합니다.
 */
class PurifyingPotionRulesTest {
	@Test
	void splashNumbersMatchTheStepSpec() {
		assertEquals(6, PurifyingPotionRules.RADIUS);
		assertEquals(200, PurifyingPotionRules.REGEN_TICKS);
		assertEquals(300, PurifyingPotionRules.GLOW_TICKS);
		assertEquals(6.0F, PurifyingPotionRules.MAGIC_DAMAGE);
		assertTrue(PurifyingPotionRules.shouldAffectHostile(true, false));
		assertTrue(PurifyingPotionRules.shouldAffectHostile(false, true));
		assertFalse(PurifyingPotionRules.shouldAffectHostile(false, false));
	}
}
