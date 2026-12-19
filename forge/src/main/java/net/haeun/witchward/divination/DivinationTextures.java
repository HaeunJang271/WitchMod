package net.haeun.witchward.divination;

import net.haeun.witchward.WitchWardMod;
import net.minecraft.resources.ResourceLocation;

/**
 * 점술 팝업에 쓰는 GUI 텍스처 경로입니다.
 */
public final class DivinationTextures {
	public static final int RUNE_SIZE = 32;
	public static final int TAROT_WIDTH = 180;
	public static final int TAROT_HEIGHT = 308;

	private DivinationTextures() {
	}

	/**
	 * 룬 GUI 텍스처를 반환합니다.
	 *
	 * @param runeId 룬 ID
	 * @return 텍스처 Identifier
	 */
	public static ResourceLocation rune(String runeId) {
		return WitchWardMod.id("textures/gui/rune/" + runeId + ".png");
	}

	/**
	 * 타로 GUI 텍스처를 반환합니다.
	 *
	 * @param cardId 카드 ID
	 * @return 텍스처 Identifier
	 */
	public static ResourceLocation tarot(String cardId) {
		String file = "wheel".equals(cardId) ? "wheel_of_fortune" : cardId;
		return WitchWardMod.id("textures/gui/tarot/" + file + ".png");
	}
}
