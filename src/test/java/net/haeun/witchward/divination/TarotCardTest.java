package net.haeun.witchward.divination;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * {@link TarotCard} 전체 장수와 이변 카드를 검증합니다.
 */
class TarotCardTest {
	@Test
	void fullDeckHasSeventyEightCards() {
		assertEquals(78, TarotCard.values().length);
		assertEquals(22, countSuit(TarotSuit.MAJOR));
		assertEquals(14, countSuit(TarotSuit.WANDS));
		assertEquals(14, countSuit(TarotSuit.CUPS));
		assertEquals(14, countSuit(TarotSuit.SWORDS));
		assertEquals(14, countSuit(TarotSuit.PENTACLES));
		assertTrue(TarotCard.MOON.revealsAnomaly());
		assertTrue(TarotCard.TOWER.revealsAnomaly());
		assertFalse(TarotCard.STAR.revealsAnomaly());
		assertEquals("tarot.witch_ward.moon.reversed", TarotCard.MOON.meaningKey(true));
		assertEquals("tarot.witch_ward.moon.reversed.reading", TarotCard.MOON.readingKey(true));
		assertEquals("tarot.witch_ward.world.upright", TarotCard.WORLD.meaningKey(false));
		assertEquals("tarot.witch_ward.wands_ace", TarotCard.WANDS_ACE.nameKey());
	}

	private static int countSuit(TarotSuit suit) {
		int count = 0;
		for (TarotCard card : TarotCard.values()) {
			if (card.suit() == suit) {
				count++;
			}
		}
		return count;
	}
}
