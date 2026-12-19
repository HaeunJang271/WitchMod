package net.haeun.witchward.event;

import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.grimoire.GrimoireProgress;

/**
 * 접속 시 그리모어 수집 목록을 동기화합니다.
 */
public final class GrimoireEvents {
	/**
	 * 플레이어 접속 이벤트를 등록합니다.
	 */
	public void register() {
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> GrimoireProgress.sync(handler.player));
		WitchWardMod.LOGGER.info("Registered Witch Ward grimoire events");
	}
}
