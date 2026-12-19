package net.haeun.witchward.familiar;

/**
 * 사역마 반경, 재소환, 탐지 규칙입니다. Minecraft 없이 단위 테스트할 수 있습니다.
 */
public final class FamiliarRules {
	public static final double CAT_RADIUS = 16.0D;
	public static final double OWL_RADIUS = 24.0D;
	public static final double OWL_FULL_MOON_RADIUS = 36.0D;
	public static final int EFFECT_TICKS = 40;
	public static final int NIGHT_VISION_TICKS = 300;
	public static final int NIGHT_VISION_REFRESH = 220;
	public static final int DETECT_INTERVAL = 10;
	public static final int APPROACH_INTERVAL = 10;
	public static final String KIND_KEY = "FamiliarKind";
	public static final float CREEPER_FLEE_DISTANCE = 6.0F;
	public static final double OWL_SHOULDER_RATIO = 0.75D;
	public static final double OWL_FOLLOW_SPEED = 1.05D;
	public static final double OWL_TELEPORT_DISTANCE = 12.0D;
	public static final double OWL_SIDE_OFFSET = 0.85D;

	private FamiliarRules() {
	}

	/**
	 * 부엉이 재료 탐지 반경을 반환합니다.
	 *
	 * @param fullMoonNight 보름달 밤이면 true
	 * @return 기본 24, 보름달 밤이면 36
	 */
	public static double owlDetectRadius(boolean fullMoonNight) {
		return fullMoonNight ? OWL_FULL_MOON_RADIUS : OWL_RADIUS;
	}

	/**
	 * 쓰러진 사역마를 다시 부를 때 달빛 이슬이 필요한지 확인합니다.
	 *
	 * @param dead 사역마가 쓰러졌으면 true
	 * @return 재소환에 이슬이 필요하면 true
	 */
	public static boolean needsMoonDew(boolean dead) {
		return dead;
	}

	/**
	 * 주인과 사역마가 패시브 반경 안에 있는지 확인합니다.
	 *
	 * @param distanceSquared 거리의 제곱
	 * @param radius 반경
	 * @return 반경 안이면 true
	 */
	public static boolean withinRadius(double distanceSquared, double radius) {
		return distanceSquared <= radius * radius;
	}

	/**
	 * 이변 중에만 고양이 약화 효과가 켜지는지 확인합니다.
	 *
	 * @param anomalyActive 이변이 진행 중이면 true
	 * @param cat 고양이 사역마면 true
	 * @return 약화와 발광을 걸면 true
	 */
	public static boolean catAnomalyAura(boolean anomalyActive, boolean cat) {
		return anomalyActive && cat;
	}

	/**
	 * 크리퍼가 이 사역마를 피하는지 확인합니다.
	 *
	 * @param cat 고양이 사역마면 true
	 * @return 검은 고양이만 true
	 */
	public static boolean scaresCreepers(boolean cat) {
		return cat;
	}

	/**
	 * 밤에만 부엉이 야간투시가 켜지는지 확인합니다.
	 *
	 * @param night 밤이면 true
	 * @param owl 부엉이 사역마면 true
	 * @return 야간투시를 주면 true
	 */
	public static boolean owlNightVision(boolean night, boolean owl) {
		return night && owl;
	}

	/**
	 * 탐지 대상 아이템인지 확인합니다.
	 *
	 * @param itemId 아이템 경로. witch_ward:night_herb 형식이어도 됩니다.
	 * @return 밤의 허브나 달빛 이슬이면 true
	 */
	public static boolean isDetectedIngredient(String itemId) {
		if (itemId == null) {
			return false;
		}
		return itemId.endsWith("night_herb") || itemId.endsWith("moon_dew");
	}

	/**
	 * 주인 어깨 높이에 맞춘 부엉이 발 위치를 반환합니다.
	 *
	 * @param ownerY 주인 발 Y
	 * @param ownerHeight 주인 키
	 * @param owlHeight 부엉이 키
	 * @return 부엉이 Y
	 */
	public static double owlHoverY(double ownerY, double ownerHeight, double owlHeight) {
		double shoulder = ownerY + ownerHeight * OWL_SHOULDER_RATIO;
		return shoulder - owlHeight * 0.5D;
	}

	/**
	 * 부엉이가 주인 옆으로 순간이동해야 하는지 확인합니다.
	 *
	 * @param distance 주인과의 거리
	 * @return 멀면 true
	 */
	public static boolean owlNeedsTeleport(double distance) {
		return distance > OWL_TELEPORT_DISTANCE;
	}
}
