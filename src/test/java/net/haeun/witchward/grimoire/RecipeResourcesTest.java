package net.haeun.witchward.grimoire;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * 제작대 조합법 JSON과 그리모어 설명 번역이 서로 맞는지 검증합니다.
 */
class RecipeResourcesTest {
	private static final Path RESOURCES = Path.of("src/main/resources");
	private static final String PREFIX = "witch_ward:";

	@Test
	void languagesShareTheSameKeys() throws IOException {
		assertEquals(lang("ko_kr").keySet(), lang("en_us").keySet());
	}

	@Test
	void everyRecipeUsesKnownItemsAndHasDescription() throws IOException {
		JsonObject lang = lang("ko_kr");
		for (Map.Entry<String, JsonObject> entry : recipes().entrySet()) {
			String result = resultOf(entry.getValue());
			assertTrue(lang.has("recipe.witch_ward." + result), entry.getKey());
			List<String> items = new ArrayList<>(ingredientsOf(entry.getValue()));
			items.add(PREFIX + result);
			for (String item : items) {
				if (item.startsWith(PREFIX)) {
					Path model = RESOURCES.resolve("assets/witch_ward/models/item/" + item.substring(PREFIX.length()) + ".json");
					assertTrue(Files.exists(model), entry.getKey() + " uses unknown item " + item);
				}
			}
		}
	}

	@Test
	void shapelessRecipesDoNotCollide() throws IOException {
		Map<List<String>, String> seen = new HashMap<>();
		for (Map.Entry<String, JsonObject> entry : recipes().entrySet()) {
			if (entry.getValue().has("ingredients")) {
				List<String> ingredients = ingredientsOf(entry.getValue()).stream().sorted().toList();
				String other = seen.put(ingredients, entry.getKey());
				assertTrue(other == null, entry.getKey() + " collides with " + other);
			}
		}
	}

	@Test
	void scytheGridMatchesSpec() throws IOException {
		JsonObject scythe = recipes().get("eclipse_scythe.json");
		JsonObject key = scythe.getAsJsonObject("key");
		List<String> rows = new ArrayList<>();
		for (JsonElement row : scythe.getAsJsonArray("pattern")) {
			for (char symbol : row.getAsString().toCharArray()) {
				rows.add(symbol == ' ' ? "" : key.getAsJsonObject(String.valueOf(symbol)).get("item").getAsString());
			}
		}
		assertEquals(List.of(
				"witch_ward:eclipse_core", "witch_ward:ember_core", "witch_ward:forest_heart",
				"minecraft:netherite_ingot", "minecraft:blaze_rod", "witch_ward:air_shard",
				"", "minecraft:blaze_rod", ""
		), rows);
	}

	@Test
	void astralScytheUsesAllBossTrophies() throws IOException {
		List<String> ingredients = ingredientsOf(recipes().get("astral_scythe.json"));
		assertTrue(ingredients.containsAll(List.of(
				"witch_ward:mire_fang", "witch_ward:glacial_sigil", "witch_ward:solar_relic", "witch_ward:eclipse_core"
		)));
	}

	@Test
	void bossesDropTheirTrophies() throws IOException {
		Map<String, String> trophies = Map.of("mire_matriarch", "mire_fang", "boreal_monarch", "glacial_sigil", "solar_pharaoh", "solar_relic");
		for (Map.Entry<String, String> entry : trophies.entrySet()) {
			JsonObject table = read(RESOURCES.resolve("data/witch_ward/loot_tables/entities/" + entry.getKey() + ".json"));
			JsonObject first = table.getAsJsonArray("pools").get(0).getAsJsonObject();
			assertEquals(PREFIX + entry.getValue(), first.getAsJsonArray("entries").get(0).getAsJsonObject().get("name").getAsString());
		}
	}

	@Test
	void newMobsHaveTexturesAndNames() throws IOException {
		JsonObject lang = lang("ko_kr");
		for (String mob : List.of(
				"cinder_imp", "swamp_widow", "frost_revenant", "void_acolyte", "mire_matriarch", "boreal_monarch", "solar_pharaoh"
		)) {
			assertTrue(lang.has("entity.witch_ward." + mob), mob);
			assertTrue(Files.exists(RESOURCES.resolve("assets/witch_ward/textures/entity/" + mob + ".png")), mob);
			assertTrue(Files.exists(RESOURCES.resolve("assets/witch_ward/textures/entity/" + mob + "_glow.png")), mob);
			assertTrue(Files.exists(RESOURCES.resolve("data/witch_ward/loot_tables/entities/" + mob + ".json")), mob);
		}
	}

	private static Map<String, JsonObject> recipes() throws IOException {
		Map<String, JsonObject> recipes = new HashMap<>();
		try (Stream<Path> files = Files.list(RESOURCES.resolve("data/witch_ward/recipes"))) {
			for (Path file : files.toList()) {
				recipes.put(file.getFileName().toString(), read(file));
			}
		}
		assertTrue(recipes.size() > 30);
		return recipes;
	}

	private static String resultOf(JsonObject recipe) {
		String item = recipe.getAsJsonObject("result").get("item").getAsString();
		assertTrue(item.startsWith(PREFIX), item);
		return item.substring(PREFIX.length());
	}

	private static List<String> ingredientsOf(JsonObject recipe) {
		List<String> ids = new ArrayList<>();
		if (recipe.has("ingredients")) {
			recipe.getAsJsonArray("ingredients").forEach(element -> ids.add(idOf(element.getAsJsonObject())));
		} else {
			recipe.getAsJsonObject("key").entrySet().forEach(entry -> ids.add(idOf(entry.getValue().getAsJsonObject())));
		}
		return ids;
	}

	private static String idOf(JsonObject ingredient) {
		return ingredient.has("item") ? ingredient.get("item").getAsString() : "#" + ingredient.get("tag").getAsString();
	}

	private static JsonObject lang(String code) throws IOException {
		return read(RESOURCES.resolve("assets/witch_ward/lang/" + code + ".json"));
	}

	private static JsonObject read(Path file) throws IOException {
		JsonObject json = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
		assertNotNull(json);
		return json;
	}
}
