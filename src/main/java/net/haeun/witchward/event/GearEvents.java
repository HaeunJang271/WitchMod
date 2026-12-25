package net.haeun.witchward.event;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.gear.EclipseSunGear;
import net.haeun.witchward.gear.WitchGearEffects;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * 마녀 장비와 태양일식 장비 착용 효과를 주기적으로 갱신합니다.
 */
public final class GearEvents {
	/**
	 * 서버 틱에서 접속 플레이어 장비를 확인합니다.
	 */
	public void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
				WitchGearEffects.tick(player);
				EclipseSunGear.tick(player);
			}
		});
		WitchWardMod.LOGGER.info("Registered Witch Ward gear events");
	}
}
