package net.haeun.witchward.config;

/**
 * witch_ward.json에 저장되는 경량 설정 값입니다.
 */
public final class WitchWardConfig {
	public int anomalyIntervalDays = 3;
	public boolean anomalyEnabled = true;
	public int wardRadius = 24;
	public int wardDrainPer5Min = 1;
	public int broomFuelPerShard = 30;
	public double fullMoonBonusMultiplier = 2.0D;

	private static WitchWardConfig current = defaults();

	/**
	 * 기본값 설정을 만듭니다.
	 *
	 * @return 기본 설정
	 */
	public static WitchWardConfig defaults() {
		WitchWardConfig config = new WitchWardConfig();
		config.clamp();
		return config;
	}

	/**
	 * 현재 로드된 설정을 반환합니다.
	 *
	 * @return 현재 설정
	 */
	public static WitchWardConfig get() {
		return current;
	}

	/**
	 * 현재 설정을 교체합니다.
	 *
	 * @param config 새 설정
	 */
	public static void setCurrent(WitchWardConfig config) {
		current = config == null ? defaults() : config;
		current.clamp();
	}

	/**
	 * 설정 값을 허용 범위로 맞춥니다.
	 */
	public void clamp() {
		anomalyIntervalDays = Math.max(1, anomalyIntervalDays);
		wardRadius = Math.min(64, Math.max(8, wardRadius));
		wardDrainPer5Min = Math.max(0, wardDrainPer5Min);
		broomFuelPerShard = Math.max(1, broomFuelPerShard);
		if (fullMoonBonusMultiplier < 1.0D) {
			fullMoonBonusMultiplier = 1.0D;
		}
	}

	/**
	 * 이변 주기를 틱으로 바꿉니다.
	 *
	 * @return 주기 틱
	 */
	public long anomalyCycleTicks() {
		return anomalyIntervalDays * 24000L;
	}

	/**
	 * 보름달 보너스 수량을 계산합니다.
	 *
	 * @param amount 기본 수량
	 * @return 배수 적용 수량
	 */
	public int scaleFullMoon(int amount) {
		return Math.max(1, (int) Math.round(amount * fullMoonBonusMultiplier));
	}
}
