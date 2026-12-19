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
}
