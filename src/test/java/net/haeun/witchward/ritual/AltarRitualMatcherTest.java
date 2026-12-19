package net.haeun.witchward.ritual;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * {@link AltarRitualMatcher} 조합 비교를 검증합니다.
 */
class AltarRitualMatcherTest {
	@Test
	void matchesRegardlessOfOrder() {
		assertTrue(AltarRitualMatcher.matches(
				List.of("witch_ward:water_shard", "minecraft:amethyst_shard"),
				List.of("minecraft:amethyst_shard", "witch_ward:water_shard")
		));
	}

	@Test
	void rejectsMissingOrExtraItems() {
		assertFalse(AltarRitualMatcher.matches(
				List.of("minecraft:amethyst_shard"),
				List.of("minecraft:amethyst_shard", "minecraft:redstone")
		));
		assertFalse(AltarRitualMatcher.matches(
				List.of("minecraft:amethyst_shard", "minecraft:redstone", "minecraft:stick"),
				List.of("minecraft:amethyst_shard", "minecraft:redstone")
		));
	}

	@Test
	void matchesDuplicateNightOfferings() {
		assertTrue(AltarRitualMatcher.matches(
				List.of("witch_ward:night_herb", "witch_ward:moon_dew", "witch_ward:night_herb", "witch_ward:moon_dew"),
				List.of("witch_ward:moon_dew", "witch_ward:moon_dew", "witch_ward:night_herb", "witch_ward:night_herb")
		));
	}
}
