package net.haeun.witchward.grimoire;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * 한 플레이어가 발견한 룬과 타로 ID 모음입니다.
 */
public final class GrimoireCollection {
	private final Set<String> runes = new LinkedHashSet<>();
	private final Set<String> tarot = new LinkedHashSet<>();

	/**
	 * 룬을 해금합니다.
	 *
	 * @param id 룬 ID
	 * @return 처음 해금이면 true
	 */
	public boolean unlockRune(String id) {
		if (!GrimoireCatalog.isRune(id)) {
			return false;
		}
		return runes.add(id);
	}

	/**
	 * 타로를 해금합니다.
	 *
	 * @param id 타로 ID
	 * @return 처음 해금이면 true
	 */
	public boolean unlockTarot(String id) {
		if (!GrimoireCatalog.isTarot(id)) {
			return false;
		}
		return tarot.add(id);
	}

	/**
	 * 룬이 해금되었는지 확인합니다.
	 *
	 * @param id 룬 ID
	 * @return 해금이면 true
	 */
	public boolean hasRune(String id) {
		return runes.contains(id);
	}

	/**
	 * 타로가 해금되었는지 확인합니다.
	 *
	 * @param id 타로 ID
	 * @return 해금이면 true
	 */
	public boolean hasTarot(String id) {
		return tarot.contains(id);
	}

	/**
	 * 해금된 룬 수를 반환합니다.
	 *
	 * @return 해금 수
	 */
	public int runeCount() {
		return runes.size();
	}

	/**
	 * 해금된 타로 수를 반환합니다.
	 *
	 * @return 해금 수
	 */
	public int tarotCount() {
		return tarot.size();
	}

	/**
	 * 해금된 룬 ID 복사본을 반환합니다.
	 *
	 * @return 룬 ID 집합
	 */
	public Set<String> runes() {
		return Set.copyOf(runes);
	}

	/**
	 * 해금된 타로 ID 복사본을 반환합니다.
	 *
	 * @return 타로 ID 집합
	 */
	public Set<String> tarot() {
		return Set.copyOf(tarot);
	}

	/**
	 * 저장된 ID들로 수집 기록을 다시 채웁니다.
	 *
	 * @param runeIds 룬 ID
	 * @param tarotIds 타로 ID
	 */
	public void replaceAll(Iterable<String> runeIds, Iterable<String> tarotIds) {
		runes.clear();
		tarot.clear();
		if (runeIds != null) {
			for (String id : runeIds) {
				unlockRune(id);
			}
		}
		if (tarotIds != null) {
			for (String id : tarotIds) {
				unlockTarot(id);
			}
		}
	}
}
