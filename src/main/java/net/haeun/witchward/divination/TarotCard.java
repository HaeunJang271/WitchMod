package net.haeun.witchward.divination;

/**
 * 타로 덱의 전체 78장입니다. 메이저 22장과 마이너 56장을 포함합니다.
 */
public enum TarotCard {
	FOOL("fool", TarotSuit.MAJOR, TarotBlessing.SPEED, TarotRisk.NAUSEA, false),
	MAGICIAN("magician", TarotSuit.MAJOR, TarotBlessing.STRENGTH, TarotRisk.SLOWNESS, false),
	HIGH_PRIESTESS("high_priestess", TarotSuit.MAJOR, TarotBlessing.NIGHT_VISION, TarotRisk.DARKNESS, false),
	EMPRESS("empress", TarotSuit.MAJOR, TarotBlessing.REGENERATION, TarotRisk.HUNGER, false),
	EMPEROR("emperor", TarotSuit.MAJOR, TarotBlessing.RESISTANCE, TarotRisk.WEAKNESS, false),
	HIEROPHANT("hierophant", TarotSuit.MAJOR, TarotBlessing.HERO, TarotRisk.UNLUCK, false),
	LOVERS("lovers", TarotSuit.MAJOR, TarotBlessing.LUCK, TarotRisk.NAUSEA, false),
	CHARIOT("chariot", TarotSuit.MAJOR, TarotBlessing.SPEED, TarotRisk.SLOWNESS, false),
	STRENGTH("strength", TarotSuit.MAJOR, TarotBlessing.STRENGTH, TarotRisk.WEAKNESS, false),
	HERMIT("hermit", TarotSuit.MAJOR, TarotBlessing.NIGHT_VISION, TarotRisk.DARKNESS, false),
	WHEEL("wheel", TarotSuit.MAJOR, TarotBlessing.LUCK, TarotRisk.UNLUCK, false),
	JUSTICE("justice", TarotSuit.MAJOR, TarotBlessing.RESISTANCE, TarotRisk.MINING_FATIGUE, false),
	HANGED_MAN("hanged_man", TarotSuit.MAJOR, TarotBlessing.SLOW_FALLING, TarotRisk.SLOWNESS, false),
	DEATH("death", TarotSuit.MAJOR, TarotBlessing.REGENERATION, TarotRisk.DARKNESS, false),
	TEMPERANCE("temperance", TarotSuit.MAJOR, TarotBlessing.ABSORPTION, TarotRisk.NAUSEA, false),
	DEVIL("devil", TarotSuit.MAJOR, TarotBlessing.FIRE_RESISTANCE, TarotRisk.WEAKNESS, false),
	TOWER("tower", TarotSuit.MAJOR, TarotBlessing.REGENERATION, TarotRisk.DARKNESS, true),
	STAR("star", TarotSuit.MAJOR, TarotBlessing.LUCK, TarotRisk.SLOWNESS, false),
	MOON("moon", TarotSuit.MAJOR, TarotBlessing.NIGHT_VISION, TarotRisk.DARKNESS, true),
	SUN("sun", TarotSuit.MAJOR, TarotBlessing.HEALTH_BOOST, TarotRisk.HUNGER, false),
	JUDGEMENT("judgement", TarotSuit.MAJOR, TarotBlessing.HERO, TarotRisk.UNLUCK, false),
	WORLD("world", TarotSuit.MAJOR, TarotBlessing.HERO, TarotRisk.NAUSEA, false),
	WANDS_ACE("wands_ace", TarotSuit.WANDS, TarotBlessing.HASTE, TarotRisk.SLOWNESS, false),
	WANDS_TWO("wands_two", TarotSuit.WANDS, TarotBlessing.HASTE, TarotRisk.SLOWNESS, false),
	WANDS_THREE("wands_three", TarotSuit.WANDS, TarotBlessing.HASTE, TarotRisk.SLOWNESS, false),
	WANDS_FOUR("wands_four", TarotSuit.WANDS, TarotBlessing.HASTE, TarotRisk.SLOWNESS, false),
	WANDS_FIVE("wands_five", TarotSuit.WANDS, TarotBlessing.HASTE, TarotRisk.SLOWNESS, false),
	WANDS_SIX("wands_six", TarotSuit.WANDS, TarotBlessing.HASTE, TarotRisk.SLOWNESS, false),
	WANDS_SEVEN("wands_seven", TarotSuit.WANDS, TarotBlessing.HASTE, TarotRisk.SLOWNESS, false),
	WANDS_EIGHT("wands_eight", TarotSuit.WANDS, TarotBlessing.HASTE, TarotRisk.SLOWNESS, false),
	WANDS_NINE("wands_nine", TarotSuit.WANDS, TarotBlessing.HASTE, TarotRisk.SLOWNESS, false),
	WANDS_TEN("wands_ten", TarotSuit.WANDS, TarotBlessing.HASTE, TarotRisk.SLOWNESS, false),
	WANDS_PAGE("wands_page", TarotSuit.WANDS, TarotBlessing.HASTE, TarotRisk.SLOWNESS, false),
	WANDS_KNIGHT("wands_knight", TarotSuit.WANDS, TarotBlessing.HASTE, TarotRisk.SLOWNESS, false),
	WANDS_QUEEN("wands_queen", TarotSuit.WANDS, TarotBlessing.HASTE, TarotRisk.SLOWNESS, false),
	WANDS_KING("wands_king", TarotSuit.WANDS, TarotBlessing.HASTE, TarotRisk.SLOWNESS, false),
	CUPS_ACE("cups_ace", TarotSuit.CUPS, TarotBlessing.REGENERATION, TarotRisk.NAUSEA, false),
	CUPS_TWO("cups_two", TarotSuit.CUPS, TarotBlessing.REGENERATION, TarotRisk.NAUSEA, false),
	CUPS_THREE("cups_three", TarotSuit.CUPS, TarotBlessing.REGENERATION, TarotRisk.NAUSEA, false),
	CUPS_FOUR("cups_four", TarotSuit.CUPS, TarotBlessing.REGENERATION, TarotRisk.NAUSEA, false),
	CUPS_FIVE("cups_five", TarotSuit.CUPS, TarotBlessing.REGENERATION, TarotRisk.NAUSEA, false),
	CUPS_SIX("cups_six", TarotSuit.CUPS, TarotBlessing.REGENERATION, TarotRisk.NAUSEA, false),
	CUPS_SEVEN("cups_seven", TarotSuit.CUPS, TarotBlessing.REGENERATION, TarotRisk.NAUSEA, false),
	CUPS_EIGHT("cups_eight", TarotSuit.CUPS, TarotBlessing.REGENERATION, TarotRisk.NAUSEA, false),
	CUPS_NINE("cups_nine", TarotSuit.CUPS, TarotBlessing.REGENERATION, TarotRisk.NAUSEA, false),
	CUPS_TEN("cups_ten", TarotSuit.CUPS, TarotBlessing.REGENERATION, TarotRisk.NAUSEA, false),
	CUPS_PAGE("cups_page", TarotSuit.CUPS, TarotBlessing.REGENERATION, TarotRisk.NAUSEA, false),
	CUPS_KNIGHT("cups_knight", TarotSuit.CUPS, TarotBlessing.REGENERATION, TarotRisk.NAUSEA, false),
	CUPS_QUEEN("cups_queen", TarotSuit.CUPS, TarotBlessing.REGENERATION, TarotRisk.NAUSEA, false),
	CUPS_KING("cups_king", TarotSuit.CUPS, TarotBlessing.REGENERATION, TarotRisk.NAUSEA, false),
	SWORDS_ACE("swords_ace", TarotSuit.SWORDS, TarotBlessing.STRENGTH, TarotRisk.WEAKNESS, false),
	SWORDS_TWO("swords_two", TarotSuit.SWORDS, TarotBlessing.STRENGTH, TarotRisk.WEAKNESS, false),
	SWORDS_THREE("swords_three", TarotSuit.SWORDS, TarotBlessing.STRENGTH, TarotRisk.WEAKNESS, false),
	SWORDS_FOUR("swords_four", TarotSuit.SWORDS, TarotBlessing.STRENGTH, TarotRisk.WEAKNESS, false),
	SWORDS_FIVE("swords_five", TarotSuit.SWORDS, TarotBlessing.STRENGTH, TarotRisk.WEAKNESS, false),
	SWORDS_SIX("swords_six", TarotSuit.SWORDS, TarotBlessing.STRENGTH, TarotRisk.WEAKNESS, false),
	SWORDS_SEVEN("swords_seven", TarotSuit.SWORDS, TarotBlessing.STRENGTH, TarotRisk.WEAKNESS, false),
	SWORDS_EIGHT("swords_eight", TarotSuit.SWORDS, TarotBlessing.STRENGTH, TarotRisk.WEAKNESS, false),
	SWORDS_NINE("swords_nine", TarotSuit.SWORDS, TarotBlessing.STRENGTH, TarotRisk.WEAKNESS, false),
	SWORDS_TEN("swords_ten", TarotSuit.SWORDS, TarotBlessing.STRENGTH, TarotRisk.WEAKNESS, false),
	SWORDS_PAGE("swords_page", TarotSuit.SWORDS, TarotBlessing.STRENGTH, TarotRisk.WEAKNESS, false),
	SWORDS_KNIGHT("swords_knight", TarotSuit.SWORDS, TarotBlessing.STRENGTH, TarotRisk.WEAKNESS, false),
	SWORDS_QUEEN("swords_queen", TarotSuit.SWORDS, TarotBlessing.STRENGTH, TarotRisk.WEAKNESS, false),
	SWORDS_KING("swords_king", TarotSuit.SWORDS, TarotBlessing.STRENGTH, TarotRisk.WEAKNESS, false),
	PENTACLES_ACE("pentacles_ace", TarotSuit.PENTACLES, TarotBlessing.LUCK, TarotRisk.MINING_FATIGUE, false),
	PENTACLES_TWO("pentacles_two", TarotSuit.PENTACLES, TarotBlessing.LUCK, TarotRisk.MINING_FATIGUE, false),
	PENTACLES_THREE("pentacles_three", TarotSuit.PENTACLES, TarotBlessing.LUCK, TarotRisk.MINING_FATIGUE, false),
	PENTACLES_FOUR("pentacles_four", TarotSuit.PENTACLES, TarotBlessing.LUCK, TarotRisk.MINING_FATIGUE, false),
	PENTACLES_FIVE("pentacles_five", TarotSuit.PENTACLES, TarotBlessing.LUCK, TarotRisk.MINING_FATIGUE, false),
	PENTACLES_SIX("pentacles_six", TarotSuit.PENTACLES, TarotBlessing.LUCK, TarotRisk.MINING_FATIGUE, false),
	PENTACLES_SEVEN("pentacles_seven", TarotSuit.PENTACLES, TarotBlessing.LUCK, TarotRisk.MINING_FATIGUE, false),
	PENTACLES_EIGHT("pentacles_eight", TarotSuit.PENTACLES, TarotBlessing.LUCK, TarotRisk.MINING_FATIGUE, false),
	PENTACLES_NINE("pentacles_nine", TarotSuit.PENTACLES, TarotBlessing.LUCK, TarotRisk.MINING_FATIGUE, false),
	PENTACLES_TEN("pentacles_ten", TarotSuit.PENTACLES, TarotBlessing.LUCK, TarotRisk.MINING_FATIGUE, false),
	PENTACLES_PAGE("pentacles_page", TarotSuit.PENTACLES, TarotBlessing.LUCK, TarotRisk.MINING_FATIGUE, false),
	PENTACLES_KNIGHT("pentacles_knight", TarotSuit.PENTACLES, TarotBlessing.LUCK, TarotRisk.MINING_FATIGUE, false),
	PENTACLES_QUEEN("pentacles_queen", TarotSuit.PENTACLES, TarotBlessing.LUCK, TarotRisk.MINING_FATIGUE, false),
	PENTACLES_KING("pentacles_king", TarotSuit.PENTACLES, TarotBlessing.LUCK, TarotRisk.MINING_FATIGUE, false);

