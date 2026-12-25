package net.haeun.witchward.event;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.guide.GuideTracker;

/**
 * 접속과 서버 틱에서 가이드 진행을 갱신합니다.
 */
public final class GuideEvents {
	/**
	 * 접속과 서버 틱 이벤트를 등록합니다.
	 */
	public void register() {
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> GuideTracker.onJoin(handler.player));
		ServerTickEvents.END_SERVER_TICK.register(server -> server.getPlayerManager().getPlayerList().forEach(GuideTracker::tick));
		WitchWardMod.LOGGER.info("Registered Witch Ward guide events");
	}
}
