package net.haeun.witchward.network;

import net.haeun.witchward.guide.GuideProgress;
import net.minecraft.server.level.ServerPlayer;

/**
 * 가이드 진행 상태 패킷을 보냅니다.
 */
public final class GuideNetworking {
	private GuideNetworking() {
	}

	/**
	 * 플레이어의 가이드 진행 상태를 클라이언트로 보냅니다.
	 *
	 * @param player 대상 플레이어
	 * @param progress 진행 기록
	 */
	public static void sync(ServerPlayer player, GuideProgress progress) {
		WitchWardNetwork.send(player, new WitchWardNetwork.GuideSyncMessage(new GuideSyncPayload(progress)));
	}
}
