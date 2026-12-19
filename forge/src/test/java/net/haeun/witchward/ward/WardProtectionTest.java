package net.haeun.witchward.ward;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * {@link WardProtection} 반경 판정을 검증합니다.
 */
class WardProtectionTest {
	@Test
	void centerIsInsideRadius() {
		assertTrue(WardProtection.isInside(0, 64, 0, 0.5D, 64.5D, 0.5D, 24));
	}

	@Test
	void edgeIsInsideRadius() {
		assertTrue(WardProtection.isInside(0, 64, 0, 24.5D, 64.5D, 0.5D, 24));
	}

	@Test
	void outsideRadiusIsRejected() {
		assertFalse(WardProtection.isInside(0, 64, 0, 25.0D, 64.5D, 0.5D, 24));
	}
}
