package net.haeun.witchward.network;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.guide.GuideProgress;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

/**
 * 가이드 진행 상태 패킷을 보냅니다.
 */
public final class GuideNetworking {
	public static final Identifier SYNC = WitchWardMod.id("guide_sync");

	private GuideNetworking() {
	}

	/**
	 * 플레이어의 가이드 진행 상태를 클라이언트로 보냅니다.
	 *
	 * @param player 대상 플레이어
	 * @param progress 진행 기록
	 */
	public static void sync(ServerPlayerEntity player, GuideProgress progress) {
		PacketByteBuf buf = PacketByteBufs.create();
		new GuideSyncPayload(progress).write(buf);
		ServerPlayNetworking.send(player, SYNC, buf);
	}
}
