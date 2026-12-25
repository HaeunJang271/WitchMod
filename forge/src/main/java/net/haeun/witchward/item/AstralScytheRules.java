package net.haeun.witchward.item;

/**
 * 성운의 일식 낫이 일식의 낫보다 올라가는 수치입니다.
 */
public final class AstralScytheRules {
	/** 네더라이트 재질 공격력 4와 더해 공격력 보정이 정확히 +20이 됩니다. */
	public static final int ATTACK_DAMAGE_BONUS = 16;
	public static final float ATTACK_SPEED = -2.0F;
	public static final float BOSS_DAMAGE = 1.5F;
	public static final int SLASH_COUNT = 3;
	public static final float SLASH_SPREAD = 14.0F;
	public static final float SLASH_BONUS_DAMAGE = 4.0F;
	public static final double SLASH_BONUS_RANGE = 8.0D;
	public static final int SLASH_BONUS_PIERCE = 3;
	public static final float SWEEP_DAMAGE = 15.0F;

	private AstralScytheRules() {
	}

	/**
	 * 갈래 참격의 좌우 각도를 구합니다.
	 *
	 * @param index 0부터 시작하는 갈래 번호
	 * @return 가운데가 0인 각도
	 */
	public static float slashAngle(int index) {
		return (index - (SLASH_COUNT - 1) / 2.0F) * SLASH_SPREAD;
	}
}
