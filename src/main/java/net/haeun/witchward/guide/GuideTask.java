package net.haeun.witchward.guide;

/**
 * 가이드 HUD에 표시하는 완료 조건 하나입니다.
 * 순서가 패킷에 쓰이므로 새 조건은 맨 뒤에 추가합니다.
 */
public enum GuideTask {
	COLLECT_SHARDS("collect_shards", 4, false),
	COLLECT_HERBS("collect_herbs", 3, false),
	CRAFT_GRIMOIRE("craft_grimoire", 1, false),
	PLACE_WARD("place_ward", 1, false),
	CHARGE_WARD("charge_ward", 1, false),
	CRAFT_WAND("craft_wand", 1, false),
	ALTAR_RITUAL("altar_ritual", 1, false),
	CIRCLE_RITUAL("circle_ritual", 1, false),
	CLEAR_ANOMALY("clear_anomaly", 1, false),
	GET_ECLIPSE_CORE("get_eclipse_core", 1, false),
	CRAFT_ECLIPSE_SCYTHE("craft_eclipse_scythe", 1, false),
	SLAY_MATRIARCH("slay_matriarch", 1, false),
	SLAY_MONARCH("slay_monarch", 1, false),
	SLAY_PHARAOH("slay_pharaoh", 1, false),
	/** 전리품 종류마다 비트 하나를 씁니다. */
	COLLECT_TROPHIES("collect_trophies", 3, true),
	PREPARE_CORE("prepare_core", 1, false),
	CRAFT_ASTRAL_SCYTHE("craft_astral_scythe", 1, false);

	private final String id;
	private final int required;
	private final boolean mask;

	GuideTask(String id, int required, boolean mask) {
		this.id = id;
		this.required = required;
		this.mask = mask;
	}

	/** @return 저장과 번역에 쓰는 ID */
	public String id() {
		return id;
	}

	/** @return 완료에 필요한 수 */
	public int required() {
		return required;
	}

	/** @return 문구의 번역 키 */
	public String translationKey() {
		return "guide.witch_ward.task." + id;
	}

	/**
	 * 저장된 값을 화면에 보일 개수로 바꿉니다.
	 *
	 * @param value 저장된 값
	 * @return 0부터 필요한 수까지의 개수
	 */
	public int count(int value) {
		int count = mask ? Integer.bitCount(value & maskLimit()) : value;
		return Math.max(0, Math.min(required, count));
	}

	/**
	 * 이전 값과 새 값을 합칩니다. 진행은 줄어들지 않습니다.
	 *
	 * @param before 이전 값
	 * @param value 새 값
	 * @return 합친 값
	 */
	public int merge(int before, int value) {
		if (mask) {
			return (before | value) & maskLimit();
		}
		return Math.max(before, Math.max(0, Math.min(required, value)));
	}

	private int maskLimit() {
		return (1 << required) - 1;
	}
}
