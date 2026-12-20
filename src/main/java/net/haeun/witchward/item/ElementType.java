package net.haeun.witchward.item;

/**
 * 원소 파편의 종류입니다.
 * 이후 룬/점술 단계에서 같은 열거형을 재사용합니다.
 */
public enum ElementType {
	FIRE("fire_shard"),
	WATER("water_shard"),
	AIR("air_shard"),
	EARTH("earth_shard");

	private final String itemPath;

	ElementType(String itemPath) {
		this.itemPath = itemPath;
	}

	/**
	 * 레지스트리 경로를 반환합니다.
	 *
	 * @return 아이템 경로
	 */
	public String itemPath() {
		return itemPath;
	}

	/**
	 * 지팡이 NBT에 저장하는 원소 키를 반환합니다.
	 *
	 * @return fire, water, air, earth
	 */
	public String wandKey() {
		return name().toLowerCase(java.util.Locale.ROOT);
	}

	/**
	 * 지팡이 원소 키를 해석합니다. 없거나 잘못되면 불입니다.
	 *
	 * @param key NBT 값
	 * @return 원소
	 */
	public static ElementType fromWandKey(String key) {
		if (key == null || key.isBlank()) {
			return FIRE;
		}
		for (ElementType type : values()) {
			if (type.wandKey().equals(key)) {
				return type;
			}
		}
		return FIRE;
	}

	/**
	 * 다음 원소로 순환합니다.
	 *
	 * @return 다음 원소
	 */
	public ElementType next() {
		ElementType[] values = values();
		return values[(ordinal() + 1) % values.length];
	}
}
