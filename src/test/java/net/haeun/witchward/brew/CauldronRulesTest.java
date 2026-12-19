package net.haeun.witchward.brew;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * {@link CauldronRules} 물 단계와 추출 수량을 검증합니다.
 */
class CauldronRulesTest {
	@Test
	void dewFillsUpToThreeAndDropsOnBrew() {
		assertTrue(CauldronRules.canFillDew(2));
		assertFalse(CauldronRules.canFillDew(3));
		assertEquals(3, CauldronRules.fillDew(2));
		assertEquals(3, CauldronRules.fillDew(3));
		assertEquals(1, CauldronRules.consumeDew(2));
		assertEquals(0, CauldronRules.consumeDew(0));
	}

	@Test
	void ingredientsAndFullMoonYieldAreLimited() {
		assertTrue(CauldronRules.isIngredient(CauldronRules.NIGHT_HERB));
		assertTrue(CauldronRules.isIngredient(CauldronRules.FIRE_SHARD));
		assertFalse(CauldronRules.isIngredient(CauldronRules.MOON_DEW));
		assertTrue(CauldronRules.canInsertIngredient(3));
		assertFalse(CauldronRules.canInsertIngredient(4));
		assertEquals(1, CauldronRules.brewCount(false));
		assertEquals(2, CauldronRules.brewCount(true));
	}
}
