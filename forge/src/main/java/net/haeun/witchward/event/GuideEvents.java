package net.haeun.witchward.event;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.guide.GuideTracker;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * 접속과 서버 틱에서 가이드 진행을 갱신합니다.
 */
public final class GuideEvents {
	/**
	 * 접속과 서버 틱 이벤트를 등록합니다.
	 */
	public void register() {
		MinecraftForge.EVENT_BUS.register(this);
		WitchWardMod.LOGGER.info("Registered Witch Ward guide events");
	}

	/**
	 * 접속한 플레이어에게 가이드 진행 상태를 보냅니다.
	 *
	 * @param event 로그인 이벤트
	 */
	@SubscribeEvent
	public void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
		if (event.getEntity() instanceof ServerPlayer player) {
			GuideTracker.onJoin(player);
		}
	}

	/**
	 * 서버 틱에서 가이드 진행을 확인합니다.
	 *
	 * @param event 서버 틱 이벤트
	 */
	@SubscribeEvent
	public void onServerTick(TickEvent.ServerTickEvent event) {
		if (event.phase == TickEvent.Phase.END) {
			event.getServer().getPlayerList().getPlayers().forEach(GuideTracker::tick);
		}
	}
}
