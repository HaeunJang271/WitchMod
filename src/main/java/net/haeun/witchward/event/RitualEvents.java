package net.haeun.witchward.event;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.ritual.ChalkCandleUse;
import net.haeun.witchward.ritual.CoopRitualManager;
import net.haeun.witchward.ritual.CoopRitualStart;

/**
 * 협동 의식 틱과 월드 언로드를 등록합니다.
 */
public final class RitualEvents {
	/**
	 * 서버 월드 틱에서 진행 중 의식을 갱신합니다.
	 */
	public void register() {
		ServerTickEvents.END_WORLD_TICK.register(CoopRitualManager::tick);
		ServerWorldEvents.UNLOAD.register((server, world) -> CoopRitualManager.onWorldUnload(world));
		ChalkCandleUse.register();
		CoopRitualStart.register();
		WitchWardMod.LOGGER.info("Registered Witch Ward ritual events");
	}
}
