package net.haeun.witchward.config;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;

import net.fabricmc.loader.api.FabricLoader;
import net.haeun.witchward.WitchWardMod;

/**
 * config/witch_ward.json을 만들고 읽습니다.
 */
public final class WitchWardConfigLoader {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private WitchWardConfigLoader() {
	}

	/**
	 * 설정 파일을 로드하고 없으면 기본값으로 생성합니다.
	 */
	public static void load() {
		load(FabricLoader.getInstance().getConfigDir().resolve("witch_ward.json"));
	}

	/**
	 * 지정한 경로에서 설정을 로드합니다.
	 *
	 * @param path 설정 파일 경로
	 */
	public static void load(Path path) {
		if (path == null) {
			WitchWardMod.LOGGER.warn("Skipped config load because path was null");
			WitchWardConfig.setCurrent(WitchWardConfig.defaults());
			return;
		}
		try {
			if (!Files.exists(path)) {
				WitchWardConfig created = WitchWardConfig.defaults();
				write(path, created);
				WitchWardConfig.setCurrent(created);
				WitchWardMod.LOGGER.info("Created default config at {}", path);
				return;
			}
			try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
				WitchWardConfig loaded = GSON.fromJson(reader, WitchWardConfig.class);
				WitchWardConfig.setCurrent(loaded);
				WitchWardMod.LOGGER.info("Loaded config from {}", path);
			}
		} catch (IOException | JsonSyntaxException exception) {
			WitchWardMod.LOGGER.error("Failed to load config {}, using defaults", path, exception);
			WitchWardConfig.setCurrent(WitchWardConfig.defaults());
		}
	}

	private static void write(Path path, WitchWardConfig config) throws IOException {
		Path parent = path.getParent();
		if (parent != null) {
			Files.createDirectories(parent);
		}
		try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
			GSON.toJson(config, writer);
		}
	}
}
