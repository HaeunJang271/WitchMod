package net.haeun.witchward.network;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.haeun.witchward.WitchWardMod;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

/**
 * 점술 팝업 패킷을 서버에서 클라이언트로 보냅니다.
 */
public final class DivinationNetworking {
	public static final Identifier OPEN_POPUP = WitchWardMod.id("open_divination_popup");

	private DivinationNetworking() {
	}

	/**
	 * 플레이어에게 점술 팝업을 엽니다.
	 *
	 * @param player 대상 플레이어
	 * @param payload 팝업 내용
	 */
	public static void sendPopup(ServerPlayerEntity player, DivinationPopupPayload payload) {
		if (player == null || payload == null) {
			WitchWardMod.LOGGER.warn("Skipped divination popup because player or payload was null");
			return;
		}
		PacketByteBuf buf = PacketByteBufs.create();
		payload.write(buf);
		ServerPlayNetworking.send(player, OPEN_POPUP, buf);
		WitchWardMod.LOGGER.debug("Sent divination popup {} to {}", payload.id(), player.getName().getString());
	}
}
