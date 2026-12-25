package net.haeun.witchward.wand;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import net.haeun.witchward.item.ElementType;

/**
 * {@link ElementalWandRules}와 원소 순환을 검증합니다.
 */
class ElementalWandRulesTest {
	@Test
	void defaultAndCycleStayOnFourElements() {
		assertEquals(ElementType.FIRE, ElementType.fromWandKey(null));
		assertEquals(ElementType.FIRE, ElementType.fromWandKey("unknown"));
		assertEquals(ElementType.WATER, ElementType.FIRE.next());
		assertEquals(ElementType.AIR, ElementType.WATER.next());
		assertEquals(ElementType.EARTH, ElementType.AIR.next());
		assertEquals(ElementType.FIRE, ElementType.EARTH.next());
		assertEquals("earth", ElementType.EARTH.wandKey());
	}

	@Test
	void cooldownsMatchRequestedTicks() {
		assertEquals(20, ElementalWandRules.cooldownTicks(ElementType.FIRE));
		assertEquals(28, ElementalWandRules.cooldownTicks(ElementType.WATER));
		assertEquals(28, ElementalWandRules.cooldownTicks(ElementType.AIR));
		assertEquals(40, ElementalWandRules.cooldownTicks(ElementType.EARTH));
		assertEquals(16, ElementalWandRules.cooldownTicks(ElementType.FIRE, true));
		assertEquals(32, ElementalWandRules.cooldownTicks(ElementType.EARTH, true));
	}

	@Test
	void greaterWandHitsHarderAndRecoversFaster() {
		assertEquals(14, ElementalWandRules.cooldownTicks(ElementType.FIRE, false, WandTier.GREATER));
		assertEquals(20, ElementalWandRules.cooldownTicks(ElementType.FIRE, false, WandTier.BASIC));
		assertEquals(14.0F, ElementalWandRules.damage(10.0F, false, WandTier.GREATER), 0.0001F);
		assertEquals(18.2F, ElementalWandRules.damage(10.0F, true, WandTier.GREATER), 0.0001F);
		assertEquals(160, WandTier.BASIC.cooldown(ElementalWandRules.ULTIMATE_COOLDOWN));
		assertEquals(112, WandTier.GREATER.cooldown(ElementalWandRules.ULTIMATE_COOLDOWN));
	}

	@Test
	void fullMoonScalesDamageAndDuration() {
		assertEquals(6.0F, ElementalWandRules.scale(6.0F, false), 0.0001F);
		assertEquals(7.8F, ElementalWandRules.scale(6.0F, true), 0.0001F);
		assertEquals(60, ElementalWandRules.scaleTicks(60, false));
		assertEquals(78, ElementalWandRules.scaleTicks(60, true));
		assertEquals(7, ElementalWandRules.scaleSeconds(5, true));
	}

	@Test
	void frontConeRejectsBehindAndFarTargets() {
		assertTrue(ElementalWandRules.inFrontCone(0, 0, 1, 0, 0, 4, 6.0D, 0.45D));
		assertFalse(ElementalWandRules.inFrontCone(0, 0, 1, 0, 0, -2, 6.0D, 0.45D));
		assertFalse(ElementalWandRules.inFrontCone(0, 0, 1, 0, 0, 8, 6.0D, 0.45D));
	}
}
