package net.haeun.witchward.anomaly;

/**
 * 이변 이벤트에서 사용하는 고정 수치입니다.
 */
public final class AnomalyConstants {
	public static final String STATE_ID = "witch_ward_anomaly";
	public static final String MOB_TAG = "witch_ward_anomaly";
	public static final int CYCLE_TICKS = 72000;
	public static final int WARNING_TICKS = 2000;
	public static final int NIGHT_WINDOW_START = 13000;
	public static final int NIGHT_WINDOW_END = 14000;
	public static final int WAVE_COUNT = 2;
	public static final int SPAWN_RADIUS_MIN = 26;
	public static final int SPAWN_RADIUS_MAX = 34;
	public static final int BASE_MOB_COUNT = 3;
	public static final int MOBS_PER_EXTRA_PLAYER = 2;
	public static final int MAX_MOB_COUNT = 16;
	public static final int DARKNESS_TICKS = 200;
	public static final int VILLAGE_RADIUS = 48;
	public static final int REWARD_SHARD_COUNT = 2;
	public static final int REWARD_EXPERIENCE = 40;
	public static final int SPAWN_ATTEMPTS = 48;
	public static final int MIN_SURFACE_Y_OFFSET = -1;

	private AnomalyConstants() {
	}
}
