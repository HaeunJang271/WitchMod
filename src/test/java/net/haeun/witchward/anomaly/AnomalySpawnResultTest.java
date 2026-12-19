package net.haeun.witchward.anomaly;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.minecraft.util.math.BlockPos;

/**
 * {@link AnomalySpawnResult} 기록 동작을 검증합니다.
 * BlockPos는 Minecraft 클래스라서, 여기서는 결과 객체 자체만 확인합니다.
 */
class AnomalySpawnResultTest {
	@Test
	void emptyByDefault() {
		AnomalySpawnResult result = new AnomalySpawnResult();
		assertTrue(result.isEmpty());
	}

	@Test
	void storesSpawnedMobAndPosition() {
		AnomalySpawnResult result = new AnomalySpawnResult();
		UUID id = UUID.randomUUID();
		result.add(id, new BlockPos(10, 64, -4));
		assertFalse(result.isEmpty());
		assertEquals(1, result.getMobIds().size());
		assertEquals(id, result.getMobIds().get(0));
		assertEquals(new BlockPos(10, 64, -4), result.getPositions().get(0));
	}
}
