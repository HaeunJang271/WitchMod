package net.haeun.witchward.brew;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * {@link CauldronRecipes} 조합 판별을 검증합니다.
 */
class CauldronRecipesTest {
	@Test
	void matchesThreeBrewsWhenDewIsPresent() {
		assertEquals(
				CauldronRecipes.BrewResult.PURIFYING_POTION,
				CauldronRecipes.match(1, List.of(CauldronRules.NIGHT_HERB)).orElseThrow()
		);
		assertEquals(
				CauldronRecipes.BrewResult.WARD_OIL,
				CauldronRecipes.match(2, List.of(CauldronRules.EARTH_SHARD, CauldronRules.FIRE_SHARD)).orElseThrow()
		);
		assertEquals(
				CauldronRecipes.BrewResult.MOON_MIST_INCENSE,
				CauldronRecipes.match(3, List.of(CauldronRules.WATER_SHARD, CauldronRules.AIR_SHARD)).orElseThrow()
		);
	}

	@Test
	void rejectsMissingDewOrWrongMix() {
		assertTrue(CauldronRecipes.match(0, List.of(CauldronRules.NIGHT_HERB)).isEmpty());
		assertTrue(CauldronRecipes.match(1, List.of(CauldronRules.FIRE_SHARD)).isEmpty());
		assertTrue(CauldronRecipes.match(1, List.of(CauldronRules.NIGHT_HERB, CauldronRules.FIRE_SHARD)).isEmpty());
	}
}
