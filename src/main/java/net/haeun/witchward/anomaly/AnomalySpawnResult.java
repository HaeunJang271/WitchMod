package net.haeun.witchward.anomaly;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import net.minecraft.util.math.BlockPos;

/**
 * 이변 웨이브 소환 결과입니다.
 */
public final class AnomalySpawnResult {
	private final List<UUID> mobIds = new ArrayList<>();
	private final List<BlockPos> positions = new ArrayList<>();

	/**
	 * 소환된 몹과 위치를 기록합니다.
	 *
	 * @param mobId 몹 UUID
	 * @param pos 소환 위치
	 */
	public void add(UUID mobId, BlockPos pos) {
		mobIds.add(mobId);
		positions.add(pos.toImmutable());
	}

	/**
	 * 한 마리도 소환되지 않았는지 확인합니다.
	 *
	 * @return 비어 있으면 true
	 */
	public boolean isEmpty() {
		return mobIds.isEmpty();
	}

	/**
	 * 소환된 몹 UUID 목록을 반환합니다.
	 *
	 * @return UUID 목록
	 */
	public List<UUID> getMobIds() {
		return Collections.unmodifiableList(mobIds);
	}

	/**
	 * 소환 위치 목록을 반환합니다.
	 *
	 * @return 위치 목록
	 */
	public List<BlockPos> getPositions() {
		return Collections.unmodifiableList(positions);
	}
}
