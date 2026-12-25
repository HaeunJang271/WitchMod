package net.haeun.witchward.entity;

/**
 * 자연 스폰하는 신규 몹 4종의 능력치와 기술 주기입니다.
 */
public final class EliteMobRules {
	public static final String IMP_ID = "cinder_imp";
	public static final double IMP_HEALTH = 14.0D;
	public static final double IMP_DAMAGE = 3.0D;
	public static final double IMP_SPEED = 0.34D;
	public static final float IMP_WIDTH = 0.6F;
	public static final float IMP_HEIGHT = 1.1F;
	public static final int IMP_SHOT_TICKS = 40;
	public static final float IMP_RANGE = 12.0F;

	public static final String WIDOW_ID = "swamp_widow";
	public static final double WIDOW_HEALTH = 34.0D;
	public static final double WIDOW_DAMAGE = 5.0D;
	public static final double WIDOW_SPEED = 0.3D;
	public static final float WIDOW_WIDTH = 1.4F;
	public static final float WIDOW_HEIGHT = 1.2F;
	public static final int WIDOW_POISON_TICKS = 120;
	public static final int WIDOW_SUMMON_TICKS = 200;
	public static final int WIDOW_BROOD_SIZE = 2;
	public static final int WIDOW_BROOD_LIMIT = 4;

	public static final String REVENANT_ID = "frost_revenant";
	public static final double REVENANT_HEALTH = 44.0D;
	public static final double REVENANT_DAMAGE = 7.0D;
	public static final double REVENANT_ARMOR = 16.0D;
	public static final double REVENANT_SPEED = 0.23D;
	public static final float REVENANT_WIDTH = 0.7F;
	public static final float REVENANT_HEIGHT = 2.1F;
	public static final int REVENANT_SLOW_TICKS = 100;
	public static final int REVENANT_FREEZE_TICKS = 200;

	public static final String ACOLYTE_ID = "void_acolyte";
	public static final double ACOLYTE_HEALTH = 30.0D;
	public static final double ACOLYTE_DAMAGE = 5.0D;
	public static final double ACOLYTE_SPEED = 0.28D;
	public static final float ACOLYTE_WIDTH = 0.7F;
	public static final float ACOLYTE_HEIGHT = 2.1F;
	public static final int ACOLYTE_HEX_TICKS = 90;
	public static final double ACOLYTE_HEX_RANGE = 14.0D;
	public static final int ACOLYTE_HEX_LENGTH = 120;
	public static final double ACOLYTE_BLINK_RANGE = 8.0D;
	public static final int ACOLYTE_ANOMALY_WAVE = 2;

	private EliteMobRules() {
	}

	/**
	 * 새끼 거미를 몇 마리 부를지 정합니다.
	 *
	 * @param nearby 이미 주변에 있는 거미 수
	 * @return 한도를 넘지 않는 소환 수
	 */
	public static int broodCount(int nearby) {
		return Math.max(0, Math.min(WIDOW_BROOD_SIZE, WIDOW_BROOD_LIMIT - nearby));
	}

	/**
	 * 이변 웨이브에 섞일 공허의 시종 수를 정합니다.
	 *
	 * @param wave 웨이브 번호
	 * @param greater 대이변인지
	 * @return 2웨이브부터 1마리, 대이변이면 2마리
	 */
	public static int acolyteCount(int wave, boolean greater) {
		if (wave < ACOLYTE_ANOMALY_WAVE) {
			return 0;
		}
		return greater ? 2 : 1;
	}
}
