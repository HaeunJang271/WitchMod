package net.haeun.witchward.divination;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * {@link RuneType} 전체 룬과 번역 키를 검증합니다.
 */
class RuneTypeTest {
	@Test
	void elderFutharkHasTwentyFourRunes() {
		assertEquals(24, RuneType.values().length);
		assertEquals("ᚠ", RuneType.FEHU.symbol());
		assertEquals("ᛟ", RuneType.OTHALA.symbol());
		assertEquals("rune.witch_ward.ansuz", RuneType.ANSUZ.nameKey());
		assertEquals("rune.witch_ward.eihwaz.fortune", RuneType.EIHWAZ.fortuneKey());
		assertEquals("rune.witch_ward.eihwaz.reading", RuneType.EIHWAZ.readingKey());
		assertTrue(RuneType.ANSUZ.revealsAnomaly());
		assertFalse(RuneType.ALGIZ.revealsAnomaly());
		assertFalse(RuneType.ALGIZ.symbol().isBlank());
	}
}
