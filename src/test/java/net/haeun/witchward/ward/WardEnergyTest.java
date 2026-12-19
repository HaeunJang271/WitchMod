package net.haeun.witchward.ward;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * {@link WardEnergy} 계산을 검증합니다.
 */
class WardEnergyTest {
	@Test
	void clampKeepsEnergyInRange() {
		assertEquals(0, WardEnergy.clamp(-8));
		assertEquals(100, WardEnergy.clamp(140));
		assertEquals(42, WardEnergy.clamp(42));
	}

	@Test
	void addShardCapsAtMaximum() {
		assertEquals(20, WardEnergy.addShard(0));
		assertEquals(100, WardEnergy.addShard(90));
		assertEquals(100, WardEnergy.addShard(100));
	}

	@Test
	void addCapsAtMaximum() {
		assertEquals(50, WardEnergy.add(0, 50));
		assertEquals(100, WardEnergy.add(60, 50));
		assertEquals(100, WardEnergy.add(100, 50));
		assertEquals(15, WardEnergy.add(0, 15));
		assertEquals(100, WardEnergy.add(90, 15));
		assertEquals(40, WardEnergy.add(0, WardConstants.OIL_ENERGY_GAIN));
		assertEquals(100, WardEnergy.add(70, WardConstants.OIL_ENERGY_GAIN));
	}

	@Test
	void drainStopsAtZero() {
		assertEquals(0, WardEnergy.drainOne(0));
		assertEquals(4, WardEnergy.drainOne(5));
		assertEquals(2, WardEnergy.drain(5, 3));
		assertEquals(0, WardEnergy.drain(2, 9));
	}

	@Test
	void activeRequiresAtLeastOneEnergy() {
		assertFalse(WardEnergy.isActive(0));
		assertTrue(WardEnergy.isActive(1));
	}
}
