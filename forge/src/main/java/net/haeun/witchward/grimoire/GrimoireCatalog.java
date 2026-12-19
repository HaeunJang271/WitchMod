package net.haeun.witchward.grimoire;

import java.util.Arrays;
import java.util.List;

import net.haeun.witchward.divination.RuneType;
import net.haeun.witchward.divination.TarotCard;

/**
 * 그리모어가 다루는 룬·타로 ID 목록입니다.
 */
public final class GrimoireCatalog {
	private GrimoireCatalog() {
	}

	/**
	 * 전체 룬 ID를 도감 순서로 반환합니다.
	 *
	 * @return 룬 ID 목록
	 */
	public static List<String> runeIds() {
		return Arrays.stream(RuneType.values()).map(RuneType::id).toList();
	}

	/**
	 * 전체 타로 ID를 도감 순서로 반환합니다.
	 *
	 * @return 타로 ID 목록
	 */
	public static List<String> tarotIds() {
		return Arrays.stream(TarotCard.values()).map(TarotCard::id).toList();
	}

	/**
	 * 알려진 룬 ID인지 확인합니다.
	 *
	 * @param id 룬 ID
	 * @return 카탈로그에 있으면 true
	 */
	public static boolean isRune(String id) {
		return id != null && runeIds().contains(id);
	}

	/**
	 * 알려진 타로 ID인지 확인합니다.
	 *
	 * @param id 타로 ID
	 * @return 카탈로그에 있으면 true
	 */
	public static boolean isTarot(String id) {
		return id != null && tarotIds().contains(id);
	}
}
