package net.haeun.witchward.wand;

import net.haeun.witchward.item.ElementType;

/**
 * 원소 지팡이의 쿨다운, 보름달 보정, 전방 판정을 계산합니다.
 * Minecraft 없이 단위 테스트할 수 있습니다.
 */
public final class ElementalWandRules {
	public static final String NBT_KEY = "element";
	public static final float FIRE_SPEED = 1.6F;
	public static final float FIRE_DAMAGE = 6.0F;
	public static final int FIRE_SECONDS = 5;
	public static final int FIRE_COOLDOWN = 30;
	public static final int WATER_COOLDOWN = 40;
	public static final int AIR_COOLDOWN = 40;
	public static final int EARTH_COOLDOWN = 60;
	public static final double WATER_RANGE = 6.0D;
	public static final double EARTH_RANGE = 10.0D;
	public static final double WATER_MIN_DOT = 0.45D;
	public static final int WATER_SLOW_TICKS = 60;
	public static final int WATER_SLOW_AMPLIFIER = 1;
	public static final int AIR_SLOW_FALL_TICKS = 100;
	public static final int EARTH_EFFECT_TICKS = 80;
	public static final int EARTH_SLOW_AMPLIFIER = 3;
	public static final float EARTH_DAMAGE = 4.0F;
	public static final float FULL_MOON_SCALE = 1.3F;
	public static final float FULL_MOON_COOLDOWN_SCALE = 0.8F;

	private ElementalWandRules() {
	}

	/**
	 * 원소별 기본 쿨다운을 반환합니다.
	 *
	 * @param element 원소
	 * @return 틱
	 */
	public static int cooldownTicks(ElementType element) {
		return switch (element == null ? ElementType.FIRE : element) {
			case WATER -> WATER_COOLDOWN;
			case AIR -> AIR_COOLDOWN;
			case EARTH -> EARTH_COOLDOWN;
			case FIRE -> FIRE_COOLDOWN;
		};
	}

	/**
	 * 보름달 밤이면 쿨다운을 20% 줄입니다.
	 *
	 * @param element 원소
	 * @param fullMoonNight 보름달 밤이면 true
	 * @return 보정된 쿨다운
	 */
	public static int cooldownTicks(ElementType element, boolean fullMoonNight) {
		int base = cooldownTicks(element);
		if (!fullMoonNight) {
			return base;
		}
		return Math.max(1, Math.round(base * FULL_MOON_COOLDOWN_SCALE));
	}

	/**
	 * 보름달 밤이면 수치를 1.3배로 올립니다.
	 *
	 * @param value 기본 값
	 * @param fullMoonNight 보름달 밤이면 true
	 * @return 보정 값
	 */
	public static float scale(float value, boolean fullMoonNight) {
		return fullMoonNight ? value * FULL_MOON_SCALE : value;
	}

	/**
	 * 보름달 밤이면 지속 틱을 1.3배로 올립니다.
	 *
	 * @param ticks 기본 틱
	 * @param fullMoonNight 보름달 밤이면 true
	 * @return 보정 틱
	 */
	public static int scaleTicks(int ticks, boolean fullMoonNight) {
		if (!fullMoonNight) {
			return ticks;
		}
		return Math.max(1, Math.round(ticks * FULL_MOON_SCALE));
	}

	/**
	 * 보름달 밤이면 화상 초를 1.3배로 올립니다.
	 *
	 * @param seconds 기본 초
	 * @param fullMoonNight 보름달 밤이면 true
	 * @return 보정 초
	 */
	public static int scaleSeconds(int seconds, boolean fullMoonNight) {
		if (!fullMoonNight) {
			return seconds;
		}
		return Math.max(1, Math.round(seconds * FULL_MOON_SCALE));
	}

	/**
	 * 대상이 전방 부채꼴 안에 있는지 확인합니다.
	 *
	 * @param lookX 시선 X
	 * @param lookY 시선 Y
	 * @param lookZ 시선 Z
	 * @param dx 대상까지 X
	 * @param dy 대상까지 Y
	 * @param dz 대상까지 Z
	 * @param maxDistance 최대 거리
	 * @param minDot 최소 내적
	 * @return 범위와 각도 안이면 true
	 */
	public static boolean inFrontCone(
			double lookX,
			double lookY,
			double lookZ,
			double dx,
			double dy,
			double dz,
			double maxDistance,
			double minDot
	) {
		double distanceSq = dx * dx + dy * dy + dz * dz;
		if (distanceSq <= 0.0001D || distanceSq > maxDistance * maxDistance) {
			return false;
		}
		double distance = Math.sqrt(distanceSq);
		double lookLength = Math.sqrt(lookX * lookX + lookY * lookY + lookZ * lookZ);
		if (lookLength <= 0.0001D) {
			return false;
		}
		double dot = (lookX * dx + lookY * dy + lookZ * dz) / (lookLength * distance);
		return dot >= minDot;
	}
}
