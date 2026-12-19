package net.haeun.witchward.network;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.grimoire.GrimoireCollection;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/**
 * 그리모어 수집 동기화와 화면 열기 패킷을 보냅니다.
 */
public final class GrimoireNetworking {
	public static final ResourceLocation SYNC = WitchWardMod.id("grimoire_sync");
	public static final ResourceLocation OPEN = WitchWardMod.id("grimoire_open");

	private GrimoireNetworking() {
	}

	/**
	 * 플레이어의 수집 목록을 클라이언트로 보냅니다.
	 *
	 * @param player 대상 플레이어
	 * @param collection 수집 기록
	 */
	public static void sync(ServerPlayer player, GrimoireCollection collection) {
		if (player == null || collection == null) {
			WitchWardMod.LOGGER.warn("Skipped grimoire sync because player or collection was null");
			return;
		}
		WitchWardNetwork.send(player, new WitchWardNetwork.GrimoireSyncMessage(
				new GrimoireSyncPayload(collection.runes(), collection.tarot())));
		WitchWardMod.LOGGER.debug("Synced grimoire for {}", player.getName().getString());
	}

	/**
	 * 클라이언트에 그리모어 화면을 열라고 알립니다.
	 *
	 * @param player 대상 플레이어
	 */
	public static void open(ServerPlayer player) {
		if (player == null) {
			WitchWardMod.LOGGER.warn("Skipped opening grimoire because player was null");
			return;
		}
		WitchWardNetwork.send(player, new WitchWardNetwork.GrimoireOpenMessage());
	}
}
