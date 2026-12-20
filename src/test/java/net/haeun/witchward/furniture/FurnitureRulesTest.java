package net.haeun.witchward.furniture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import net.haeun.witchward.ward.WardConstants;

/**
 * {@link FurnitureRules} 건조, 성장, 충전 수치를 검증합니다.
 */
class FurnitureRulesTest {
	@Test
	void fullMoonDoublesDrying() {
		assertEquals(1, FurnitureRules.dryStep(false));
		assertEquals(2, FurnitureRules.dryStep(true));
		assertFalse(FurnitureRules.dryFinished(1199));
		assertTrue(FurnitureRules.dryFinished(1200));
	}

	@Test
	void dryingLookFollowsProgress() {
		assertEquals(0, FurnitureRules.dryStage(false, false, 0));
		assertEquals(1, FurnitureRules.dryStage(true, false, 0));
		assertEquals(2, FurnitureRules.dryStage(true, false, 400));
		assertEquals(3, FurnitureRules.dryStage(true, false, 800));
		assertEquals(4, FurnitureRules.dryStage(false, true, 1200));
	}

	@Test
	void potHarvestAndDriedHerbBeatFreshHerb() {
		assertFalse(FurnitureRules.potMature(1199));
		assertTrue(FurnitureRules.potMature(1200));
		assertEquals(2, FurnitureRules.POT_HARVEST_COUNT);
		assertEquals(600, FurnitureRules.DRIED_REGEN_TICKS);
		assertTrue(FurnitureRules.driedChargesMore(FurnitureRules.DRIED_WARD_GAIN, WardConstants.HERB_ENERGY_GAIN));
	}
}
