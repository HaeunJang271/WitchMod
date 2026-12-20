package net.haeun.witchward.registry;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.worldgen.WildAltarFeature;
import net.haeun.witchward.worldgen.WitchCottageFeature;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.world.biome.BiomeKeys;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.PlacedFeature;

/**
 * 구조물 피처와 바이옴 생성을 등록합니다.
 */
public final class ModFeatures {
	public static final Feature<DefaultFeatureConfig> WILD_ALTAR = Registry.register(
			Registries.FEATURE,
			WitchWardMod.id("wild_altar"),
			new WildAltarFeature(DefaultFeatureConfig.CODEC)
	);
	public static final Feature<DefaultFeatureConfig> WITCH_COTTAGE = Registry.register(
			Registries.FEATURE,
			WitchWardMod.id("witch_cottage"),
			new WitchCottageFeature(DefaultFeatureConfig.CODEC)
	);

	private ModFeatures() {
	}

	/**
	 * 피처를 등록하고 지정 바이옴에 연결합니다.
	 */
	public static void register() {
		RegistryKey<PlacedFeature> wildAltar = RegistryKey.of(RegistryKeys.PLACED_FEATURE, WitchWardMod.id("wild_altar"));
		RegistryKey<PlacedFeature> cottage = RegistryKey.of(RegistryKeys.PLACED_FEATURE, WitchWardMod.id("witch_cottage"));
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(
						BiomeKeys.DARK_FOREST,
						BiomeKeys.SWAMP,
						BiomeKeys.MANGROVE_SWAMP,
						BiomeKeys.TAIGA
				),
				GenerationStep.Feature.SURFACE_STRUCTURES,
				wildAltar
		);
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(BiomeKeys.DARK_FOREST, BiomeKeys.SWAMP),
				GenerationStep.Feature.SURFACE_STRUCTURES,
				cottage
		);
		WitchWardMod.LOGGER.info("Registered Witch Ward worldgen features");
	}
}
