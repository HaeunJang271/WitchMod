package net.haeun.witchward.event;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.night.NightHarvest;
import net.haeun.witchward.nyx.NyxBlessing;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * 밤 탐험 재료와 닉스 가호 이벤트를 등록합니다.
 */
public final class NightEvents {
	/**
	 * 블록 파괴, 유리병 사용, 서버 틱을 등록합니다.
	 */
	public void register() {
		PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) ->
				NightHarvest.tryDropHerb(world, player, pos, state));
		UseItemCallback.EVENT.register(NightHarvest::tryCollectDew);
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
				NyxBlessing.tick(player);
			}
		});
		WitchWardMod.LOGGER.info("Registered Witch Ward night exploration events");
	}
}
