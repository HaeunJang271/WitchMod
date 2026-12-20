package net.haeun.witchward.entity;

/**
 * 이변 중간 보스 두 종의 능력치와 기술 주기입니다.
 */
public final class MidBossRules {
	public static final double WRAITH_HEALTH = 90.0D;
	public static final double WRAITH_DAMAGE = 6.0D;
	public static final double WRAITH_SPEED = 0.28D;
	public static final float WRAITH_WIDTH = 0.7F;
	public static final float WRAITH_HEIGHT = 2.0F;
	public static final int WRAITH_FIREBALL_TICKS = 100;
	public static final String WRAITH_ID = "ashen_wraith";

	public static final double GOLEM_HEALTH = 130.0D;
	public static final double GOLEM_ARMOR = 12.0D;
	public static final double GOLEM_DAMAGE = 10.0D;
	public static final double GOLEM_KNOCKBACK_RESISTANCE = 0.9D;
	public static final double GOLEM_SPEED = 0.21D;
	public static final float GOLEM_WIDTH = 1.2F;
	public static final float GOLEM_HEIGHT = 2.5F;
	public static final int GOLEM_SLAM_TICKS = 160;
	public static final double GOLEM_SLAM_RADIUS = 5.0D;
	public static final int GOLEM_SLOWNESS_TICKS = 60;
	public static final String GOLEM_ID = "thorn_golem";

	public static final int WRAITH_WAVE = 2;
	public static final int GOLEM_WAVE = 3;

	private MidBossRules() {
	}

	/**
	 * 해당 주기가 끝났는지 확인합니다.
	 *
	 * @param age 생존 틱
	 * @param interval 주기 틱
	 * @return 주기에 도달했고 0틱이 아니면 true
	 */
	public static boolean isAbilityTick(int age, int interval) {
		return age > 0 && interval > 0 && age % interval == 0;
	}

	/**
	 * 중간 보스 사망 드롭 개수를 정합니다.
	 *
	 * @param extra 두 개를 줄지
	 * @return 1 또는 2
	 */
	public static int shardDropCount(boolean extra) {
		return extra ? 2 : 1;
	}

	/**
	 * 반경 안인지 확인합니다.
	 *
	 * @param squaredDistance 거리 제곱
	 * @param radius 반경
	 * @return 반경 안이면 true
	 */
	public static boolean withinRadius(double squaredDistance, double radius) {
		return squaredDistance <= radius * radius;
	}
}
