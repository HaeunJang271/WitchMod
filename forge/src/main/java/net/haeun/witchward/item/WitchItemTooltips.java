package net.haeun.witchward.item;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

/**
 * 기능, 사용법, 주의사항 툴팁을 같은 색 규칙으로 붙입니다.
 */
public final class WitchItemTooltips {
	private WitchItemTooltips() {
	}

	/**
	 * 회색 기능 설명과 보라색 사용법을 추가합니다.
	 *
	 * @param tooltip 툴팁 목록
	 * @param path 아이템 경로
	 */
	public static void addPair(List<Component> tooltip, String path) {
		addEffect(tooltip, WitchTooltipKeys.effect(path));
		addUse(tooltip, WitchTooltipKeys.use(path));
	}

	/**
	 * 회색 기능, 보라색 사용법, 빨간 주의사항을 추가합니다.
	 *
	 * @param tooltip 툴팁 목록
	 * @param path 아이템 경로
	 */
	public static void addPairWithWarn(List<Component> tooltip, String path) {
		addPair(tooltip, path);
		addWarn(tooltip, WitchTooltipKeys.warn(path));
	}

	/**
	 * 회색 기능 설명을 추가합니다.
	 *
	 * @param tooltip 툴팁 목록
	 * @param key 번역 키
	 */
	public static void addEffect(List<Component> tooltip, String key) {
		tooltip.add(Component.translatable(key).withStyle(ChatFormatting.GRAY));
	}

	/**
	 * 보라색 사용법을 추가합니다.
	 *
	 * @param tooltip 툴팁 목록
	 * @param key 번역 키
	 */
	public static void addUse(List<Component> tooltip, String key) {
		tooltip.add(Component.translatable(key).withStyle(ChatFormatting.DARK_PURPLE));
	}

	/**
	 * 빨간 주의사항을 추가합니다.
	 *
	 * @param tooltip 툴팁 목록
	 * @param key 번역 키
	 */
	public static void addWarn(List<Component> tooltip, String key) {
		tooltip.add(Component.translatable(key).withStyle(ChatFormatting.DARK_RED));
	}

	/**
	 * 인자가 있는 회색 기능 설명을 추가합니다.
	 *
	 * @param tooltip 툴팁 목록
	 * @param key 번역 키
	 * @param args 치환 인자
	 */
	public static void addEffect(List<Component> tooltip, String key, Object... args) {
		tooltip.add(Component.translatable(key, args).withStyle(ChatFormatting.GRAY));
	}
}
