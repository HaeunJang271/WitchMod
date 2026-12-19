package net.haeun.witchward.ritual;

/**
 * 마법진 네 귀퉁이 양초 색을 집계합니다.
 */
public final class CandleTally {
	private int purple;
	private int black;
	private int yellow;
	private int orange;
	private int white;
	private int lightBlue;

	/**
	 * 양초 색 하나를 더합니다.
	 *
	 * @param color 양초 색
	 */
	public void add(CandleColor color) {
		if (color == null) {
			return;
		}
		switch (color) {
			case PURPLE -> purple++;
			case BLACK -> black++;
			case YELLOW -> yellow++;
			case ORANGE -> orange++;
			case WHITE -> white++;
			case LIGHT_BLUE -> lightBlue++;
			default -> {
			}
		}
	}

	/**
	 * 보라 양초 수를 반환합니다.
	 *
	 * @return 개수
	 */
	public int purple() {
		return purple;
	}

	/**
	 * 검정 양초 수를 반환합니다.
	 *
	 * @return 개수
	 */
	public int black() {
		return black;
	}

	/**
	 * 노랑 양초 수를 반환합니다.
	 *
	 * @return 개수
	 */
	public int yellow() {
		return yellow;
	}

	/**
	 * 주황 양초 수를 반환합니다.
	 *
	 * @return 개수
	 */
	public int orange() {
		return orange;
	}

	/**
	 * 흰색 양초 수를 반환합니다.
	 *
	 * @return 개수
	 */
	public int white() {
		return white;
	}

	/**
	 * 하늘색 양초 수를 반환합니다.
	 *
	 * @return 개수
	 */
	public int lightBlue() {
		return lightBlue;
	}

	/**
	 * 이변 진정 양초 조합인지 확인합니다.
	 *
	 * @return 보라/검정 2개 이상이면 true
	 */
	public boolean matchesCalm() {
		return ChalkCircleRules.matchesCalmCandles(purple, black);
	}

	/**
	 * 결계 충전 양초 조합인지 확인합니다.
	 *
	 * @return 노랑/주황 2개 이상이면 true
	 */
	public boolean matchesWard() {
		return ChalkCircleRules.matchesWardCandles(yellow, orange);
	}

	/**
	 * 파편 지급 양초 조합인지 확인합니다.
	 *
	 * @return 흰색/하늘 2개 이상이면 true
	 */
	public boolean matchesGift() {
		return ChalkCircleRules.matchesGiftCandles(white, lightBlue);
	}

	/**
	 * 하나 이상의 의식 효과가 켜지는지 확인합니다.
	 *
	 * @return 매칭되면 true
	 */
	public boolean hasAnyEffect() {
		return matchesCalm() || matchesWard() || matchesGift();
	}
}
