package net.haeun.witchward.divination;

/**
 * 룬 스톤에서 뽑을 수 있는 엘더 푸사르크 24룬입니다.
 */
public enum RuneType {
	FEHU("ᚠ", "fehu", RuneBlessing.LUCK_XP),
	URUZ("ᚢ", "uruz", RuneBlessing.HEALTH_BOOST),
	THURISAZ("ᚦ", "thurisaz", RuneBlessing.STRENGTH),
	ANSUZ("ᚨ", "ansuz", RuneBlessing.NIGHT_VISION_OMEN),
	RAIDO("ᚱ", "raido", RuneBlessing.SPEED),
	KENAZ("ᚲ", "kenaz", RuneBlessing.FIRE_RESISTANCE),
	GEBO("ᚷ", "gebo", RuneBlessing.LUCK),
	WUNJO("ᚹ", "wunjo", RuneBlessing.REGENERATION),
	HAGALAZ("ᚺ", "hagalaz", RuneBlessing.RESISTANCE),
	NAUTHIZ("ᚾ", "nauthiz", RuneBlessing.HASTE),
	ISA("ᛁ", "isa", RuneBlessing.SLOW_FALLING),
	JERA("ᛃ", "jera", RuneBlessing.LUCK),
	EIHWAZ("ᛇ", "eihwaz", RuneBlessing.HASTE_REGEN),
	PERTHRO("ᛈ", "perthro", RuneBlessing.LUCK_XP),
	ALGIZ("ᛉ", "algiz", RuneBlessing.RESISTANCE_ABSORPTION),
	SOWILO("ᛊ", "sowilo", RuneBlessing.FIRE_RESISTANCE),
	TIWAZ("ᛏ", "tiwaz", RuneBlessing.STRENGTH),
	BERKANO("ᛒ", "berkano", RuneBlessing.REGENERATION),
	EHWAZ("ᛖ", "ehwaz", RuneBlessing.SPEED),
	MANNAZ("ᛗ", "mannaz", RuneBlessing.HERO),
	LAGUZ("ᛚ", "laguz", RuneBlessing.WATER_BREATHING),
	INGWAZ("ᛜ", "ingwaz", RuneBlessing.ABSORPTION),
	DAGAZ("ᛞ", "dagaz", RuneBlessing.NIGHT_VISION),
	OTHALA("ᛟ", "othala", RuneBlessing.RESISTANCE);

	private final String symbol;
	private final String id;
	private final RuneBlessing blessing;

	RuneType(String symbol, String id, RuneBlessing blessing) {
		this.symbol = symbol;
		this.id = id;
		this.blessing = blessing;
	}

	/**
	 * 룬 기호를 반환합니다.
	 *
	 * @return 유니코드 기호
	 */
	public String symbol() {
		return symbol;
	}

	/**
	 * 번역 키에 쓰는 룬 ID를 반환합니다.
	 *
	 * @return 룬 ID
	 */
	public String id() {
		return id;
	}

	/**
	 * 룬이 주는 축복을 반환합니다.
	 *
	 * @return 축복
	 */
	public RuneBlessing blessing() {
		return blessing;
	}

	/**
	 * 이 룬이 이변 예보를 함께 보여 주는지 확인합니다.
	 *
	 * @return 안수즈이면 true
	 */
	public boolean revealsAnomaly() {
		return blessing == RuneBlessing.NIGHT_VISION_OMEN;
	}

	/**
	 * 룬 이름 번역 키를 반환합니다.
	 *
	 * @return 번역 키
	 */
	public String nameKey() {
		return "rune.witch_ward." + id;
	}

	/**
	 * 점괘 번역 키를 반환합니다.
	 *
	 * @return 번역 키
	 */
	public String fortuneKey() {
		return "rune.witch_ward." + id + ".fortune";
	}

	/**
	 * 팝업에 보여 줄 해석 번역 키를 반환합니다.
	 *
	 * @return 번역 키
	 */
	public String readingKey() {
		return "rune.witch_ward." + id + ".reading";
	}
}
