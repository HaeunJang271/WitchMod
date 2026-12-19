package net.haeun.witchward.grimoire;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * {@link GrimoireCollection} 해금 규칙을 검증합니다.
 */
class GrimoireCollectionTest {
	@Test
	void firstUnlockSucceedsAndRepeatDoesNot() {
		GrimoireCollection collection = new GrimoireCollection();
		assertTrue(collection.unlockRune("fehu"));
		assertFalse(collection.unlockRune("fehu"));
		assertTrue(collection.unlockTarot("fool"));
		assertFalse(collection.unlockTarot("unknown"));
		assertEquals(1, collection.runeCount());
		assertEquals(1, collection.tarotCount());
		assertTrue(collection.hasRune("fehu"));
		assertTrue(collection.hasTarot("fool"));
	}

	@Test
	void catalogContainsEveryRuneAndTarot() {
		assertEquals(24, GrimoireCatalog.runeIds().size());
		assertEquals(78, GrimoireCatalog.tarotIds().size());
		assertTrue(GrimoireCatalog.isRune("othala"));
		assertTrue(GrimoireCatalog.isTarot("wheel"));
		assertFalse(GrimoireCatalog.isRune("fool"));
	}
}
