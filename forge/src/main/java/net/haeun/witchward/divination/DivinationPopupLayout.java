package net.haeun.witchward.divination;

/**
 * 점술 팝업에서 카드와 해석 글이 들어갈 자리를 계산합니다.
 */
public record DivinationPopupLayout(
		int panelWidth,
		int panelHeight,
		int cardWidth,
		int cardHeight,
		int cardTop,
		int textTop,
		int textBottom,
		int buttonTop
) {
	private static final int MARGIN = 8;
	private static final int CARD_PAD = 10;
	private static final int BUTTON_AREA = 30;
	private static final int MIN_TEXT_AREA = 64;

	/**
	 * 화면 크기에 맞춰 팝업 배치를 만듭니다.
	 *
	 * @param tarot 타로이면 true
	 * @param hasOmen 이변 예보가 있으면 true
	 * @param screenWidth 화면 너비
	 * @param screenHeight 화면 높이
	 * @return 팝업 배치
	 */
	public static DivinationPopupLayout of(boolean tarot, boolean hasOmen, int screenWidth, int screenHeight) {
		int panelWidth = Math.min(Math.max(180, screenWidth - MARGIN * 2), tarot ? 252 : 228);
		int maxPanelHeight = Math.max(160, screenHeight - MARGIN * 2);
		int textArea = hasOmen ? 96 : MIN_TEXT_AREA + 16;
		int maxCardHeight = Math.max(40, maxPanelHeight - CARD_PAD - textArea - BUTTON_AREA);
		int preferredCardHeight = tarot ? 128 : 64;
		int cardHeight = Math.min(preferredCardHeight, maxCardHeight);
		int cardWidth = tarot
				? Math.max(32, DivinationTextures.TAROT_WIDTH * cardHeight / DivinationTextures.TAROT_HEIGHT)
				: cardHeight;
		int panelHeight = Math.min(maxPanelHeight, CARD_PAD + cardHeight + textArea + BUTTON_AREA);
		int textTop = CARD_PAD + cardHeight + 6;
		int buttonTop = panelHeight - 26;
		int textBottom = buttonTop - 4;
		return new DivinationPopupLayout(
				panelWidth,
				panelHeight,
				cardWidth,
				cardHeight,
				CARD_PAD,
				textTop,
				textBottom,
				buttonTop
		);
	}

	/**
	 * 해석 글이 들어갈 수 있는 높이를 반환합니다.
	 *
	 * @return 픽셀 높이
	 */
	public int textAreaHeight() {
		return Math.max(0, textBottom - textTop);
	}
}
