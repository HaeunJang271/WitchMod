package net.haeun.witchward.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * 일식의 낫 능력치, 인챈트 보정, 광역 베기 범위를 검증합니다.
 */
class EclipseScytheRulesTest {
	@Test
	void statsMatchSpec() {
		int netheriteBonus = 4;
		int playerBase = 1;
		assertEquals(14, playerBase + netheriteBonus + EclipseScytheRules.ATTACK_DAMAGE_BONUS);
		assertEquals(-2.0F, EclipseScytheRules.ATTACK_SPEED);
		assertEquals(60, EclipseScytheRules.MELEE_WITHER_TICKS);
		assertEquals(1, EclipseScytheRules.MELEE_WITHER_AMPLIFIER);
		assertEquals(40, EclipseScytheRules.MELEE_DARKNESS_TICKS);
		assertEquals(70, EclipseScytheRules.SLASH_COOLDOWN_TICKS);
		assertEquals(200, EclipseScytheRules.SWEEP_COOLDOWN_TICKS);
		assertEquals(2.0F, EclipseScytheRules.SWEEP_HEAL);
	}

	@Test
	void enchantmentsScaleFromUnenchantedBase() {
		assertEquals(12.0F, EclipseScytheRules.withEdge(EclipseScytheRules.SLASH_DAMAGE, 0));
		assertEquals(19.5F, EclipseScytheRules.withEdge(EclipseScytheRules.SLASH_DAMAGE, 5));
		assertEquals(18.0D, EclipseScytheRules.slashRange(0));
		assertEquals(30.0D, EclipseScytheRules.slashRange(3));
		assertTrue(EclipseScytheRules.slashWidth(1) > EclipseScytheRules.slashWidth(0));
		assertTrue(EclipseScytheRules.slashPierce(1) > EclipseScytheRules.slashPierce(0));
		assertEquals(0.0F, EclipseScytheRules.siphonHeal(0));
		assertEquals(4.0F, EclipseScytheRules.siphonHeal(2));
	}

	@Test
	void sweepReachesEveryDirectionWithinFiveBlocks() {
		assertTrue(EclipseScytheRules.insideSweep(5.0D, 0.0D, 0.0D));
		assertTrue(EclipseScytheRules.insideSweep(0.0D, 1.0D, -4.9D));
		assertFalse(EclipseScytheRules.insideSweep(4.0D, 0.0D, 4.0D));
		assertFalse(EclipseScytheRules.insideSweep(1.0D, 3.5D, 1.0D));
	}
}
