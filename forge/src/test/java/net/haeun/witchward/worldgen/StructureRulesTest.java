package net.haeun.witchward.worldgen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

/**
 * {@link StructureRules}와 배치 JSON 희귀도를 검증합니다.
 */
class StructureRulesTest {
	@Test
	void heightDeltaAllowsOneBlock() {
		assertTrue(StructureRules.withinHeightDelta(64, 65, StructureRules.MAX_HEIGHT_DELTA));
		assertFalse(StructureRules.withinHeightDelta(64, 66, StructureRules.MAX_HEIGHT_DELTA));
	}

	@Test
	void cottageIsRarerThanAltar() {
		assertTrue(StructureRules.cottageRarerThanAltar());
		assertEquals(30, StructureRules.COTTAGE_WARD_ENERGY);
	}

	@Test
	void placedFeatureRarityMatchesRules() throws Exception {
		assertEquals(StructureRules.ALTAR_RARITY, rarity("wild_altar"));
		assertEquals(StructureRules.COTTAGE_RARITY, rarity("witch_cottage"));
	}

	private static int rarity(String name) throws Exception {
		Path path = Path.of("src/main/resources/data/witch_ward/worldgen/placed_feature", name + ".json");
		String json = Files.readString(path);
		int index = json.indexOf("\"chance\"");
		String digits = json.substring(index).replaceAll("[^0-9]", " ").trim().split("\\s+")[0];
		return Integer.parseInt(digits);
	}
}
