package net.haeun.witchward.item;

/**
 * 일식의 낫 능력치, 전용 인챈트 보정, 광역 베기 판정입니다.
 */
public final class EclipseScytheRules {
	/** 네더라이트 재질 공격력 4와 더해 속성 보정 13이 되고, 툴팁에는 기본 공격력 1을 포함한 14가 표시됩니다. */
	public static final int ATTACK_DAMAGE_BONUS = 9;
	public static final float ATTACK_SPEED = -2.0F;
	public static final int MELEE_WITHER_TICKS = 60;
	public static final int MELEE_WITHER_AMPLIFIER = 1;
	public static final int MELEE_DARKNESS_TICKS = 40;

	public static final int SLASH_COOLDOWN_TICKS = 70;
	public static final float SLASH_DAMAGE = 12.0F;
	public static final double SLASH_SPEED = 1.5D;
	public static final double SLASH_RANGE = 18.0D;
	public static final float SLASH_WIDTH = 2.4F;
	public static final int SLASH_PIERCE = 5;
	public static final int SLASH_WITHER_TICKS = 60;

	public static final int SWEEP_COOLDOWN_TICKS = 200;
	public static final float SWEEP_DAMAGE = 10.0F;
	public static final double SWEEP_RADIUS = 5.0D;
	public static final double SWEEP_HEIGHT = 3.0D;
	public static final double SWEEP_KNOCKBACK = 1.6D;
	public static final float SWEEP_HEAL = 2.0F;

	public static final float EDGE_DAMAGE_PER_LEVEL = 1.5F;
	public static final double REACH_RANGE_PER_LEVEL = 4.0D;
	public static final float REACH_WIDTH_PER_LEVEL = 0.8F;
	public static final int REACH_PIERCE_PER_LEVEL = 3;
	public static final float SIPHON_HEAL_PER_LEVEL = 2.0F;
	public static final float SIPHON_COOLDOWN_CUT = 0.15F;

	private EclipseScytheRules() {
	}

	/**
	 * 일식의 예리함으로 늘어난 피해를 계산합니다.
	 *
	 * @param base 기본 피해
	 * @param edgeLevel 일식의 예리함 레벨
	 * @return 보정 피해
	 */
	public static float withEdge(float base, int edgeLevel) {
		return base + EDGE_DAMAGE_PER_LEVEL * Math.max(0, edgeLevel);
	}

	/**
	 * 초승달 확장이 적용된 참격 사거리를 계산합니다.
	 *
	 * @param reachLevel 초승달 확장 레벨
	 * @return 블록 단위 사거리
	 */
	public static double slashRange(int reachLevel) {
		return SLASH_RANGE + REACH_RANGE_PER_LEVEL * Math.max(0, reachLevel);
	}

	/**
	 * 초승달 확장이 적용된 참격 폭을 계산합니다.
	 *
	 * @param reachLevel 초승달 확장 레벨
	 * @return 블록 단위 전체 폭
	 */
	public static float slashWidth(int reachLevel) {
		return SLASH_WIDTH + REACH_WIDTH_PER_LEVEL * Math.max(0, reachLevel);
	}

	/**
	 * 참격이 사라지기 전까지 맞힐 수 있는 대상 수를 계산합니다.
	 *
	 * @param reachLevel 초승달 확장 레벨
	 * @return 최대 대상 수
	 */
	public static int slashPierce(int reachLevel) {
		return SLASH_PIERCE + REACH_PIERCE_PER_LEVEL * Math.max(0, reachLevel);
	}

	/**
	 * 월식 흡수로 처치 시 회복하는 체력을 계산합니다.
	 *
	 * @param siphonLevel 월식 흡수 레벨
	 * @return 회복량
	 */
	public static float siphonHeal(int siphonLevel) {
		return SIPHON_HEAL_PER_LEVEL * Math.max(0, siphonLevel);
	}

	/**
	 * 대상이 광역 베기 범위 안에 있는지 확인합니다.
	 *
	 * @param dx 사용자에서 대상까지의 X 차이
	 * @param dy 사용자에서 대상까지의 Y 차이
	 * @param dz 사용자에서 대상까지의 Z 차이
	 * @return 반경 5블록, 높이 3블록 안이면 true
	 */
	public static boolean insideSweep(double dx, double dy, double dz) {
		return Math.abs(dy) <= SWEEP_HEIGHT && dx * dx + dz * dz <= SWEEP_RADIUS * SWEEP_RADIUS;
	}
}
