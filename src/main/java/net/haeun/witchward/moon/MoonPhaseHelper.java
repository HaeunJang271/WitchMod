package net.haeun.witchward.moon;

import net.minecraft.world.World;

/**
 * 월드의 달 위상과 밤 여부를 읽습니다.
 */
public final class MoonPhaseHelper {
	private MoonPhaseHelper() {
	}

	/**
	 * 현재 달 위상을 반환합니다.
	 *
	 * @param world 월드
	 * @return 0~7 위상
	 */
	public static int phase(World world) {
		return world.getDimension().getMoonPhase(world.getTimeOfDay());
	}

	/**
	 * 월드가 밤인지 확인합니다.
	 *
	 * @param world 월드
	 * @return 밤이면 true
	 */
	public static boolean isNight(World world) {
		return world.isNight();
	}

	/**
	 * 보름달 밤인지 확인합니다.
	 *
	 * @param world 월드
	 * @return 보름달 밤이면 true
	 */
	public static boolean isFullMoonNight(World world) {
		return isNight(world) && MoonPhaseRules.isFullMoon(phase(world));
	}

	/**
	 * 그믐달 밤인지 확인합니다.
	 *
	 * @param world 월드
	 * @return 그믐달 밤이면 true
	 */
	public static boolean isNewMoonNight(World world) {
		return isNight(world) && MoonPhaseRules.isNewMoon(phase(world));
	}

	/**
	 * 현재 위상의 한글 이름을 반환합니다.
	 *
	 * @param world 월드
	 * @return 한글 이름
	 */
	public static String koreanName(World world) {
		return MoonPhaseRules.koreanName(phase(world));
	}
}
