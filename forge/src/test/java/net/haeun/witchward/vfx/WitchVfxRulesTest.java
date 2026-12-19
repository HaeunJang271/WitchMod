package net.haeun.witchward.vfx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * {@link WitchVfxRules} 피치와 꼬리 주기를 검증합니다.
 */
class WitchVfxRulesTest {
	@Test
	void wardChargePitchRisesWithEnergy() {
		assertEquals(0.8F, WitchVfxRules.wardChargePitch(0), 0.0001F);
		assertEquals(1.3F, WitchVfxRules.wardChargePitch(100), 0.0001F);
	}

	@Test
	void tarotPitchDropsWhenReversed() {
		assertEquals(1.0F, WitchVfxRules.tarotPitch(false), 0.0001F);
		assertEquals(0.7F, WitchVfxRules.tarotPitch(true), 0.0001F);
	}

	@Test
	void broomTrailUsesThreeTickCadence() {
		assertTrue(WitchVfxRules.shouldSpawnBroomTrail(0));
		assertFalse(WitchVfxRules.shouldSpawnBroomTrail(1));
		assertFalse(WitchVfxRules.shouldSpawnBroomTrail(2));
		assertTrue(WitchVfxRules.shouldSpawnBroomTrail(3));
	}
}
