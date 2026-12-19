package net.haeun.witchward.client;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.client.screen.GrimoireScreen;
import net.haeun.witchward.network.GrimoireNetworking;
import net.haeun.witchward.network.GrimoireSyncPayload;

/**
 * 그리모어 동기화와 화면 열기 패킷을 받습니다.
 */
public final class GrimoireClientNetworking {
	private GrimoireClientNetworking() {
	}

	/**
	 * 그리모어 패킷 수신기를 등록합니다.
	 */
	public static void register() {
		boolean syncRegistered = ClientPlayNetworking.registerGlobalReceiver(GrimoireNetworking.SYNC, (client, handler, buf, responseSender) -> {
			GrimoireSyncPayload payload = GrimoireSyncPayload.read(buf);
			client.execute(() -> GrimoireClientData.replace(payload));
		});
		boolean openRegistered = ClientPlayNetworking.registerGlobalReceiver(GrimoireNetworking.OPEN, (client, handler, buf, responseSender) ->
				client.execute(() -> client.setScreen(new GrimoireScreen())));
		if (!syncRegistered || !openRegistered) {
			WitchWardMod.LOGGER.warn("A grimoire packet receiver was already registered");
			return;
		}
		WitchWardMod.LOGGER.info("Registered Witch Ward grimoire packet receivers");
	}
}