	private final String id;
	private final TarotSuit suit;
	private final TarotBlessing blessing;
	private final TarotRisk risk;
	private final boolean omenCard;

	TarotCard(String id, TarotSuit suit, TarotBlessing blessing, TarotRisk risk, boolean omenCard) {
		this.id = id;
		this.suit = suit;
		this.blessing = blessing;
		this.risk = risk;
		this.omenCard = omenCard;
	}

	/**
	 * 번역 키에 쓰는 카드 ID를 반환합니다.
	 *
	 * @return 카드 ID
	 */
	public String id() {
		return id;
	}

	/**
	 * 카드 슈트를 반환합니다.
	 *
	 * @return 슈트
	 */
	public TarotSuit suit() {
		return suit;
	}

	/**
	 * 정방향 축복을 반환합니다.
	 *
	 * @return 축복
	 */
	public TarotBlessing blessing() {
		return blessing;
	}

	/**
	 * 역방향 리스크를 반환합니다.
	 *
	 * @return 리스크
	 */
	public TarotRisk risk() {
		return risk;
	}

	/**
	 * 이변 예보를 함께 보여 주는 카드인지 확인합니다.
	 *
	 * @return 달 또는 탑이면 true
	 */
	public boolean revealsAnomaly() {
		return omenCard;
	}

	/**
	 * 카드 이름 번역 키를 반환합니다.
	 *
	 * @return 번역 키
	 */
	public String nameKey() {
		return "tarot.witch_ward." + id;
	}

	/**
	 * 방향에 맞는 해석 번역 키를 반환합니다.
	 *
	 * @param reversed 역방향이면 true
	 * @return 번역 키
	 */
	public String meaningKey(boolean reversed) {
		return "tarot.witch_ward." + id + (reversed ? ".reversed" : ".upright");
	}

	/**
	 * 팝업에 보여 줄 해석 번역 키를 반환합니다.
	 *
	 * @param reversed 역방향이면 true
	 * @return 번역 키
	 */
	public String readingKey(boolean reversed) {
		return meaningKey(reversed) + ".reading";
	}
}
