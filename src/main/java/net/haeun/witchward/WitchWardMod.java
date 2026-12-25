package net.haeun.witchward;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.fabricmc.api.ModInitializer;
import net.haeun.witchward.config.WitchWardConfigLoader;
import net.haeun.witchward.event.AnomalyEvents;
import net.haeun.witchward.event.GearEvents;
import net.haeun.witchward.event.GrimoireEvents;
import net.haeun.witchward.event.GuideEvents;
import net.haeun.witchward.event.NightEvents;
import net.haeun.witchward.event.RitualEvents;
import net.haeun.witchward.event.ScytheEvents;
import net.haeun.witchward.event.WardEvents;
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
import net.minecraft.util.Identifier;

/**
 * Witch Ward 모드의 공통 진입점입니다.
 * Step 1에서는 원소 파편과 결계석만 등록하며, 이후 단계는 이벤트 등록만 추가하면 됩니다.
 */
public final class WitchWardMod implements ModInitializer {
	public static final String MOD_ID = "witch_ward";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	/**
	 * 모드 네임스페이스 Identifier를 만듭니다.
	 *
	 * @param path 경로
	 * @return witch_ward 네임스페이스의 Identifier
	 */
	public static Identifier id(String path) {
		return new Identifier(MOD_ID, path);
	}

	/**
	 * 아이템, 블록, 블록 엔티티, 아이템 그룹, 결계 이벤트를 등록합니다.
	 */
	@Override
	public void onInitialize() {
		LOGGER.info("Initializing Witch Ward");
		WitchWardConfigLoader.load();
		ModItems.register();
		ModBlocks.register();
		ModEntities.register();
		ModEnchantments.register();
		ModBlockEntities.register();
		ModFeatures.register();
		ModSpawns.register();
		ModItemGroups.register();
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
	}
}
