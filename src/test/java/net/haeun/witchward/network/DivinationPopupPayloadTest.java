package net.haeun.witchward.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import net.minecraft.text.Text;

/**
 * {@link DivinationPopupPayload} JSON 변환을 검증합니다.
 */
class DivinationPopupPayloadTest {
	@Test
	void nullTextBecomesEmptyJson() {
		assertEquals("", DivinationPopupPayload.toJson(null));
	}

	@Test
	void textRoundTripsThroughJson() {
		String json = DivinationPopupPayload.toJson(Text.literal("룬"));
		assertTrue(json.contains("룬"));
		assertEquals("룬", Text.Serializer.fromJson(json).getString());
	}
}
