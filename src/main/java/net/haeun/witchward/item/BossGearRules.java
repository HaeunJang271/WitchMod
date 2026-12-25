package net.haeun.witchward.item;

/**
 * 바이옴 보스 전리품 장비의 수치와 판정입니다.
 */
public final class BossGearRules {
	/** 네더라이트 재질 공격력 4와 더해 공격력 보정이 +11이 됩니다. */
	public static final int VENOM_DAMAGE_BONUS = 7;
	public static final float VENOM_SPEED = -2.2F;
	public static final int VENOM_POISON_TICKS = 100;
	public static final int VENOM_POISON_AMPLIFIER = 2;
	public static final float VENOM_CRIT_HEAL = 3.0F;
	public static final int VENOM_SLASH_COOLDOWN = 100;
	public static final double VENOM_SLASH_RANGE = 4.5D;
	public static final float VENOM_SLASH_DAMAGE = 10.0F;

	public static final int STAFF_DURABILITY = 640;
	public static final int STAFF_BIND_COOLDOWN = 50;
	public static final double STAFF_BIND_RANGE = 20.0D;
	public static final float STAFF_BIND_DAMAGE = 8.0F;
	public static final int STAFF_BIND_TICKS = 80;
	public static final int STAFF_BURST_COOLDOWN = 200;
	public static final double STAFF_BURST_RADIUS = 6.0D;
	public static final float STAFF_BURST_DAMAGE = 14.0F;
	public static final int STAFF_FREEZE_TICKS = 300;

	public static final float SUN_PIECE_REDUCTION = 0.15F;

	private static final double CONE_COSINE = 0.5D;

	private BossGearRules() {
	}

	/**
	 * 대상이 시선 앞 좌우 60도 부채꼴 안인지 확인합니다.
	 *
	 * @param lookX 시선 X
	 * @param lookZ 시선 Z
	 * @param dx 대상까지 X 차이
	 * @param dz 대상까지 Z 차이
	 * @param range 사거리
	 * @return 부채꼴 안이거나 바로 붙어 있으면 true
	 */
	public static boolean insideCone(double lookX, double lookZ, double dx, double dz, double range) {
		double distance = Math.sqrt(dx * dx + dz * dz);
		if (distance > range) {
			return false;
		}
		double lookLength = Math.sqrt(lookX * lookX + lookZ * lookZ);
		if (distance < 0.5D || lookLength < 1.0E-4D) {
			return true;
		}
		return (lookX * dx + lookZ * dz) / (lookLength * distance) >= CONE_COSINE;
	}

	/**
	 * 태양일식 장비로 줄어든 보스 피해를 구합니다.
	 *
	 * @param amount 원래 피해
	 * @param pieces 착용한 부위 수
	 * @param boss 보스가 준 피해인지
	 * @return 부위마다 15% 줄인 피해
	 */
	public static float bossDamageTaken(float amount, int pieces, boolean boss) {
		return boss ? amount * (1.0F - SUN_PIECE_REDUCTION * pieces) : amount;
	}
}
