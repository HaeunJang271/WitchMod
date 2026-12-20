package net.haeun.witchward.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * 중간 보스 능력치와 기술 주기를 검증합니다.
 */
class MidBossRulesTest {
	@Test
	void midBossStatsAndTimersMatchSpec() {
		assertEquals(90.0D, MidBossRules.WRAITH_HEALTH);
		assertEquals(6.0D, MidBossRules.WRAITH_DAMAGE);
		assertEquals(0.28D, MidBossRules.WRAITH_SPEED);
		assertEquals(0.7F, MidBossRules.WRAITH_WIDTH);
		assertEquals(2.0F, MidBossRules.WRAITH_HEIGHT);
		assertEquals(100, MidBossRules.WRAITH_FIREBALL_TICKS);
		assertEquals(130.0D, MidBossRules.GOLEM_HEALTH);
		assertEquals(12.0D, MidBossRules.GOLEM_ARMOR);
		assertEquals(10.0D, MidBossRules.GOLEM_DAMAGE);
		assertEquals(0.9D, MidBossRules.GOLEM_KNOCKBACK_RESISTANCE);
		assertEquals(0.21D, MidBossRules.GOLEM_SPEED);
		assertEquals(1.2F, MidBossRules.GOLEM_WIDTH);
		assertEquals(2.5F, MidBossRules.GOLEM_HEIGHT);
		assertEquals(160, MidBossRules.GOLEM_SLAM_TICKS);
		assertEquals(60, MidBossRules.GOLEM_SLOWNESS_TICKS);
		assertEquals(2, MidBossRules.WRAITH_WAVE);
		assertEquals(3, MidBossRules.GOLEM_WAVE);
		assertTrue(MidBossRules.isAbilityTick(100, MidBossRules.WRAITH_FIREBALL_TICKS));
		assertFalse(MidBossRules.isAbilityTick(0, MidBossRules.WRAITH_FIREBALL_TICKS));
		assertEquals(1, MidBossRules.shardDropCount(false));
		assertEquals(2, MidBossRules.shardDropCount(true));
		assertTrue(MidBossRules.withinRadius(25.0D, MidBossRules.GOLEM_SLAM_RADIUS));
		assertFalse(MidBossRules.withinRadius(25.1D, MidBossRules.GOLEM_SLAM_RADIUS));
	}
}
