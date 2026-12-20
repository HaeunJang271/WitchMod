package net.haeun.witchward.item;

/**
 * 일식의 낫 능력치와 균열 참격 판정입니다.
 */
public final class EclipseScytheRules {
	/** 네더라이트 재질 공격력 4와 더해 속성 보정 9가 되고, 툴팁에는 기본 공격력 1을 포함한 +10이 표시됩니다. */
	public static final int ATTACK_DAMAGE_BONUS = 5;
	public static final float ATTACK_SPEED = -2.2F;
	public static final float WITHER_CHANCE = 0.2F;
	public static final int WITHER_TICKS = 60;
	public static final int COOLDOWN_TICKS = 120;
	public static final double SLASH_RANGE = 6.0D;
	public static final float SLASH_DAMAGE = 8.0F;
	public static final double SLASH_HALF_ANGLE_COS = Math.cos(Math.toRadians(45.0D));
	public static final double SLASH_HEIGHT = 3.0D;
	public static final double KNOCKBACK = 0.8D;

	private EclipseScytheRules() {
	}

	/**
	 * 적중 시 위더 효과가 발동하는지 확인합니다.
	 *
	 * @param roll 0 이상 1 미만의 난수
	 * @return 20% 확률 안이면 true
	 */
	public static boolean appliesWither(float roll) {
		return roll < WITHER_CHANCE;
	}

	/**
	 * 대상이 전방 6블록 부채꼴 안에 있는지 확인합니다.
	 *
	 * @param dx 사용자에서 대상까지의 X 차이
	 * @param dy 사용자에서 대상까지의 Y 차이
	 * @param dz 사용자에서 대상까지의 Z 차이
	 * @param lookX 바라보는 방향 X
	 * @param lookZ 바라보는 방향 Z
	 * @return 부채꼴 안이면 true
	 */
	public static boolean insideSlash(double dx, double dy, double dz, double lookX, double lookZ) {
		if (Math.abs(dy) > SLASH_HEIGHT) {
			return false;
		}
		double horizontal = Math.sqrt(dx * dx + dz * dz);
		if (horizontal > SLASH_RANGE) {
			return false;
		}
		if (horizontal < 0.001D) {
			return true;
		}
		double lookLength = Math.sqrt(lookX * lookX + lookZ * lookZ);
		if (lookLength < 0.001D) {
			return false;
		}
		double dot = (dx * lookX + dz * lookZ) / (horizontal * lookLength);
		return dot >= SLASH_HALF_ANGLE_COS;
	}
}
