package net.haeun.witchward.ritual;

/**
 * 분필 마법진과 양초 협동 의식의 순수 규칙입니다.
 * Minecraft 없이 단위 테스트할 수 있습니다.
 */
public final class ChalkCircleRules {
	public static final int DURATION_TICKS = 200;
	public static final int PLAYER_RADIUS = 8;
	public static final int WARD_RADIUS = 24;
	public static final int MIN_PLAYERS = 1;
	public static final int BONUS_PLAYERS = 2;
	public static final int SYNERGY_RADIUS = 5;
	public static final int SYNERGY_BUFF_MULTIPLIER = 2;
	public static final int MIN_MATCHING_CANDLES = 2;
	public static final int PARTICLE_POINTS = 16;
	public static final int REGEN_TICKS = 1200;
	public static final int REGEN_AMPLIFIER = 1;
	public static final int SHARDS_PER_PLAYER = 3;
	public static final int MOON_DEW_REWARD = 2;
	public static final int COLLISION_HEIGHT = 0;
	public static final int OUTLINE_HEIGHT = 1;
	public static final int CANDLE_SUPPORT_HEIGHT = 1;
	public static final int[][] CORNER_OFFSETS = {
			{1, 1},
			{1, -1},
			{-1, 1},
			{-1, -1}
	};
	public static final int[][] SIDE_OFFSETS = {
			{1, 0},
			{-1, 0},
			{0, 1},
			{0, -1}
	};
	public static final int DEW_PICKUP_DELAY = DURATION_TICKS + 40;

	private ChalkCircleRules() {
	}

	/**
	 * 의식 반경 안인지 제곱 거리로 확인합니다.
	 *
	 * @param squaredDistance 중심과의 제곱 거리
	 * @param radius 반경
	 * @return 반경 이하이면 true
	 */
	public static boolean withinRadius(double squaredDistance, int radius) {
		return squaredDistance <= (double) radius * (double) radius;
	}

	/**
	 * 의식을 시작할 최소 인원을 만족하는지 확인합니다.
	 *
	 * @param playerCount 반경 안 접속 플레이어 수
	 * @return 1명 이상이면 true
	 */
	public static boolean hasEnoughPlayers(int playerCount) {
		return playerCount >= MIN_PLAYERS;
	}

	/**
	 * 2인 이상 협동 보너스 대상인지 확인합니다.
	 *
	 * @param playerCount 반경 안 접속 플레이어 수
	 * @return 2명 이상이면 true
	 */
	public static boolean hasCoopBonus(int playerCount) {
		return playerCount >= BONUS_PLAYERS;
	}

	/**
	 * 협동 시너지 버프 시간을 계산합니다.
	 *
	 * @param baseTicks 기본 지속 틱
	 * @param synergy 2인 이상 시너지인지
	 * @return 시너지면 2배, 아니면 기본값
	 */
	public static int buffTicks(int baseTicks, boolean synergy) {
		return synergy ? baseTicks * SYNERGY_BUFF_MULTIPLIER : baseTicks;
	}

	/**
	 * 협동 시너지 추가 파편 개수를 반환합니다.
	 *
	 * @param extra 두 개를 줄지
	 * @return 1 또는 2
	 */
	public static int bonusShardCount(boolean extra) {
		return extra ? 2 : 1;
	}

	/**
	 * 양초 개수가 효과 발동 조건을 만족하는지 확인합니다.
	 *
	 * @param count 해당 색 양초 수
	 * @return 2개 이상이면 true
	 */
	public static boolean matchesCandleGroup(int count) {
		return count >= MIN_MATCHING_CANDLES;
	}

	/**
	 * 보라/검정 양초로 이변 진정 효과가 켜지는지 확인합니다.
	 *
	 * @param purpleCount 보라 양초 수
	 * @param blackCount 검정 양초 수
	 * @return 합이 2 이상이면 true
	 */
	public static boolean matchesCalmCandles(int purpleCount, int blackCount) {
		return matchesCandleGroup(purpleCount + blackCount);
	}

