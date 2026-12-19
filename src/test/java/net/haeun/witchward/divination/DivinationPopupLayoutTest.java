package net.haeun.witchward.divination;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * {@link DivinationPopupLayout}이 카드 아래 해석 칸을 남기는지 검증합니다.
 */
class DivinationPopupLayoutTest {
	@Test
	void tarotPopupKeepsRoomForReadingText() {
		DivinationPopupLayout layout = DivinationPopupLayout.of(true, true, 320, 240);
		assertTrue(layout.textTop() > layout.cardTop() + layout.cardHeight());
		assertTrue(layout.textAreaHeight() >= 48);
		assertTrue(layout.buttonTop() > layout.textTop());
		assertTrue(layout.panelHeight() <= 240);
	}

	@Test
	void runePopupKeepsRoomForReadingText() {
		DivinationPopupLayout layout = DivinationPopupLayout.of(false, false, 427, 240);
		assertTrue(layout.textTop() > layout.cardTop() + layout.cardHeight());
		assertTrue(layout.textAreaHeight() >= 48);
	}
}
