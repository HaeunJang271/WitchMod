package net.haeun.witchward.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * {@link WitchWardConfig} 기본값과 범위 보정을 검증합니다.
 */
class WitchWardConfigTest {
	@Test
	void defaultsMatchRequestedValues() {
		WitchWardConfig config = WitchWardConfig.defaults();
		assertEquals(3, config.anomalyIntervalDays);
		assertTrue(config.anomalyEnabled);
		assertEquals(24, config.wardRadius);
		assertEquals(1, config.wardDrainPer5Min);
		assertEquals(30, config.broomFuelPerShard);
		assertEquals(2.0D, config.fullMoonBonusMultiplier, 0.0001D);
		assertEquals(72000L, config.anomalyCycleTicks());
	}

	@Test
	void clampKeepsValuesInRange() {
		WitchWardConfig config = new WitchWardConfig();
		config.anomalyIntervalDays = 0;
		config.wardRadius = 100;
		config.wardDrainPer5Min = -4;
		config.broomFuelPerShard = 0;
		config.fullMoonBonusMultiplier = 0.2D;
		config.clamp();
		assertEquals(1, config.anomalyIntervalDays);
		assertEquals(64, config.wardRadius);
		assertEquals(0, config.wardDrainPer5Min);
		assertEquals(1, config.broomFuelPerShard);
		assertEquals(1.0D, config.fullMoonBonusMultiplier, 0.0001D);
		assertEquals(2, config.scaleFullMoon(2));
		assertEquals(4, WitchWardConfig.defaults().scaleFullMoon(2));
	}
}
