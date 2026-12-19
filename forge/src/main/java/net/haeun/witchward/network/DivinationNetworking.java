package net.haeun.witchward.network;

import net.haeun.witchward.WitchWardMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/**
 * 점술 팝업 패킷을 서버에서 클라이언트로 보냅니다.
 */
public final class DivinationNetworking {
	public static final ResourceLocation OPEN_POPUP = WitchWardMod.id("open_divination_popup");

	private DivinationNetworking() {
	}

	/**
	 * 플레이어에게 점술 팝업을 엽니다.
	 *
	 * @param player 대상 플레이어
	 * @param payload 팝업 내용
	 */
	public static void sendPopup(ServerPlayer player, DivinationPopupPayload payload) {
		if (player == null || payload == null) {
			WitchWardMod.LOGGER.warn("Skipped divination popup because player or payload was null");
			return;
		}
		WitchWardNetwork.send(player, new WitchWardNetwork.DivinationPopupMessage(payload));
		WitchWardMod.LOGGER.debug("Sent divination popup {} to {}", payload.id(), player.getName().getString());
	}
}
