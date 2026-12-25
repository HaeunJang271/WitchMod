package net.haeun.witchward.client;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import net.haeun.witchward.guide.GuideHudMode;

/**
 * 가이드 HUD 표시 방식이 파일에 저장되는지 검증합니다.
 */
class GuideHudSettingsTest {
	@Test
	void remembersTheMode(@TempDir Path folder) {
		Path file = folder.resolve("config").resolve("hud.properties");
		GuideHudSettings.load(file);
		assertEquals(GuideHudMode.EXPANDED, GuideHudSettings.mode());
		assertEquals(GuideHudMode.COLLAPSED, GuideHudSettings.cycle());
		GuideHudSettings.load(file);
		assertEquals(GuideHudMode.COLLAPSED, GuideHudSettings.mode());
		GuideHudSettings.toggleVisible();
		GuideHudSettings.load(file);
		assertEquals(GuideHudMode.HIDDEN, GuideHudSettings.mode());
		GuideHudSettings.toggleVisible();
		assertEquals(GuideHudMode.EXPANDED, GuideHudSettings.mode());
	}
}
