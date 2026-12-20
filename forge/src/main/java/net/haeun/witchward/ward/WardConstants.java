package net.haeun.witchward.ward;

/**
 * 결계석 Step 1에서 사용하는 고정 수치입니다.
 * 이후 단계에서 반경이나 소모 주기를 바꿀 때 이 클래스만 수정하면 됩니다.
 */
public final class WardConstants {
	public static final int MIN_ENERGY = 0;
	public static final int MAX_ENERGY = 100;
	public static final int SHARD_ENERGY_GAIN = 20;
	public static final int HERB_ENERGY_GAIN = 15;
	public static final int DRIED_HERB_ENERGY_GAIN = 25;
	public static final int OIL_ENERGY_GAIN = 40;
	public static final int PROTECTION_RADIUS = 24;
	public static final int EFFECT_INTERVAL_TICKS = 20;
	public static final int ENERGY_DRAIN_INTERVAL_TICKS = 6000;
	public static final int RESISTANCE_DURATION_TICKS = 60;
	public static final int RESISTANCE_AMPLIFIER = 0;
	public static final String ENERGY_NBT_KEY = "energy";

	private WardConstants() {
	}

	/**
	 * 설정에 맞춰 보호 반경을 반환합니다.
	 *
	 * @return 8~64 반경
	 */
	public static int protectionRadius() {
		return net.haeun.witchward.config.WitchWardConfig.get().wardRadius;
	}
}
