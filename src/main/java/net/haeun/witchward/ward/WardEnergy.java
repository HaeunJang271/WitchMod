package net.haeun.witchward.ward;

/**
 * 결계 에너지의 순수 계산 로직입니다.
 * Minecraft 의존성이 없어 단위 테스트와 이후 제단/룬 시스템에서 재사용할 수 있습니다.
 */
public final class WardEnergy {
	private WardEnergy() {
	}

	/**
	 * 에너지를 0~100 범위로 고정합니다.
	 *
	 * @param energy 원본 에너지
	 * @return 보정된 에너지
	 */
	public static int clamp(int energy) {
		if (energy < WardConstants.MIN_ENERGY) {
			return WardConstants.MIN_ENERGY;
		}
		if (energy > WardConstants.MAX_ENERGY) {
			return WardConstants.MAX_ENERGY;
		}
		return energy;
	}

	/**
	 * 지정한 양만큼 에너지를 더합니다.
	 *
	 * @param current 현재 에너지
	 * @param amount 더할 양
	 * @return 최대 100을 넘지 않는 새 에너지
	 */
	public static int add(int current, int amount) {
		return clamp(clamp(current) + amount);
	}

	/**
	 * 원소 파편 1개를 주입한 뒤의 에너지를 계산합니다.
	 *
	 * @param current 현재 에너지
	 * @return 최대 100을 넘지 않는 새 에너지
	 */
	public static int addShard(int current) {
		return clamp(clamp(current) + WardConstants.SHARD_ENERGY_GAIN);
	}

	/**
	 * 유지 비용 1을 소모한 뒤의 에너지를 계산합니다.
	 *
	 * @param current 현재 에너지
	 * @return 0 미만으로 내려가지 않는 새 에너지
	 */
	public static int drainOne(int current) {
		return drain(current, 1);
	}

	/**
	 * 지정한 양만큼 에너지를 소모합니다.
	 *
	 * @param current 현재 에너지
	 * @param amount 소모량
	 * @return 0 미만으로 내려가지 않는 새 에너지
	 */
	public static int drain(int current, int amount) {
		return clamp(clamp(current) - Math.max(0, amount));
	}

	/**
	 * 결계가 활성화되어 있는지 확인합니다.
	 *
	 * @param energy 현재 에너지
	 * @return 에너지가 1 이상이면 true
	 */
	public static boolean isActive(int energy) {
		return clamp(energy) >= 1;
	}
}
