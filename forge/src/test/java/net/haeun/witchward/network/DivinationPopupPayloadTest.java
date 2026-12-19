package net.haeun.witchward.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import net.minecraft.network.chat.Component;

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
		String json = DivinationPopupPayload.toJson(Component.literal("룬"));
		assertTrue(json.contains("룬"));
		assertEquals("룬", Component.Serializer.fromJson(json).getString());
	}
}
