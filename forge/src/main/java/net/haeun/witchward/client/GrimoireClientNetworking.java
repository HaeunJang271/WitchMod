package net.haeun.witchward.client;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.client.screen.GrimoireScreen;
import net.haeun.witchward.network.GrimoireSyncPayload;
import net.minecraft.client.Minecraft;

/**
 * 그리모어 동기화와 화면 열기 패킷을 받습니다.
 */
public final class GrimoireClientNetworking {
	private GrimoireClientNetworking() {
	}

	/**
	 * 그리모어 패킷 수신기를 등록합니다. Forge에서는 채널 등록이 수신을 대신합니다.
	 */
	public static void register() {
		WitchWardMod.LOGGER.info("Registered Witch Ward grimoire packet receivers");
	}

	/**
	 * 클라이언트 수집 목록을 갱신합니다.
	 *
	 * @param payload 수집 목록
	 */
	public static void apply(GrimoireSyncPayload payload) {
		GrimoireClientData.replace(payload);
	}

	/**
	 * 그리모어 화면을 엽니다.
	 */
	public static void openScreen() {
		Minecraft.getInstance().setScreen(new GrimoireScreen());
	}
}
