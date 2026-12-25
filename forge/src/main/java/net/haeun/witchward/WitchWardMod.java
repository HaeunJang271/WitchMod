package net.haeun.witchward;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.haeun.witchward.config.WitchWardConfigLoader;
import net.haeun.witchward.event.AnomalyEvents;
import net.haeun.witchward.event.GearEvents;
import net.haeun.witchward.event.GrimoireEvents;
import net.haeun.witchward.event.GuideEvents;
import net.haeun.witchward.event.NightEvents;
import net.haeun.witchward.event.RitualEvents;
import net.haeun.witchward.event.ScytheEvents;
import net.haeun.witchward.event.WardEvents;
import net.haeun.witchward.network.WitchWardNetwork;
import net.haeun.witchward.registry.ModBlockEntities;
import net.haeun.witchward.registry.ModBlocks;
import net.haeun.witchward.registry.ModEnchantments;
import net.haeun.witchward.registry.ModEntities;
import net.haeun.witchward.registry.ModFeatures;
import net.haeun.witchward.registry.ModItemGroups;
import net.haeun.witchward.registry.ModItems;
import net.haeun.witchward.registry.ModSpawns;
import net.haeun.witchward.ritual.AltarRitualRegistry;
import net.haeun.witchward.ward.WardStoneTracker;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.RegisterEvent;

/**
 * Witch Ward Forge 공통 진입점입니다.
 */
@Mod(WitchWardMod.MOD_ID)
public final class WitchWardMod {
	public static final String MOD_ID = "witch_ward";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	/**
	 * 모드 네임스페이스 ResourceLocation을 만듭니다.
	 *
	 * @param path 경로
	 * @return witch_ward 네임스페이스의 ResourceLocation
	 */
	public static ResourceLocation id(String path) {
		return new ResourceLocation(MOD_ID, path);
	}

	/**
	 * Forge 모드 버스에 등록과 공통 설정을 연결합니다.
	 *
	 * @param context 모드 로딩 문맥
	 */
	public WitchWardMod(FMLJavaModLoadingContext context) {
		LOGGER.info("Initializing Witch Ward");
		IEventBus modBus = context.getModEventBus();
		modBus.addListener(this::onRegister);
		modBus.addListener(this::onCommonSetup);
		modBus.addListener(ModEntities::onAttributeCreation);
		modBus.addListener(ModSpawns::onSpawnPlacement);
		ModFeatures.register(modBus);
	}

	private void onRegister(RegisterEvent event) {
		ModBlocks.register(event);
		ModItems.register(event);
		ModBlockEntities.register(event);
		ModEntities.register(event);
		ModEnchantments.register(event);
		ModItemGroups.register(event);
	}

	private void onCommonSetup(FMLCommonSetupEvent event) {
		event.enqueueWork(() -> {
			WitchWardConfigLoader.load();
			WitchWardNetwork.register();
			AltarRitualRegistry.registerDefaults();
			new WardEvents(WardStoneTracker.getInstance()).register();
			new AnomalyEvents().register();
			new NightEvents().register();
			new GrimoireEvents().register();
			new GuideEvents().register();
			new RitualEvents().register();
			new GearEvents().register();
			new ScytheEvents().register();
			LOGGER.info("Witch Ward initialized");
		});
	}
}
