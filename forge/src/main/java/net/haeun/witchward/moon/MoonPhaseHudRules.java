package net.haeun.witchward.moon;

/**
 * 달 위상 HUD의 표시 여부와 우측 상단 배치를 계산합니다.
 * Minecraft 없이 단위 테스트할 수 있습니다.
 */
public final class MoonPhaseHudRules {
	public static final int MARGIN = 6;
	public static final int PADDING = 4;
	public static final int GAP = 4;
	public static final int DISC_SIZE = MoonPhaseDisc.SIZE;
	public static final int PANEL_HEIGHT = DISC_SIZE + PADDING * 2;
	public static final int EFFECT_SLOT = 26;

	private MoonPhaseHudRules() {
	}

	/**
	 * HUD를 그릴지 결정합니다.
	 *
	 * @param nightWindow 탐험 밤 구간이면 true
	 * @param hasSky 하늘이 있는 차원이면 true
	 * @param hudHidden HUD가 숨겨졌으면 true
	 * @param screenOpen 화면이 열려 있으면 true
	 * @return 그려야 하면 true
	 */
	public static boolean shouldShow(boolean nightWindow, boolean hasSky, boolean hudHidden, boolean screenOpen) {
		return nightWindow && hasSky && !hudHidden && !screenOpen;
	}

	/**
	 * 이름 글자 폭으로 패널 너비를 계산합니다.
	 *
	 * @param textWidth 위상 이름 폭
	 * @return 패널 너비
	 */
	public static int panelWidth(int textWidth) {
		return PADDING * 2 + DISC_SIZE + GAP + Math.max(0, textWidth);
	}

	/**
	 * 화면 오른쪽에서 패널 왼쪽 좌표를 계산합니다.
	 *
	 * @param screenWidth 화면 너비
	 * @param panelWidth 패널 너비
	 * @return 패널 왼쪽 X
	 */
	public static int panelLeft(int screenWidth, int panelWidth) {
		return Math.max(2, screenWidth - panelWidth - MARGIN);
	}

	/**
	 * 패널 위쪽 좌표를 반환합니다.
	 * 바닐라 포션 효과 아이콘 한 줄 아래에 둡니다.
	 *
	 * @return 패널 위쪽 Y
	 */
	public static int panelTop() {
		return MARGIN + EFFECT_SLOT;
	}

	/**
	 * 달 원반의 왼쪽 좌표를 반환합니다.
	 *
	 * @param panelLeft 패널 왼쪽
	 * @return 원반 왼쪽 X
	 */
	public static int discLeft(int panelLeft) {
		return panelLeft + PADDING;
	}

	/**
	 * 달 원반의 위쪽 좌표를 반환합니다.
	 *
	 * @param panelTop 패널 위쪽
	 * @return 원반 위쪽 Y
	 */
	public static int discTop(int panelTop) {
		return panelTop + PADDING;
	}

	/**
	 * 위상 이름의 왼쪽 좌표를 반환합니다.
	 *
	 * @param panelLeft 패널 왼쪽
	 * @return 이름 왼쪽 X
	 */
	public static int textLeft(int panelLeft) {
		return discLeft(panelLeft) + DISC_SIZE + GAP;
	}

	/**
	 * 위상 이름의 위쪽 좌표를 반환합니다.
	 *
	 * @param panelTop 패널 위쪽
	 * @return 이름 위쪽 Y
	 */
	public static int textTop(int panelTop) {
		return panelTop + (PANEL_HEIGHT - 8) / 2;
	}
}
