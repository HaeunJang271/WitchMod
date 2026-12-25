package net.haeun.witchward.command;

import java.util.List;

/**
 * 자체 몹 소환 명령어에서 고를 수 있는 몹과 개수 범위입니다.
 */
public final class MobSummonRules {
	public static final String ECLIPSE_GUARDIAN = "eclipse_guardian";
	public static final String ASHEN_WRAITH = "ashen_wraith";
	public static final String THORN_GOLEM = "thorn_golem";
	public static final String FAMILIAR = "familiar";
	public static final String CINDER_IMP = "cinder_imp";
	public static final String SWAMP_WIDOW = "swamp_widow";
	public static final String FROST_REVENANT = "frost_revenant";
	public static final String VOID_ACOLYTE = "void_acolyte";
	public static final String MIRE_MATRIARCH = "mire_matriarch";
	public static final String BOREAL_MONARCH = "boreal_monarch";
	public static final String SOLAR_PHARAOH = "solar_pharaoh";
	public static final int MIN_COUNT = 1;
	public static final int MAX_COUNT = 10;
	public static final List<String> MOB_IDS = List.of(
			ECLIPSE_GUARDIAN, ASHEN_WRAITH, THORN_GOLEM, FAMILIAR,
			CINDER_IMP, SWAMP_WIDOW, FROST_REVENANT, VOID_ACOLYTE,
			MIRE_MATRIARCH, BOREAL_MONARCH, SOLAR_PHARAOH
	);

	private MobSummonRules() {
	}

	/**
	 * 소환할 수 있는 몹 ID인지 확인합니다.
	 *
	 * @param id 입력한 몹 ID
	 * @return 목록에 있으면 true
	 */
	public static boolean isKnown(String id) {
		return id != null && MOB_IDS.contains(id);
	}

	/**
	 * 소환 개수를 허용 범위로 맞춥니다.
	 *
	 * @param count 요청 개수
	 * @return 1 이상 10 이하의 개수
	 */
	public static int clampCount(int count) {
		return Math.max(MIN_COUNT, Math.min(MAX_COUNT, count));
	}
}
