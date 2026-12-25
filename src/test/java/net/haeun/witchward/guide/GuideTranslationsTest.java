package net.haeun.witchward.guide;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * 가이드 HUD 문구가 두 언어에 모두 있는지 검증합니다.
 */
class GuideTranslationsTest {
	@Test
	void everyGuideTextIsTranslated() throws IOException {
		List<String> keys = new ArrayList<>(List.of(
				"key.categories.witch_ward",
				"key.witch_ward.guide_hud",
				"guide.witch_ward.count",
				"guide.witch_ward.task_count",
				"guide.witch_ward.free",
				"message.witch_ward.guide.next",
				"message.witch_ward.guide.complete",
				"message.witch_ward.guide.hidden",
				"screen.witch_ward.grimoire.guide_hud.on",
				"screen.witch_ward.grimoire.guide_hud.off",
				"screen.witch_ward.grimoire.guide_hud.tooltip"
		));
		for (GuideStage stage : GuideStage.values()) {
			keys.add(stage.titleKey());
			keys.add(stage.tipKey());
		}
		for (GuideTask task : GuideTask.values()) {
			keys.add(task.translationKey());
		}
		for (String language : List.of("ko_kr", "en_us")) {
			Path file = Path.of("src/main/resources/assets/witch_ward/lang", language + ".json");
			JsonObject texts = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject();
			for (String key : keys) {
				assertTrue(texts.has(key), language + " is missing " + key);
			}
		}
	}
}
