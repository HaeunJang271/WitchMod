package net.haeun.witchward.item;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * {@link WitchTooltipKeys} 번역 키 생성을 검증합니다.
 */
class WitchTooltipKeysTest {
	@Test
	void buildsEffectUseAndWarnKeys() {
		assertEquals("tooltip.witch_ward.ward_stone", WitchTooltipKeys.effect("ward_stone"));
		assertEquals("tooltip.witch_ward.ward_stone.use", WitchTooltipKeys.use("ward_stone"));
		assertEquals("tooltip.witch_ward.nyx_charm.warn", WitchTooltipKeys.warn("nyx_charm"));
	}
}
