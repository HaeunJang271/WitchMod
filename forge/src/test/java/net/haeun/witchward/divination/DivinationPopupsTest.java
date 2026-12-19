package net.haeun.witchward.divination;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import net.haeun.witchward.network.DivinationPopupPayload;
import net.minecraft.network.chat.Component;

/**
 * {@link DivinationPopups} 팝업 데이터 생성을 검증합니다.
 */
class DivinationPopupsTest {
	@Test
	void runePopupKeepsRuneIdAndFortune() {
		DivinationPopupPayload payload = DivinationPopups.rune(RuneType.FEHU, null);
		assertFalse(payload.tarot());
		assertEquals("fehu", payload.id());
		assertFalse(payload.reversed());
		assertTrue(payload.titleJson().contains("message.witch_ward.rune.drawn"));
		assertTrue(payload.bodyJson().contains("rune.witch_ward.fehu.reading"));
		assertEquals("", payload.omenJson());
	}

	@Test
	void reversedTarotPopupMarksOrientation() {
		DivinationPopupPayload payload = DivinationPopups.tarot(TarotCard.WHEEL, true, Component.literal("omen"));
		assertTrue(payload.tarot());
		assertEquals("wheel", payload.id());
		assertTrue(payload.reversed());
		assertTrue(payload.bodyJson().contains("tarot.witch_ward.wheel.reversed.reading"));
		assertTrue(payload.omenJson().contains("omen"));
	}
}
