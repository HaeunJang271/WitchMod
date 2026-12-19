package net.haeun.witchward.client;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.client.screen.DivinationPopupScreen;
import net.haeun.witchward.network.DivinationPopupPayload;
import net.minecraft.client.Minecraft;

/**
 * 점술 팝업 패킷을 클라이언트에서 받아 화면을 엽니다.
 */
public final class DivinationClientNetworking {
	private DivinationClientNetworking() {
	}

	/**
	 * 팝업 패킷 수신기를 등록합니다. Forge에서는 채널 등록이 수신을 대신합니다.
	 */
	public static void register() {
		WitchWardMod.LOGGER.info("Registered Witch Ward divination popup receiver");
	}

	/**
	 * 점술 팝업 화면을 엽니다.
	 *
	 * @param payload 팝업 내용
	 */
	public static void open(DivinationPopupPayload payload) {
		Minecraft.getInstance().setScreen(new DivinationPopupScreen(payload));
	}
}
