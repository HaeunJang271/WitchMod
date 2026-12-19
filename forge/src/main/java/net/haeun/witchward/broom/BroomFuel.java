package net.haeun.witchward.broom;

/**
 * 빗자루 연료 계산입니다. Minecraft 없이 단위 테스트할 수 있습니다.
 */
public final class BroomFuel {
	public static final int MAX = 100;
	public static final int DEFAULT = 50;
	public static final int RECHARGE = 30;
	public static final int MOON_DEW_RECHARGE = 50;
	public static final int CONSUME_INTERVAL_TICKS = 40;
	public static final String NBT_KEY = "fuel";

	private BroomFuel() {
	}

	/**
	 * 연료를 0~100 범위로 맞춥니다.
	 *
	 * @param fuel 입력 연료
	 * @return 보정된 연료
	 */
	public static int clamp(int fuel) {
		if (fuel < 0) {
			return 0;
		}
		if (fuel > MAX) {
			return MAX;
		}
		return fuel;
	}

	/**
	 * 파편 충전 후 연료를 반환합니다.
	 *
	 * @param fuel 현재 연료
	 * @return 충전된 연료
	 */
	public static int recharge(int fuel) {
		return recharge(fuel, RECHARGE);
	}

	/**
	 * 지정한 양만큼 연료를 충전합니다.
	 *
	 * @param fuel 현재 연료
	 * @param amount 충전량
	 * @return 충전된 연료
	 */
	public static int recharge(int fuel, int amount) {
		return clamp(fuel + amount);
	}

	/**
	 * 비행 틱에서 연료를 소모할지 확인합니다.
	 *
	 * @param riddenTicks 탑승 비행 틱
	 * @return 소모해야 하면 true
	 */
	public static boolean shouldConsume(int riddenTicks) {
		return shouldConsume(riddenTicks, CONSUME_INTERVAL_TICKS);
	}

	/**
	 * 지정한 주기로 연료를 소모할지 확인합니다.
	 *
	 * @param riddenTicks 탑승 비행 틱
	 * @param interval 소모 주기
	 * @return 소모해야 하면 true
	 */
	public static boolean shouldConsume(int riddenTicks, int interval) {
		return interval > 0 && riddenTicks > 0 && riddenTicks % interval == 0;
	}

	/**
	 * 비행 1회분을 소모합니다.
	 *
	 * @param fuel 현재 연료
	 * @return 소모 후 연료
	 */
	public static int consume(int fuel) {
		return clamp(fuel - 1);
	}

	/**
	 * 상승할 수 있는지 확인합니다.
	 *
	 * @param fuel 현재 연료
	 * @return 연료가 남아 있으면 true
	 */
	public static boolean canAscend(int fuel) {
		return fuel > 0;
	}
}
