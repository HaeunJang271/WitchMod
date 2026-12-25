package net.haeun.witchward.guide;

/**
 * 가이드 HUD의 표시 방식입니다.
 */
public enum GuideHudMode {
	EXPANDED,
	COLLAPSED,
	HIDDEN;

	/**
	 * 단축키를 눌렀을 때의 다음 방식을 반환합니다.
	 *
	 * @return 펼침 → 접힘 → 숨김 → 펼침
	 */
	public GuideHudMode next() {
		return values()[(ordinal() + 1) % values().length];
	}

	/** @return 화면에 보이는 방식이면 true */
	public boolean isVisible() {
		return this != HIDDEN;
	}

	/**
	 * 저장된 이름을 읽습니다.
	 *
	 * @param name 저장된 이름
	 * @return 표시 방식. 알 수 없으면 펼침
	 */
	public static GuideHudMode fromName(String name) {
		for (GuideHudMode mode : values()) {
			if (mode.name().equalsIgnoreCase(name)) {
				return mode;
			}
		}
		return EXPANDED;
	}
}
