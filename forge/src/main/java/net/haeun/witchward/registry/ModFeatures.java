package net.haeun.witchward.registry;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.worldgen.WildAltarFeature;
import net.haeun.witchward.worldgen.WitchCottageFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 구조물 피처를 DeferredRegister로 등록합니다.
 */
public final class ModFeatures {
	public static final DeferredRegister<Feature<?>> FEATURES =
			DeferredRegister.create(ForgeRegistries.FEATURES, WitchWardMod.MOD_ID);

	public static final RegistryObject<Feature<NoneFeatureConfiguration>> WILD_ALTAR = FEATURES.register(
			"wild_altar",
			() -> new WildAltarFeature(NoneFeatureConfiguration.CODEC)
	);
	public static final RegistryObject<Feature<NoneFeatureConfiguration>> WITCH_COTTAGE = FEATURES.register(
			"witch_cottage",
			() -> new WitchCottageFeature(NoneFeatureConfiguration.CODEC)
	);

	private ModFeatures() {
	}

	/**
	 * 피처 DeferredRegister를 모드 버스에 연결합니다.
	 *
	 * @param modBus 모드 이벤트 버스
	 */
	public static void register(IEventBus modBus) {
		FEATURES.register(modBus);
		WitchWardMod.LOGGER.info("Registered Witch Ward worldgen features");
	}
}
