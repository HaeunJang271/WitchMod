package net.haeun.witchward.ritual;

/**
 * 협동 의식에 쓰는 양초 색 그룹입니다.
 */
public enum CandleColor {
	PURPLE,
	BLACK,
	YELLOW,
	ORANGE,
	WHITE,
	LIGHT_BLUE,
	OTHER;

	/**
	 * 블록 경로 이름으로 양초 색을 판별합니다.
	 *
	 * @param path 블록 레지스트리 경로
	 * @return 양초 색, 해당 없으면 OTHER
	 */
	public static CandleColor fromBlockPath(String path) {
		if (path == null) {
			return OTHER;
		}
		String normalized = path.endsWith("_candle_cake")
				? path.substring(0, path.length() - "_cake".length())
				: path;
		return switch (normalized) {
			case "purple_candle" -> PURPLE;
			case "black_candle" -> BLACK;
			case "yellow_candle" -> YELLOW;
			case "orange_candle" -> ORANGE;
			case "white_candle", "candle" -> WHITE;
			case "light_blue_candle" -> LIGHT_BLUE;
			default -> OTHER;
		};
	}
}
