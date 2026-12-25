package net.haeun.witchward.guide;

import net.haeun.witchward.moon.MoonPhaseHudRules;

/**
 * 가이드 HUD의 크기와 위치를 계산합니다.
 * Minecraft 없이 단위 테스트할 수 있습니다.
 */
public final class GuideHudLayout {
	public static final int MARGIN = MoonPhaseHudRules.MARGIN;
	public static final int PADDING = 6;
	public static final int LINE_HEIGHT = 10;
	public static final int ROW_GAP = 2;
	public static final int SECTION_GAP = 4;
	public static final int DIVIDER_HEIGHT = 6;
	public static final int CHECKBOX_SIZE = 7;
	public static final int CHECKBOX_INDENT = CHECKBOX_SIZE + 4;
	public static final int HEADER_GAP = 8;
	public static final int MIN_WIDTH = 90;
	public static final int MAX_WIDTH = 144;
	/** 효과 아이콘 두 줄과 달 위상 패널 아래입니다. */
	public static final int MIN_TOP = MoonPhaseHudRules.panelTop() + MoonPhaseHudRules.PANEL_HEIGHT + 4;
	private static final int BOTTOM_SPACE = 24;
	private static final int SIDEBAR_LINE = 9;

	private GuideHudLayout() {
	}

	/**
	 * HUD를 그릴지 결정합니다.
	 *
	 * @param mode 표시 방식
	 * @param synced 서버에서 진행 상태를 받았으면 true
	 * @param hudHidden F1로 HUD를 껐으면 true
	 * @param debugOpen F3 화면이 열려 있으면 true
	 * @param screenOpen 다른 화면이 열려 있으면 true
	 * @return 그려야 하면 true
	 */
	public static boolean shouldShow(GuideHudMode mode, boolean synced, boolean hudHidden, boolean debugOpen, boolean screenOpen) {
		return mode.isVisible() && synced && !hudHidden && !debugOpen && !screenOpen;
	}

	/**
	 * 글자가 쓸 수 있는 최대 폭을 계산합니다. 화면이 좁으면 함께 줄어듭니다.
	 *
	 * @param screenWidth 화면 너비
	 * @return 글자 최대 폭
	 */
	public static int maxTextWidth(int screenWidth) {
		return Math.max(MIN_WIDTH, Math.min(MAX_WIDTH, screenWidth * 2 / 5)) - PADDING * 2;
	}

	/**
	 * 내용 폭으로 패널 너비를 계산합니다.
	 *
	 * @param contentWidth 가장 긴 줄의 폭
	 * @param minimum 최소 너비
	 * @return 패널 너비
	 */
	public static int panelWidth(int contentWidth, int minimum) {
		return Math.max(minimum, contentWidth + PADDING * 2);
	}

	/**
	 * 패널 왼쪽 좌표를 계산합니다.
	 *
	 * @param screenWidth 화면 너비
	 * @param panelWidth 패널 너비
	 * @return 왼쪽 X
	 */
	public static int panelLeft(int screenWidth, int panelWidth) {
		return Math.max(2, screenWidth - panelWidth - MARGIN);
	}

	/**
	 * 패널 위쪽 좌표를 계산합니다. 기본은 화면 가운데이고, 점수판이 있으면 그 아래나 위로 비켜납니다.
	 *
	 * @param screenHeight 화면 높이
	 * @param panelHeight 패널 높이
	 * @param sidebarLines 오른쪽 점수판의 줄 수. 없으면 0
	 * @return 위쪽 Y
	 */
	public static int panelTop(int screenHeight, int panelHeight, int sidebarLines) {
		int lowest = screenHeight - panelHeight - BOTTOM_SPACE;
		int top = (screenHeight - panelHeight) / 2;
		if (sidebarLines > 0) {
			int below = sidebarBottom(screenHeight, sidebarLines) + SECTION_GAP;
			int above = sidebarTop(screenHeight, sidebarLines) - SECTION_GAP - panelHeight;
			top = below > lowest && above >= MIN_TOP ? above : below;
		}
		return Math.max(MIN_TOP, Math.min(top, lowest));
	}

	/**
	 * 바닐라 점수판의 아래쪽 좌표를 계산합니다.
	 *
	 * @param screenHeight 화면 높이
	 * @param lines 줄 수
	 * @return 아래쪽 Y
	 */
	public static int sidebarBottom(int screenHeight, int lines) {
		return screenHeight / 2 + lines * SIDEBAR_LINE / 3;
	}

	/**
	 * 바닐라 점수판 제목의 위쪽 좌표를 계산합니다.
	 *
	 * @param screenHeight 화면 높이
	 * @param lines 줄 수
	 * @return 위쪽 Y
	 */
	public static int sidebarTop(int screenHeight, int lines) {
		return sidebarBottom(screenHeight, lines) - lines * SIDEBAR_LINE - SIDEBAR_LINE - 1;
	}
}
