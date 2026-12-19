package net.haeun.witchward.client;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.client.screen.DivinationPopupScreen;
import net.haeun.witchward.network.DivinationNetworking;
import net.haeun.witchward.network.DivinationPopupPayload;

/**
 * 점술 팝업 패킷을 클라이언트에서 받아 화면을 엽니다.
 */
public final class DivinationClientNetworking {
	private DivinationClientNetworking() {
	}

	/**
	 * 팝업 패킷 수신기를 등록합니다.
	 */
	public static void register() {
		boolean registered = ClientPlayNetworking.registerGlobalReceiver(DivinationNetworking.OPEN_POPUP, (client, handler, buf, responseSender) -> {
			DivinationPopupPayload payload = DivinationPopupPayload.read(buf);
			client.execute(() -> client.setScreen(new DivinationPopupScreen(payload)));
		});
		if (!registered) {
			WitchWardMod.LOGGER.warn("Divination popup receiver was already registered");
			return;
		}
		WitchWardMod.LOGGER.info("Registered Witch Ward divination popup receiver");
	}
}
