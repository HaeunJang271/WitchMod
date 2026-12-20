package net.haeun.witchward.entity;

/**
 * 밤의 균열 수호자 전용 엔티티의 고정 능력치입니다.
 */
public final class EclipseGuardianRules {
	public static final double MAX_HEALTH = 80.0D;
	public static final double ATTACK_DAMAGE = 8.0D;
	public static final double KNOCKBACK_RESISTANCE = 0.6D;
	public static final double MOVEMENT_SPEED = 0.27D;
	public static final float WIDTH = 0.9F;
	public static final float HEIGHT = 2.4F;
	public static final String ENTITY_ID = "eclipse_guardian";

	private EclipseGuardianRules() {
	}

	/**
	 * 요청한 크기가 전용 보스 크기와 같은지 확인합니다.
	 *
	 * @param width 가로 크기
	 * @param height 세로 크기
	 * @return 0.9 x 2.4이면 true
	 */
	public static boolean matchesSize(float width, float height) {
		return Float.compare(width, WIDTH) == 0 && Float.compare(height, HEIGHT) == 0;
	}
}
