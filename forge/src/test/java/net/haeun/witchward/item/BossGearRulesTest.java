package net.haeun.witchward.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * 바이옴 보스 전리품 장비의 수치와 판정을 검증합니다.
 */
class BossGearRulesTest {
	private static final int NETHERITE_DAMAGE = 4;

	@Test
	void astralScytheOutclassesEclipseScythe() {
		assertEquals(20, NETHERITE_DAMAGE + AstralScytheRules.ATTACK_DAMAGE_BONUS);
		assertTrue(AstralScytheRules.ATTACK_DAMAGE_BONUS > EclipseScytheRules.ATTACK_DAMAGE_BONUS);
		assertTrue(AstralScytheRules.SWEEP_DAMAGE > EclipseScytheRules.SWEEP_DAMAGE);
		assertTrue(AstralScytheRules.BOSS_DAMAGE > 1.0F);
	}

	@Test
	void slashesFanOutEvenly() {
		assertEquals(3, AstralScytheRules.SLASH_COUNT);
		assertEquals(-14.0F, AstralScytheRules.slashAngle(0));
		assertEquals(0.0F, AstralScytheRules.slashAngle(1));
		assertEquals(14.0F, AstralScytheRules.slashAngle(2));
	}

	@Test
	void venomConeOnlyHitsAhead() {
		assertTrue(BossGearRules.insideCone(0, 1, 0, 3, 4.5D));
		assertTrue(BossGearRules.insideCone(0, 1, 2, 2, 4.5D));
		assertFalse(BossGearRules.insideCone(0, 1, 0, -3, 4.5D));
		assertFalse(BossGearRules.insideCone(0, 1, 0, 5, 4.5D));
		assertTrue(BossGearRules.insideCone(0, 0, 1, 1, 4.5D));
	}

	@Test
	void sunGearOnlyReducesBossDamage() {
		assertEquals(20.0F, BossGearRules.bossDamageTaken(20.0F, 2, false));
		assertEquals(17.0F, BossGearRules.bossDamageTaken(20.0F, 1, true), 0.001F);
		assertEquals(14.0F, BossGearRules.bossDamageTaken(20.0F, 2, true), 0.001F);
	}
}
