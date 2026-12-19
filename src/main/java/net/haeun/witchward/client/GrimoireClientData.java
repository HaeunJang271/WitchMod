package net.haeun.witchward.client;

import java.util.Set;

import net.haeun.witchward.grimoire.GrimoireCollection;
import net.haeun.witchward.network.GrimoireSyncPayload;

/**
 * 클라이언트가 들고 있는 그리모어 수집 목록입니다.
 */
public final class GrimoireClientData {
	private static final GrimoireCollection COLLECTION = new GrimoireCollection();

	private GrimoireClientData() {
	}

	/**
	 * 서버에서 받은 수집 목록으로 교체합니다.
	 *
	 * @param payload 동기화 데이터
	 */
	public static void replace(GrimoireSyncPayload payload) {
		COLLECTION.replaceAll(payload.runes(), payload.tarot());
	}

	/**
	 * 현재 클라이언트 수집 기록을 반환합니다.
	 *
	 * @return 수집 기록
	 */
	public static GrimoireCollection collection() {
		return COLLECTION;
	}

	/**
	 * 해금된 룬 ID를 반환합니다.
	 *
	 * @return 룬 ID
	 */
	public static Set<String> runes() {
		return COLLECTION.runes();
	}

	/**
	 * 해금된 타로 ID를 반환합니다.
	 *
	 * @return 타로 ID
	 */
	public static Set<String> tarot() {
		return COLLECTION.tarot();
	}
}
