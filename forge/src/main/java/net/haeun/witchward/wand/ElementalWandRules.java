package net.haeun.witchward.wand;

import net.haeun.witchward.item.ElementType;

/**
 * 원소 지팡이의 쿨다운, 보름달·등급 보정, 전방 판정, 궁극기 수치를 계산합니다.
 * Minecraft 없이 단위 테스트할 수 있습니다.
 */
public final class ElementalWandRules {
	public static final String NBT_KEY = "element";
	public static final float FIRE_SPEED = 2.4F;
	public static final float FIRE_DAMAGE = 9.0F;
	public static final int FIRE_SECONDS = 5;
	public static final int FIRE_COOLDOWN = 20;
	public static final int WATER_COOLDOWN = 28;
	public static final int AIR_COOLDOWN = 28;
	public static final int EARTH_COOLDOWN = 40;
	public static final float WATER_DAMAGE = 5.0F;
	public static final double WATER_RANGE = 7.0D;
	public static final double EARTH_RANGE = 12.0D;
	public static final double WATER_MIN_DOT = 0.45D;
	public static final int WATER_SLOW_TICKS = 60;
	public static final int WATER_SLOW_AMPLIFIER = 1;
	public static final double AIR_DASH = 1.6D;
	public static final int AIR_SLOW_FALL_TICKS = 100;
	public static final int EARTH_EFFECT_TICKS = 80;
	public static final int EARTH_SLOW_AMPLIFIER = 3;
	public static final float EARTH_DAMAGE = 7.0F;
	public static final float FULL_MOON_SCALE = 1.3F;
	public static final float FULL_MOON_COOLDOWN_SCALE = 0.8F;

	/** Shift+우클릭을 이만큼 누르면 궁극기가 나가고, 더 짧게 떼면 원소가 바뀝니다. */
	public static final int ULTIMATE_CHARGE_TICKS = 10;
	public static final int ULTIMATE_COOLDOWN = 160;
	public static final double ULTIMATE_RADIUS = 6.0D;
	public static final float ULTIMATE_FIRE_DAMAGE = 14.0F;
	public static final int ULTIMATE_FIRE_SECONDS = 8;
	public static final double ULTIMATE_FIRE_KNOCKBACK = 1.0D;
	public static final float ULTIMATE_WATER_DAMAGE = 9.0F;
	public static final int ULTIMATE_WATER_REGEN_TICKS = 120;
	public static final int ULTIMATE_WATER_SLOW_TICKS = 120;
	public static final float ULTIMATE_AIR_DAMAGE = 6.0F;
	public static final double ULTIMATE_AIR_KNOCKBACK = 2.6D;
	public static final double ULTIMATE_AIR_DASH = 2.2D;
	public static final int ULTIMATE_AIR_SPEED_TICKS = 160;
	public static final float ULTIMATE_EARTH_DAMAGE = 11.0F;
	public static final double ULTIMATE_EARTH_LIFT = 0.95D;
	public static final int ULTIMATE_EARTH_RESISTANCE_TICKS = 160;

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
	 * 보름달과 지팡이 등급을 모두 반영한 단타 쿨다운을 반환합니다.
	 *
	 * @param element 원소
	 * @param fullMoonNight 보름달 밤이면 true
	 * @param tier 지팡이 등급
	 * @return 보정된 쿨다운
	 */
	public static int cooldownTicks(ElementType element, boolean fullMoonNight, WandTier tier) {
		return tier.cooldown(cooldownTicks(element, fullMoonNight));
	}

	/**
	 * 보름달과 지팡이 등급을 모두 반영한 피해량을 반환합니다.
	 *
	 * @param base 기본 피해
	 * @param fullMoonNight 보름달 밤이면 true
	 * @param tier 지팡이 등급
	 * @return 보정 피해
	 */
	public static float damage(float base, boolean fullMoonNight, WandTier tier) {
		return tier.damage(scale(base, fullMoonNight));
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
