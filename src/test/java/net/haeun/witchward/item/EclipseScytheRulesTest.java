package net.haeun.witchward.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * 일식의 낫 위더 확률과 부채꼴 참격 범위를 검증합니다.
 */
class EclipseScytheRulesTest {
	@Test
	void witherChanceAndSlashConeMatchSpec() {
		assertEquals(5, EclipseScytheRules.ATTACK_DAMAGE_BONUS);
		assertEquals(-2.2F, EclipseScytheRules.ATTACK_SPEED);
		assertEquals(60, EclipseScytheRules.WITHER_TICKS);
		assertEquals(120, EclipseScytheRules.COOLDOWN_TICKS);
		assertEquals(8.0F, EclipseScytheRules.SLASH_DAMAGE);
		assertTrue(EclipseScytheRules.appliesWither(0.19F));
		assertFalse(EclipseScytheRules.appliesWither(0.2F));
		assertTrue(EclipseScytheRules.insideSlash(0.0D, 0.0D, 5.0D, 0.0D, 1.0D));
		assertTrue(EclipseScytheRules.insideSlash(3.0D, 1.0D, 3.0D, 0.0D, 1.0D));
		assertFalse(EclipseScytheRules.insideSlash(0.0D, 0.0D, 7.0D, 0.0D, 1.0D));
		assertFalse(EclipseScytheRules.insideSlash(0.0D, 0.0D, -3.0D, 0.0D, 1.0D));
		assertFalse(EclipseScytheRules.insideSlash(5.0D, 0.0D, 0.0D, 0.0D, 1.0D));
		assertFalse(EclipseScytheRules.insideSlash(0.0D, 4.0D, 2.0D, 0.0D, 1.0D));
	}
}
