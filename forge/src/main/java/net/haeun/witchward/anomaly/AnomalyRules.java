package net.haeun.witchward.anomaly;

/**
 * 이변 스케줄과 마릿수 계산입니다.
 * Minecraft 의존성이 없어 단위 테스트와 이후 단계 확장에 재사용합니다.
 */
public final class AnomalyRules {
	private AnomalyRules() {
	}

	/**
	 * 하루 시간에서 이변 예고 밤 구간인지 확인합니다.
	 *
	 * @param timeOfDay 월드 timeOfDay
	 * @return 13000~14000이면 true
	 */
	public static boolean isWarningWindow(long timeOfDay) {
		long wrapped = Math.floorMod(timeOfDay, 24000L);
		return wrapped >= AnomalyConstants.NIGHT_WINDOW_START && wrapped <= AnomalyConstants.NIGHT_WINDOW_END;
	}

	/**
	 * 마지막 시작 이후 3일이 지났는지 확인합니다.
	 *
	 * @param gameTime 현재 게임 시간
	 * @param lastStartedGameTime 마지막 이변 시작 시간, 없으면 음수
	 * @return 주기가 되었으면 true
	 */
	public static boolean isCycleReady(long gameTime, long lastStartedGameTime) {
		return isCycleReady(gameTime, lastStartedGameTime, AnomalyConstants.CYCLE_TICKS);
	}

	/**
	 * 마지막 시작 이후 지정한 주기가 지났는지 확인합니다.
	 *
	 * @param gameTime 현재 게임 시간
	 * @param lastStartedGameTime 마지막 이변 시작 시간, 없으면 음수
	 * @param cycleTicks 주기 틱
	 * @return 주기가 되었으면 true
	 */
	public static boolean isCycleReady(long gameTime, long lastStartedGameTime, long cycleTicks) {
		long cycle = Math.max(24000L, cycleTicks);
		if (lastStartedGameTime < 0L) {
			return gameTime >= cycle;
		}
		return gameTime - lastStartedGameTime >= cycle;
	}

	/**
	 * 자연 발생 조건을 모두 만족하는지 확인합니다.
	 *
	 * @param gameTime 게임 시간
	 * @param timeOfDay 하루 시간
	 * @param lastStartedGameTime 마지막 시작 시간
	 * @param idle 현재 대기 상태인지
	 * @param hasPlayers 오버월드에 플레이어가 있는지
	 * @return 예고를 시작해야 하면 true
	 */
	public static boolean shouldStartNaturally(
			long gameTime,
			long timeOfDay,
			long lastStartedGameTime,
			boolean idle,
			boolean hasPlayers
	) {
		return shouldStartNaturally(gameTime, timeOfDay, lastStartedGameTime, idle, hasPlayers, AnomalyConstants.CYCLE_TICKS);
	}

	/**
	 * 자연 발생 조건을 지정한 주기로 확인합니다.
	 *
	 * @param gameTime 게임 시간
	 * @param timeOfDay 하루 시간
	 * @param lastStartedGameTime 마지막 시작 시간
	 * @param idle 현재 대기 상태인지
	 * @param hasPlayers 오버월드에 플레이어가 있는지
	 * @param cycleTicks 주기 틱
	 * @return 예고를 시작해야 하면 true
	 */
	public static boolean shouldStartNaturally(
			long gameTime,
			long timeOfDay,
			long lastStartedGameTime,
			boolean idle,
			boolean hasPlayers,
			long cycleTicks
	) {
		return idle && hasPlayers && isCycleReady(gameTime, lastStartedGameTime, cycleTicks) && isWarningWindow(timeOfDay);
	}

	/**
	 * 플레이어 수와 웨이브에 따른 소환 마릿수를 계산합니다.
	 *
	 * @param playerCount 참가 플레이어 수
	 * @param wave 웨이브 번호(1부터)
	 * @return 1 이상 최대치 이하의 마릿수
	 */
	public static int mobCount(int playerCount, int wave) {
		int players = Math.max(1, playerCount);
		int extraWave = Math.max(0, wave - 1);
		int count = AnomalyConstants.BASE_MOB_COUNT
				+ (players - 1) * AnomalyConstants.MOBS_PER_EXTRA_PLAYER
				+ extraWave;
		return Math.min(AnomalyConstants.MAX_MOB_COUNT, Math.max(1, count));
	}

