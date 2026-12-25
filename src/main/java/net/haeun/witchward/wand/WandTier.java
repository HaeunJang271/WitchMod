package net.haeun.witchward.wand;

/**
 * 원소 지팡이 등급별 피해와 쿨다운 배율입니다.
 */
public enum WandTier {
	BASIC("elemental_wand", 1.0F, 1.0F),
	GREATER("greater_elemental_wand", 1.4F, 0.7F);

	private final String itemPath;
	private final float damageScale;
	private final float cooldownScale;

	WandTier(String itemPath, float damageScale, float cooldownScale) {
		this.itemPath = itemPath;
		this.damageScale = damageScale;
		this.cooldownScale = cooldownScale;
	}

	/**
	 * 아이템 경로를 반환합니다.
	 *
	 * @return 아이템 경로
	 */
	public String itemPath() {
		return itemPath;
	}

	/**
	 * 등급 배율을 적용한 피해를 반환합니다.
	 *
	 * @param base 기본 피해
	 * @return 보정 피해
	 */
	public float damage(float base) {
		return base * damageScale;
	}

	/**
	 * 등급 배율을 적용한 쿨다운을 반환합니다.
	 *
	 * @param ticks 기본 틱
	 * @return 보정 틱, 최소 1
	 */
	public int cooldown(int ticks) {
		return Math.max(1, Math.round(ticks * cooldownScale));
	}
}
