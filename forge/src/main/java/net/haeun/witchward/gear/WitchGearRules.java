package net.haeun.witchward.gear;

/**
 * 마녀 장비 세트의 순수 계산 규칙입니다.
 * Minecraft 없이 단위 테스트할 수 있습니다.
 */
public final class WitchGearRules {
	public static final int TICK_INTERVAL = 20;
	public static final int NIGHT_VISION_TICKS = 220;
	public static final int SPEED_TICKS = 40;
	public static final int SLOW_FALLING_TICKS = 40;
	public static final int INGREDIENT_RADIUS = 8;
	public static final int WARD_RADIUS = 24;
	public static final float COOLDOWN_FACTOR = 0.7F;
	public static final float ANOMALY_DAMAGE_FACTOR = 0.8F;
	public static final float FALL_DISTANCE_FACTOR = 0.5F;
	public static final float WARD_CHARGE_FACTOR = 1.5F;
	public static final int CLOAK_FUEL_INTERVAL_MULTIPLIER = 2;

	private WitchGearRules() {
	}

	/**
	 * 장비 효과를 갱신할 틱인지 확인합니다.
	 *
	 * @param age 플레이어 age
	 * @return 20틱마다 true
	 */
	public static boolean shouldTick(int age) {
		return age % TICK_INTERVAL == 0;
	}

	/**
	 * 모자를 쓴 경우 점술 쿨다운을 30% 줄입니다.
	 *
	 * @param cooldownTicks 기본 쿨다운
	 * @param wearingHat 모자 착용 여부
	 * @return 보정된 쿨다운
	 */
	public static int divinationCooldown(int cooldownTicks, boolean wearingHat) {
		if (!wearingHat) {
			return cooldownTicks;
		}
		return Math.max(1, Math.round(cooldownTicks * COOLDOWN_FACTOR));
	}

	/**
	 * 망토 착용 시 빗자루 연료 소모 주기를 두 배로 늘립니다.
	 *
	 * @param baseInterval 기본 소모 주기
	 * @param wearingCloak 망토 착용 여부
	 * @return 보정된 주기
	 */
	public static int broomConsumeInterval(int baseInterval, boolean wearingCloak) {
		if (!wearingCloak) {
			return baseInterval;
		}
		return baseInterval * CLOAK_FUEL_INTERVAL_MULTIPLIER;
	}

	/**
	 * 망토 착용 시 낙하 거리를 절반으로 줄입니다.
	 *
	 * @param fallDistance 원래 낙하 거리
	 * @param wearingCloak 망토 착용 여부
	 * @return 보정된 낙하 거리
	 */
	public static float fallDistance(float fallDistance, boolean wearingCloak) {
		if (!wearingCloak) {
			return fallDistance;
		}
		return fallDistance * FALL_DISTANCE_FACTOR;
	}

	/**
	 * 풀세트 착용 시 이변 피해를 20% 줄입니다.
	 *
	 * @param amount 원래 피해
	 * @param fullSet 풀세트 여부
	 * @param fromAnomalyMob 이변 몹 공격인지
	 * @return 보정된 피해
	 */
	public static float anomalyDamage(float amount, boolean fullSet, boolean fromAnomalyMob) {
		if (!fullSet || !fromAnomalyMob) {
			return amount;
		}
		return amount * ANOMALY_DAMAGE_FACTOR;
	}

	/**
	 * 풀세트 플레이어가 근처에 있으면 결계 충전량을 50% 늘립니다.
	 *
	 * @param gain 원래 충전량
	 * @param fullSetNearby 반경 안 풀세트 여부
	 * @return 보정된 충전량
	 */
	public static int boostWardCharge(int gain, boolean fullSetNearby) {
		if (!fullSetNearby || gain <= 0) {
			return gain;
		}
		return Math.round(gain * WARD_CHARGE_FACTOR);
	}

	/**
	 * 모자와 밤에 야간투시를 줄지 확인합니다.
	 *
	 * @param wearingHat 모자 착용 여부
	 * @param night 밤인지
	 * @return 부여하면 true
	 */
	public static boolean grantsNightVision(boolean wearingHat, boolean night) {
		return wearingHat && night;
	}

	/**
	 * 부츠와 밤에 신속을 줄지 확인합니다.
	 *
	 * @param wearingBoots 부츠 착용 여부
	 * @param night 밤인지
	 * @return 부여하면 true
	 */
	public static boolean grantsNightSpeed(boolean wearingBoots, boolean night) {
		return wearingBoots && night;
	}

	/**
	 * 세 부위를 모두 착용했는지 확인합니다.
	 *
	 * @param hat 모자
	 * @param cloak 망토
	 * @param boots 부츠
	 * @return 풀세트이면 true
	 */
	public static boolean isFullSet(boolean hat, boolean cloak, boolean boots) {
		return hat && cloak && boots;
	}
}
