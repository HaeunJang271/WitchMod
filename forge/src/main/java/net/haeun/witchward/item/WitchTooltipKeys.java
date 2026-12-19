package net.haeun.witchward.item;

/**
 * 아이템 툴팁 번역 키를 만듭니다.
 */
public final class WitchTooltipKeys {
	private static final String PREFIX = "tooltip.witch_ward.";

	private WitchTooltipKeys() {
	}

	/**
	 * 기능 설명 키를 반환합니다.
	 *
	 * @param path 아이템 경로
	 * @return tooltip.witch_ward.&lt;path&gt;
	 */
	public static String effect(String path) {
		return PREFIX + path;
	}

	/**
	 * 사용법 키를 반환합니다.
	 *
	 * @param path 아이템 경로
	 * @return tooltip.witch_ward.&lt;path&gt;.use
	 */
	public static String use(String path) {
		return effect(path) + ".use";
	}

	/**
	 * 주의사항 키를 반환합니다.
	 *
	 * @param path 아이템 경로
	 * @return tooltip.witch_ward.&lt;path&gt;.warn
	 */
	public static String warn(String path) {
		return effect(path) + ".warn";
	}
}
