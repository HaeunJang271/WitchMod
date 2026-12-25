package net.haeun.witchward.entity;

/**
 * 바이옴 보스 3종의 능력치, 기술 주기, 판정식입니다.
 */
public final class BiomeBossRules {
	public static final String MATRIARCH_ID = "mire_matriarch";
	public static final double MATRIARCH_HEALTH = 420.0D;
	public static final double MATRIARCH_DAMAGE = 12.0D;
	public static final double MATRIARCH_ARMOR = 8.0D;
	public static final double MATRIARCH_SPEED = 0.25D;
	public static final float MATRIARCH_WIDTH = 1.7F;
	public static final float MATRIARCH_HEIGHT = 3.2F;
	public static final int POISON_POOL_TICKS = 120;
	public static final int SPIRIT_TICKS = 260;
	public static final int SPIRIT_LIMIT = 4;
	public static final int VINE_TICKS = 150;
	public static final int DRAIN_TICKS = 220;
	public static final double DRAIN_RADIUS = 9.0D;
	public static final float DRAIN_DAMAGE = 8.0F;
	public static final float DRAIN_HEAL = 8.0F;

	public static final String MONARCH_ID = "boreal_monarch";
	public static final double MONARCH_HEALTH = 480.0D;
	public static final double MONARCH_DAMAGE = 13.0D;
	public static final double MONARCH_ARMOR = 12.0D;
	public static final double MONARCH_SPEED = 0.26D;
	public static final float MONARCH_WIDTH = 1.4F;
	public static final float MONARCH_HEIGHT = 3.2F;
	public static final int ICICLE_TICKS = 90;
	public static final int FROST_FIELD_TICKS = 170;
	public static final int DASH_TICKS = 130;
	public static final int DASH_WARMUP = 18;
	public static final int DASH_LENGTH = 14;
	public static final float DASH_DAMAGE = 13.0F;
	public static final int SHIELD_TICKS = 300;
	public static final int SHIELD_LENGTH = 140;
	public static final float SHIELD_MELEE = 0.35F;
	public static final float SHIELD_RANGED = 1.25F;
	public static final float SHIELD_FIRE = 1.75F;

	public static final String PHARAOH_ID = "solar_pharaoh";
	public static final double PHARAOH_HEALTH = 520.0D;
	public static final double PHARAOH_DAMAGE = 14.0D;
	public static final double PHARAOH_ARMOR = 10.0D;
	public static final double PHARAOH_SPEED = 0.25D;
	public static final float PHARAOH_WIDTH = 1.4F;
	public static final float PHARAOH_HEIGHT = 3.2F;
	public static final int BEAM_TICKS = 100;
	public static final int BEAM_WARMUP = 26;
	public static final int BEAM_LOCK = 10;
	public static final double BEAM_RANGE = 28.0D;
	public static final double BEAM_WIDTH = 1.2D;
	public static final float BEAM_DAMAGE = 10.0F;
	public static final int STORM_TICKS = 190;
	public static final double STORM_RADIUS = 9.0D;
	public static final float STORM_DAMAGE = 5.0F;
	public static final int PILLAR_TICKS = 120;
	public static final int CURSE_TICKS = 380;
	public static final int CLONE_LIMIT = 2;
	public static final double CLONE_HEALTH = 45.0D;
	public static final int CLONE_LIFETIME = 600;

	public static final double KNOCKBACK_RESISTANCE = 1.0D;
	public static final double FOLLOW_RANGE = 48.0D;
	public static final double ARENA_RADIUS = 40.0D;
	public static final float PHASE_TWO_RATIO = 0.5F;
	public static final int TRANSITION_TICKS = 40;
	public static final double PHASE_TWO_SPEED = 1.15D;
	public static final double PHASE_TWO_DAMAGE = 1.25D;
	public static final int BOSS_EXPERIENCE = 500;

	private BiomeBossRules() {
	}

	/**
	 * 2페이즈에 들어갈 체력인지 확인합니다.
	 *
	 * @param health 현재 체력
	 * @param maxHealth 최대 체력
	 * @return 살아 있고 최대 체력의 50% 이하이면 true
	 */
	public static boolean isPhaseTwo(float health, float maxHealth) {
		return health > 0.0F && health <= maxHealth * PHASE_TWO_RATIO;
	}

	/**
	 * 1페이즈 기술의 주기를 구합니다. 2페이즈에서는 25% 짧아집니다.
	 *
	 * @param interval 1페이즈 주기
	 * @param phaseTwo 2페이즈인지
	 * @return 적용할 주기
	 */
	public static int abilityInterval(int interval, boolean phaseTwo) {
		return phaseTwo ? interval * 3 / 4 : interval;
	}

	/**
	 * 얼음 방패가 켜진 동안 받는 피해를 구합니다. 화염 판정이 원거리 판정보다 먼저입니다.
	 *
	 * @param amount 원래 피해
	 * @param ranged 원거리 피해인지
	 * @param fire 화염 피해인지
	 * @return 근접 35%, 원거리 125%, 화염 175%
	 */
	public static float shieldedDamage(float amount, boolean ranged, boolean fire) {
		if (fire) {
			return amount * SHIELD_FIRE;
		}
		return amount * (ranged ? SHIELD_RANGED : SHIELD_MELEE);
	}

	/**
	 * 점과 선분 사이 거리의 제곱을 구합니다. 태양 광선 판정에 씁니다.
	 *
	 * @param px 점 X
	 * @param py 점 Y
	 * @param pz 점 Z
	 * @param ax 시작 X
	 * @param ay 시작 Y
	 * @param az 시작 Z
	 * @param bx 끝 X
	 * @param by 끝 Y
	 * @param bz 끝 Z
	 * @return 거리 제곱
	 */
	public static double segmentDistanceSquared(
			double px, double py, double pz,
			double ax, double ay, double az,
			double bx, double by, double bz
	) {
		double dx = bx - ax;
		double dy = by - ay;
		double dz = bz - az;
		double lengthSquared = dx * dx + dy * dy + dz * dz;
		double t = lengthSquared < 1.0E-6D
				? 0.0D
				: Math.max(0.0D, Math.min(1.0D, ((px - ax) * dx + (py - ay) * dy + (pz - az) * dz) / lengthSquared));
		double ox = px - (ax + dx * t);
		double oy = py - (ay + dy * t);
		double oz = pz - (az + dz * t);
		return ox * ox + oy * oy + oz * oz;
	}
}
