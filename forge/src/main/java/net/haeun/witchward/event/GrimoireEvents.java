package net.haeun.witchward.event;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.grimoire.GrimoireProgress;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * 접속 시 그리모어 수집 목록을 동기화합니다.
 */
public final class GrimoireEvents {
	/**
	 * 플레이어 접속 이벤트를 등록합니다.
	 */
	public void register() {
		MinecraftForge.EVENT_BUS.register(this);
		WitchWardMod.LOGGER.info("Registered Witch Ward grimoire events");
	}

	/**
	 * 접속한 플레이어에게 그리모어 수집 목록을 보냅니다.
	 *
	 * @param event 로그인 이벤트
	 */
	@SubscribeEvent
	public void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
		if (event.getEntity() instanceof ServerPlayer player) {
			GrimoireProgress.sync(player);
		}
	}
}
