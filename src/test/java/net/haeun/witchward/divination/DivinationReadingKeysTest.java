package net.haeun.witchward.divination;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

/**
 * 팝업 해석 키가 한영 번역 파일에 모두 있는지 검증합니다.
 */
class DivinationReadingKeysTest {
	@Test
	void koreanAndEnglishContainEveryReadingKey() throws Exception {
		String ko = Files.readString(Path.of("src/main/resources/assets/witch_ward/lang/ko_kr.json"));
		String en = Files.readString(Path.of("src/main/resources/assets/witch_ward/lang/en_us.json"));
		assertTrue(ko.contains("\"screen.witch_ward.divination.reading\""));
		assertTrue(en.contains("\"screen.witch_ward.divination.reading\""));
		for (RuneType rune : RuneType.values()) {
			assertKey(ko, rune.readingKey());
			assertKey(en, rune.readingKey());
		}
		for (TarotCard card : TarotCard.values()) {
			assertKey(ko, card.readingKey(false));
			assertKey(ko, card.readingKey(true));
			assertKey(en, card.readingKey(false));
			assertKey(en, card.readingKey(true));
		}
	}

	private static void assertKey(String json, String key) {
		assertTrue(json.contains("\"" + key + "\""), "missing translation key: " + key);
	}
}
