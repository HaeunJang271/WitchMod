package net.haeun.witchward.familiar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * {@link FamiliarRules}와 {@link FamiliarKind} 규칙을 검증합니다.
 */
class FamiliarRulesTest {
	@Test
	void kindTogglesBetweenCatAndOwl() {
		assertEquals(FamiliarKind.OWL, FamiliarKind.CAT.toggle());
		assertEquals(FamiliarKind.CAT, FamiliarKind.OWL.toggle());
		assertEquals(FamiliarKind.OWL, FamiliarKind.fromId("owl"));
		assertEquals(FamiliarKind.CAT, FamiliarKind.fromId("unknown"));
	}

	@Test
	void owlRangeGrowsOnFullMoonNightAndResummonNeedsDew() {
		assertEquals(16.0D, FamiliarRules.CAT_RADIUS);
		assertEquals(24.0D, FamiliarRules.owlDetectRadius(false));
		assertEquals(36.0D, FamiliarRules.owlDetectRadius(true));
		assertTrue(FamiliarRules.needsMoonDew(true));
		assertFalse(FamiliarRules.needsMoonDew(false));
		assertTrue(FamiliarRules.withinRadius(256.0D, 16.0D));
		assertFalse(FamiliarRules.withinRadius(257.0D, 16.0D));
	}

	@Test
	void passivesAndIngredientDetectionFollowKindAndNight() {
		assertTrue(FamiliarRules.catAnomalyAura(true, true));
		assertFalse(FamiliarRules.catAnomalyAura(false, true));
		assertFalse(FamiliarRules.catAnomalyAura(true, false));
		assertTrue(FamiliarRules.scaresCreepers(true));
		assertFalse(FamiliarRules.scaresCreepers(false));
		assertEquals(6.0F, FamiliarRules.CREEPER_FLEE_DISTANCE);
		assertTrue(FamiliarRules.owlNightVision(true, true));
		assertFalse(FamiliarRules.owlNightVision(false, true));
		assertTrue(FamiliarRules.isDetectedIngredient("witch_ward:night_herb"));
		assertTrue(FamiliarRules.isDetectedIngredient("moon_dew"));
		assertFalse(FamiliarRules.isDetectedIngredient("minecraft:wheat"));
		assertFalse(FamiliarRules.isDetectedIngredient(null));
	}

	@Test
	void owlHoversAtPlayerShoulderHeight() {
		assertEquals(1.0D, FamiliarRules.owlHoverY(0.0D, 1.8D, 0.7D), 0.0001D);
		assertTrue(FamiliarRules.owlNeedsTeleport(12.1D));
		assertFalse(FamiliarRules.owlNeedsTeleport(12.0D));
	}
}