	/**
	 * 노랑/주황 양초로 결계 충전 효과가 켜지는지 확인합니다.
	 *
	 * @param yellowCount 노랑 양초 수
	 * @param orangeCount 주황 양초 수
	 * @return 합이 2 이상이면 true
	 */
	public static boolean matchesWardCandles(int yellowCount, int orangeCount) {
		return matchesCandleGroup(yellowCount + orangeCount);
	}

	/**
	 * 흰색/하늘 양초로 파편 지급 효과가 켜지는지 확인합니다.
	 *
	 * @param whiteCount 흰색 양초 수
	 * @param lightBlueCount 하늘색 양초 수
	 * @return 합이 2 이상이면 true
	 */
	public static boolean matchesGiftCandles(int whiteCount, int lightBlueCount) {
		return matchesCandleGroup(whiteCount + lightBlueCount);
	}

	/**
	 * 회전 파티클 링의 각도를 계산합니다.
	 *
	 * @param pointIndex 점 인덱스
	 * @param elapsedTicks 경과 틱
	 * @return 라디안 각도
	 */
	public static double ringAngle(int pointIndex, int elapsedTicks) {
		double base = (Math.PI * 2.0D * pointIndex) / PARTICLE_POINTS;
		return base + (elapsedTicks * 0.12D);
	}

	/**
	 * 종소리를 울릴 틱인지 확인합니다.
	 *
	 * @param elapsedTicks 경과 틱
	 * @return 20틱마다 true
	 */
	public static boolean shouldRingBell(int elapsedTicks) {
		return elapsedTicks > 0 && elapsedTicks % 20 == 0;
	}

	/**
	 * 의식 시간이 끝났는지 확인합니다.
	 *
	 * @param elapsedTicks 경과 틱
	 * @return 200틱 이상이면 true
	 */
	public static boolean isComplete(int elapsedTicks) {
		return elapsedTicks >= DURATION_TICKS;
	}

	/**
	 * 바닥에 그린 마법진 위에 양초를 올릴 수 있는지 확인합니다.
	 * 충돌 높이가 0이어도 윗면 받침은 유지합니다.
	 *
	 * @param collisionHeight 충돌 상자 높이(픽셀)
	 * @return 마법진 위에 양초를 올릴 수 있으면 true
	 */
	public static boolean supportsCandleOnTop(int collisionHeight) {
		return collisionHeight >= COLLISION_HEIGHT;
	}

	/**
	 * 아이템 경로가 의식에 쓰는 양초인지 확인합니다.
	 *
	 * @param path 아이템 레지스트리 경로
	 * @return 양초이면 true
	 */
	public static boolean isCandlePath(String path) {
		return CandleColor.fromBlockPath(path) != CandleColor.OTHER;
	}

	/**
	 * 마법진 위 칸에 양초를 놓을 수 있는지 확인합니다.
	 *
	 * @param targetEmpty 위 칸이 비었는지
	 * @param holdingCandle 양초를 들고 있는지
	 * @return 놓을 수 있으면 true
	 */
	public static boolean canPlaceCandleOnCircle(boolean targetEmpty, boolean holdingCandle) {
		return targetEmpty && holdingCandle;
	}

	/**
	 * 마법진 위 양초에 불을 붙일 수 있는지 확인합니다.
	 *
	 * @param candlePresent 위에 양초가 있는지
	 * @param alreadyLit 이미 켜져 있는지
	 * @param holdingLighter 점화 도구를 들고 있는지
	 * @return 불을 붙일 수 있으면 true
	 */
	public static boolean canLightCandleOnCircle(boolean candlePresent, boolean alreadyLit, boolean holdingLighter) {
		return candlePresent && !alreadyLit && holdingLighter;
	}

	/**
	 * 사진과 같은 의식 배치인지 확인합니다.
	 *
	 * @param cornerCircles 네 귀퉁이 마법진 수
	 * @param sideLitCandles 네 방향의 켜진 양초 수
	 * @return 귀퉁이 4곳과 양초 4개가 있으면 true
	 */
	public static boolean matchesPhotoLayout(int cornerCircles, int sideLitCandles) {
		return cornerCircles == CORNER_OFFSETS.length && sideLitCandles == SIDE_OFFSETS.length;
	}
}
