package net.haeun.witchward.ritual;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 제단 공물 조합을 순서와 상관없이 비교합니다.
 */
public final class AltarRitualMatcher {
	private AltarRitualMatcher() {
	}

	/**
	 * 올려진 아이템과 레시피 재료가 정확히 일치하는지 확인합니다.
	 *
	 * @param offered 제단에 올려진 아이템 ID
	 * @param required 레시피 재료 ID
	 * @return 구성과 개수가 같으면 true
	 */
	public static boolean matches(List<String> offered, List<String> required) {
		if (offered == null || required == null || offered.size() != required.size()) {
			return false;
		}
		List<String> left = new ArrayList<>(offered);
		List<String> right = new ArrayList<>(required);
		Collections.sort(left);
		Collections.sort(right);
		return left.equals(right);
	}
}
