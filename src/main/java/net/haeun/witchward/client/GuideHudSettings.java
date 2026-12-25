package net.haeun.witchward.client;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import net.fabricmc.loader.api.FabricLoader;
import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.guide.GuideHudMode;

/**
 * 가이드 HUD의 표시 방식을 config/witch_ward_hud.properties에 저장합니다.
 */
public final class GuideHudSettings {
	private static final String KEY = "guide_hud";
	private static GuideHudMode mode = GuideHudMode.EXPANDED;
	private static Path path;

	private GuideHudSettings() {
	}

	/**
	 * 설정 폴더에서 표시 방식을 읽습니다.
	 */
	public static void load() {
		load(FabricLoader.getInstance().getConfigDir().resolve("witch_ward_hud.properties"));
	}

	/**
	 * 지정한 파일에서 표시 방식을 읽습니다. 파일이 없으면 펼친 상태로 시작합니다.
	 *
	 * @param file 설정 파일
	 */
	public static void load(Path file) {
		path = file;
		mode = GuideHudMode.EXPANDED;
		if (!Files.exists(file)) {
			return;
		}
		try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
			Properties properties = new Properties();
			properties.load(reader);
			mode = GuideHudMode.fromName(properties.getProperty(KEY));
		} catch (IOException | IllegalArgumentException exception) {
			WitchWardMod.LOGGER.error("Failed to load HUD settings {}", file, exception);
		}
	}

	/** @return 현재 표시 방식 */
	public static GuideHudMode mode() {
		return mode;
	}

	/**
	 * 단축키로 다음 표시 방식으로 바꿉니다.
	 *
	 * @return 바뀐 표시 방식
	 */
	public static GuideHudMode cycle() {
		set(mode.next());
		return mode;
	}

	/**
	 * 그리모어 버튼으로 HUD를 켜거나 끕니다.
	 */
	public static void toggleVisible() {
		set(mode.isVisible() ? GuideHudMode.HIDDEN : GuideHudMode.EXPANDED);
	}

	private static void set(GuideHudMode next) {
		mode = next;
		if (path == null) {
			return;
		}
		Properties properties = new Properties();
		properties.setProperty(KEY, next.name().toLowerCase(java.util.Locale.ROOT));
		try {
			Files.createDirectories(path.toAbsolutePath().getParent());
			try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
				properties.store(writer, "Witch Ward HUD");
			}
		} catch (IOException exception) {
			WitchWardMod.LOGGER.error("Failed to save HUD settings {}", path, exception);
		}
	}
}
