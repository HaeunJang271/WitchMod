package net.haeun.witchward.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * 균열 수호자 능력치가 요청 수치와 같은지 검증합니다.
 */
class EclipseGuardianRulesTest {
	@Test
	void guardianStatsMatchSpec() {
		assertEquals(80.0D, EclipseGuardianRules.MAX_HEALTH);
		assertEquals(8.0D, EclipseGuardianRules.ATTACK_DAMAGE);
		assertEquals(0.6D, EclipseGuardianRules.KNOCKBACK_RESISTANCE);
		assertEquals(0.27D, EclipseGuardianRules.MOVEMENT_SPEED);
		assertEquals("eclipse_guardian", EclipseGuardianRules.ENTITY_ID);
		assertTrue(EclipseGuardianRules.matchesSize(0.9F, 2.4F));
		assertFalse(EclipseGuardianRules.matchesSize(0.6F, 2.9F));
	}
}
