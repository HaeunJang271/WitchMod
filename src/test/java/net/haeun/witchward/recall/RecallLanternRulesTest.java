package net.haeun.witchward.recall;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * {@link RecallLanternRules} 귀환 판정을 검증합니다.
 */
class RecallLanternRulesTest {
	@Test
	void cooldownAndDimensionGatesMatchSpec() {
		assertEquals(400, RecallLanternRules.COOLDOWN_TICKS);
		assertTrue(RecallLanternRules.canRecall(false));
		assertFalse(RecallLanternRules.canRecall(true));
		assertTrue(RecallLanternRules.sameDimension("minecraft:overworld", "minecraft:overworld"));
		assertFalse(RecallLanternRules.sameDimension("minecraft:overworld", "minecraft:the_nether"));
		assertEquals(65, RecallLanternRules.standY(64));
	}
}
