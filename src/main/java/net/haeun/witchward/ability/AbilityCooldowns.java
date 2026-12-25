package net.haeun.witchward.ability;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * 바닐라 아이템 쿨다운과 따로 돌아가는 플레이어별 기술 쿨다운입니다.
 * 한 아이템에 재사용 대기시간이 다른 기술이 둘 이상 있을 때 사용합니다.
 */
public final class AbilityCooldowns {
	public static final AbilityCooldowns SCYTHE_SLASH = new AbilityCooldowns();
	public static final AbilityCooldowns SCYTHE_SWEEP = new AbilityCooldowns();
	public static final AbilityCooldowns WAND_ULTIMATE = new AbilityCooldowns();
	public static final AbilityCooldowns STAFF_BIND = new AbilityCooldowns();
	public static final AbilityCooldowns STAFF_BURST = new AbilityCooldowns();

	private final Map<UUID, Entry> entries = new HashMap<>();

	/**
	 * 쿨다운을 시작합니다.
	 *
	 * @param playerId 플레이어 UUID
	 * @param now 현재 게임 시간
	 * @param ticks 쿨다운 틱
	 */
	public void start(UUID playerId, long now, int ticks) {
		entries.put(playerId, new Entry(now + ticks, ticks));
	}

	/**
	 * 남은 쿨다운을 반환합니다.
	 * 다른 월드에서 남은 기록처럼 전체 길이보다 긴 값은 만료로 봅니다.
	 *
	 * @param playerId 플레이어 UUID
	 * @param now 현재 게임 시간
	 * @return 남은 틱, 준비됐으면 0
	 */
	public int remaining(UUID playerId, long now) {
		Entry entry = entries.get(playerId);
		if (entry == null) {
			return 0;
		}
		long left = entry.readyAt() - now;
		if (left <= 0L || left > entry.total()) {
			entries.remove(playerId);
			return 0;
		}
		return (int) left;
	}

	/**
	 * 전체 쿨다운의 일정 비율만큼 남은 시간을 줄입니다.
	 *
	 * @param playerId 플레이어 UUID
	 * @param fraction 줄일 비율
	 */
	public void reduce(UUID playerId, float fraction) {
		entries.computeIfPresent(playerId, (id, entry) ->
				new Entry(entry.readyAt() - Math.round(entry.total() * fraction), entry.total()));
	}

	/**
	 * 남은 틱을 소수 첫째 자리 초로 표시합니다.
	 *
	 * @param ticks 틱
	 * @return 초 문자열
	 */
	public static String seconds(int ticks) {
		return String.format(Locale.ROOT, "%.1f", ticks / 20.0F);
	}

	private record Entry(long readyAt, int total) {
	}
}
