package net.haeun.witchward.ritual;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * {@link ChalkCircleRules}와 양초 집계를 검증합니다.
 */
class ChalkCircleRulesTest {
	@Test
	void ritualTimingAndPlayerGatesMatchSpec() {
		assertEquals(200, ChalkCircleRules.DURATION_TICKS);
		assertEquals(8, ChalkCircleRules.PLAYER_RADIUS);
		assertTrue(ChalkCircleRules.hasEnoughPlayers(1));
		assertFalse(ChalkCircleRules.hasEnoughPlayers(0));
		assertTrue(ChalkCircleRules.hasCoopBonus(2));
		assertFalse(ChalkCircleRules.hasCoopBonus(1));
		assertEquals(5, ChalkCircleRules.SYNERGY_RADIUS);
		assertEquals(2400, ChalkCircleRules.buffTicks(ChalkCircleRules.REGEN_TICKS, true));
		assertEquals(1200, ChalkCircleRules.buffTicks(ChalkCircleRules.REGEN_TICKS, false));
		assertEquals(1, ChalkCircleRules.bonusShardCount(false));
		assertEquals(2, ChalkCircleRules.bonusShardCount(true));
		assertTrue(ChalkCircleRules.shouldRingBell(20));
		assertFalse(ChalkCircleRules.shouldRingBell(19));
		assertTrue(ChalkCircleRules.isComplete(200));
		assertFalse(ChalkCircleRules.isComplete(199));
	}

	@Test
	void candleGroupsNeedTwoMatchingColors() {
		assertTrue(ChalkCircleRules.matchesCalmCandles(1, 1));
		assertFalse(ChalkCircleRules.matchesCalmCandles(1, 0));
		assertTrue(ChalkCircleRules.matchesWardCandles(2, 0));
		assertTrue(ChalkCircleRules.matchesGiftCandles(1, 1));
		assertEquals(CandleColor.PURPLE, CandleColor.fromBlockPath("purple_candle"));
		assertEquals(CandleColor.WHITE, CandleColor.fromBlockPath("candle"));
		assertEquals(CandleColor.BLACK, CandleColor.fromBlockPath("black_candle_cake"));
		assertEquals(CandleColor.LIGHT_BLUE, CandleColor.fromBlockPath("light_blue_candle"));
	}

	@Test
	void tallyAppliesEachMatchingColorGroup() {
		CandleTally tally = new CandleTally();
		tally.add(CandleColor.PURPLE);
		tally.add(CandleColor.BLACK);
		tally.add(CandleColor.YELLOW);
		tally.add(CandleColor.ORANGE);
		assertTrue(tally.matchesCalm());
		assertTrue(tally.matchesWard());
		assertFalse(tally.matchesGift());
		assertTrue(tally.hasAnyEffect());
	}

	@Test
	void flatChalkStillHoldsCandles() {
		assertEquals(0, ChalkCircleRules.COLLISION_HEIGHT);
		assertTrue(ChalkCircleRules.supportsCandleOnTop(ChalkCircleRules.COLLISION_HEIGHT));
		assertTrue(ChalkCircleRules.isCandlePath("candle"));
		assertTrue(ChalkCircleRules.isCandlePath("purple_candle"));
		assertFalse(ChalkCircleRules.isCandlePath("torch"));
		assertTrue(ChalkCircleRules.canPlaceCandleOnCircle(true, true));
		assertFalse(ChalkCircleRules.canPlaceCandleOnCircle(false, true));
		assertTrue(ChalkCircleRules.canLightCandleOnCircle(true, false, true));
		assertFalse(ChalkCircleRules.canLightCandleOnCircle(true, true, true));
	}

	@Test
	void photoLayoutUsesCornerCirclesAndSideCandles() {
		assertEquals(4, ChalkCircleRules.CORNER_OFFSETS.length);
		assertEquals(4, ChalkCircleRules.SIDE_OFFSETS.length);
		assertTrue(ChalkCircleRules.matchesPhotoLayout(4, 4));
		assertFalse(ChalkCircleRules.matchesPhotoLayout(4, 3));
		assertFalse(ChalkCircleRules.matchesPhotoLayout(3, 4));
	}
}
