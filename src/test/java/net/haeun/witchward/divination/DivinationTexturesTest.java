package net.haeun.witchward.divination;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * {@link DivinationTextures} 경로 규칙을 검증합니다.
 */
class DivinationTexturesTest {
	@Test
	void runeTextureUsesRuneId() {
		assertEquals("witch_ward:textures/gui/rune/fehu.png", DivinationTextures.rune("fehu").toString());
	}

	@Test
	void wheelUsesExportedTarotFileName() {
		assertEquals("witch_ward:textures/gui/tarot/wheel_of_fortune.png", DivinationTextures.tarot("wheel").toString());
		assertEquals("witch_ward:textures/gui/tarot/fool.png", DivinationTextures.tarot("fool").toString());
	}
}