	/**
	 * 이변 몹이 설 수 있는 지상 위치인지 확인합니다.
	 *
	 * @param skyVisible 하늘이 보이는지
	 * @param feetAir 발 위치가 공기인지
	 * @param headAir 머리 위치가 공기인지
	 * @param solidGround 바닥이 단단한 지면인지
	 * @param fluidAtFeet 발 위치에 유체가 있는지
	 * @param feetY 소환 Y
	 * @param seaLevel 월드 해수면
	 * @return 지상 소환이 가능하면 true
	 */
	public static boolean isSurfaceSpawn(
			boolean skyVisible,
			boolean feetAir,
			boolean headAir,
			boolean solidGround,
			boolean fluidAtFeet,
			int feetY,
			int seaLevel
	) {
		return skyVisible
				&& feetAir
				&& headAir
				&& solidGround
				&& !fluidAtFeet
				&& feetY >= seaLevel + AnomalyConstants.MIN_SURFACE_Y_OFFSET;
	}

	/**
	 * 다음 이변 주기까지 남은 틱을 계산합니다.
	 *
	 * @param gameTime 현재 게임 시간
	 * @param lastStartedGameTime 마지막 시작 시간, 없으면 음수
	 * @return 남은 틱, 이미 주기가 찼으면 0
	 */
	public static long ticksUntilNextCycle(long gameTime, long lastStartedGameTime) {
		return ticksUntilNextCycle(gameTime, lastStartedGameTime, AnomalyConstants.CYCLE_TICKS);
	}

	/**
	 * 지정한 주기까지 남은 틱을 계산합니다.
	 *
	 * @param gameTime 현재 게임 시간
	 * @param lastStartedGameTime 마지막 시작 시간, 없으면 음수
	 * @param cycleTicks 주기 틱
	 * @return 남은 틱, 이미 주기가 찼으면 0
	 */
	public static long ticksUntilNextCycle(long gameTime, long lastStartedGameTime, long cycleTicks) {
		long cycle = Math.max(24000L, cycleTicks);
		long readyAt = lastStartedGameTime < 0L ? cycle : lastStartedGameTime + cycle;
		return Math.max(0L, readyAt - gameTime);
	}

	/**
	 * 남은 틱을 올림한 일수로 바꿉니다.
	 *
	 * @param remainingTicks 남은 틱
	 * @return 0 이상의 일수
	 */
	public static int remainingDaysCeil(long remainingTicks) {
		if (remainingTicks <= 0L) {
			return 0;
		}
		return (int) ((remainingTicks + 23999L) / 24000L);
	}

	/**
	 * 점술에 보여 줄 이변 예보 종류를 고릅니다.
	 *
	 * @param idle 현재 대기 상태인지
	 * @param remainingTicks 주기까지 남은 틱
	 * @return 예보 종류
	 */
	public static ForecastKind forecastKind(boolean idle, long remainingTicks) {
		if (!idle) {
			return ForecastKind.IN_PROGRESS;
		}
		if (remainingTicks <= 0L) {
			return ForecastKind.TONIGHT;
		}
		return ForecastKind.DAYS;
	}

	/**
	 * 점술 예보의 종류입니다.
	 */
	public enum ForecastKind {
		IN_PROGRESS,
		TONIGHT,
		DAYS
	}

	/**
	 * 보스바 진행도를 계산합니다.
	 *
	 * @param remaining 남은 값
	 * @param total 전체 값
	 * @return 0~1 진행도
	 */
	public static float progress(int remaining, int total) {
		if (total <= 0) {
			return 0.0F;
		}
		float value = (float) remaining / (float) total;
		if (value < 0.0F) {
			return 0.0F;
		}
		if (value > 1.0F) {
			return 1.0F;
		}
		return value;
	}
}
