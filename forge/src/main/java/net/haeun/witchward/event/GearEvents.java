package net.haeun.witchward.event;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.gear.EclipseSunGear;
import net.haeun.witchward.gear.WitchGearEffects;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * 마녀 장비 착용 효과를 주기적으로 갱신합니다.
 */
public final class GearEvents {
	/**
	 * 서버 틱에서 접속 플레이어 장비를 확인합니다.
	 */
	public void register() {
		MinecraftForge.EVENT_BUS.register(this);
		WitchWardMod.LOGGER.info("Registered Witch Ward gear events");
	}

	/**
	 * 서버 틱마다 접속 플레이어의 마녀 장비를 확인합니다.
	 *
	 * @param event 서버 틱 이벤트
	 */
	@SubscribeEvent
	public void onServerTick(TickEvent.ServerTickEvent event) {
		if (event.phase != TickEvent.Phase.END) {
			return;
		}
		for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
			WitchGearEffects.tick(player);
			EclipseSunGear.tick(player);
		}
	}
}
