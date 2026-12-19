package net.haeun.witchward.vfx;

/**
 * 사운드 피치와 빗자루 꼬리 주기를 Minecraft 없이 계산합니다.
 */
public final class WitchVfxRules {
	private WitchVfxRules() {
	}

	/**
	 * 결계석 충전음 피치를 에너지에 맞춰 계산합니다.
	 *
	 * @param energy 충전 후 에너지
	 * @return 0.8 + energy/200
	 */
	public static float wardChargePitch(int energy) {
		return 0.8F + energy / 200.0F;
	}

	/**
	 * 타로 뽑기 책장 소리 피치를 반환합니다.
	 *
	 * @param reversed 역방향이면 true
	 * @return 역방향 0.7, 정방향 1.0
	 */
	public static float tarotPitch(boolean reversed) {
		return reversed ? 0.7F : 1.0F;
	}

	/**
	 * 빗자루 꼬리 입자를 낼 틱인지 확인합니다. 3틱마다 한 번입니다.
	 *
	 * @param age 엔티티 나이
	 * @return 입자를 내면 true
	 */
	public static boolean shouldSpawnBroomTrail(int age) {
		return age % 3 == 0;
	}
}
