package net.haeun.witchward.ability;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.UUID;

import org.junit.jupiter.api.Test;

/**
 * {@link AbilityCooldowns}의 만료, 단축, 플레이어 분리를 검증합니다.
 */
class AbilityCooldownsTest {
	private final AbilityCooldowns cooldowns = new AbilityCooldowns();
	private final UUID player = new UUID(0L, 1L);

	@Test
	void countsDownPerPlayer() {
		cooldowns.start(player, 1000L, 70);
		assertEquals(70, cooldowns.remaining(player, 1000L));
		assertEquals(1, cooldowns.remaining(player, 1069L));
		assertEquals(0, cooldowns.remaining(new UUID(0L, 2L), 1000L));
		assertEquals(0, cooldowns.remaining(player, 1070L));
	}

	@Test
	void reduceCutsFractionOfFullCooldown() {
		cooldowns.start(player, 0L, 200);
		cooldowns.reduce(player, 0.15F);
		assertEquals(170, cooldowns.remaining(player, 0L));
		cooldowns.reduce(player, 0.15F);
		assertEquals(140, cooldowns.remaining(player, 0L));
	}

	@Test
	void ignoresEntryLeftFromAnotherWorld() {
		cooldowns.start(player, 1_000_000L, 200);
		assertEquals(0, cooldowns.remaining(player, 50L));
	}

	@Test
	void formatsSeconds() {
		assertEquals("3.5", AbilityCooldowns.seconds(70));
	}
}
