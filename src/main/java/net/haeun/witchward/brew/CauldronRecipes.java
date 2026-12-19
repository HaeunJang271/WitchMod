package net.haeun.witchward.brew;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 마법 가마솥 조합을 판별합니다.
 * Minecraft 없이 단위 테스트할 수 있습니다.
 */
public final class CauldronRecipes {
	private CauldronRecipes() {
	}

	/**
	 * 가마솥 추출 결과입니다.
	 */
	public enum BrewResult {
		PURIFYING_POTION("purifying_potion"),
		WARD_OIL("ward_oil"),
		MOON_MIST_INCENSE("moon_mist_incense");

		private final String itemPath;

		BrewResult(String itemPath) {
			this.itemPath = itemPath;
		}

		/**
		 * 결과 아이템 경로를 반환합니다.
		 *
		 * @return 아이템 경로
		 */
		public String itemPath() {
			return itemPath;
		}
	}

	/**
	 * 물 단계와 재료로 추출 결과를 찾습니다.
	 *
	 * @param dewLevel 달빛 이슬 단계
	 * @param ingredients 넣은 재료 경로
	 * @return 맞는 조합이 있으면 결과
	 */
	public static Optional<BrewResult> match(int dewLevel, Collection<String> ingredients) {
		if (dewLevel < 1 || ingredients == null) {
			return Optional.empty();
		}
		Map<String, Integer> counts = count(ingredients);
		if (matches(counts, CauldronRules.NIGHT_HERB) && counts.size() == 1) {
			return Optional.of(BrewResult.PURIFYING_POTION);
		}
		if (matches(counts, CauldronRules.FIRE_SHARD, CauldronRules.EARTH_SHARD) && counts.size() == 2) {
			return Optional.of(BrewResult.WARD_OIL);
		}
		if (matches(counts, CauldronRules.AIR_SHARD, CauldronRules.WATER_SHARD) && counts.size() == 2) {
			return Optional.of(BrewResult.MOON_MIST_INCENSE);
		}
		return Optional.empty();
	}

	private static Map<String, Integer> count(Collection<String> ingredients) {
		Map<String, Integer> counts = new HashMap<>();
		for (String ingredient : ingredients) {
			if (ingredient == null || ingredient.isBlank()) {
				continue;
			}
			counts.merge(ingredient, 1, Integer::sum);
		}
		return counts;
	}

	private static boolean matches(Map<String, Integer> counts, String... required) {
		if (counts.size() != required.length) {
			return false;
		}
		for (String itemId : required) {
			if (counts.getOrDefault(itemId, 0) != 1) {
				return false;
			}
		}
		return true;
	}
}
