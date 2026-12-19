package net.haeun.witchward.brew;

/**
 * 정화 포션의 반경과 효과 수치입니다.
 * Minecraft 없이 단위 테스트할 수 있습니다.
 */
public final class PurifyingPotionRules {
	public static final int RADIUS = 6;
	public static final int REGEN_TICKS = 200;
	public static final int GLOW_TICKS = 300;
	public static final float MAGIC_DAMAGE = 6.0F;

	private PurifyingPotionRules() {
	}

	/**
	 * 적대 대상에게 정화 포션 효과를 줄지 확인합니다.
	 *
	 * @param hostile 적대 몹이면 true
	 * @param anomaly 이변 몹이면 true
	 * @return 둘 중 하나이면 true
	 */
	public static boolean shouldAffectHostile(boolean hostile, boolean anomaly) {
		return hostile || anomaly;
	}
}
