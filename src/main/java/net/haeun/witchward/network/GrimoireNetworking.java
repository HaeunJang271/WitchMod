package net.haeun.witchward.network;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.grimoire.GrimoireCollection;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

/**
 * 그리모어 수집 동기화와 화면 열기 패킷을 보냅니다.
 */
public final class GrimoireNetworking {
	public static final Identifier SYNC = WitchWardMod.id("grimoire_sync");
	public static final Identifier OPEN = WitchWardMod.id("grimoire_open");

	private GrimoireNetworking() {
	}

	/**
	 * 플레이어의 수집 목록을 클라이언트로 보냅니다.
	 *
	 * @param player 대상 플레이어
	 * @param collection 수집 기록
	 */
	public static void sync(ServerPlayerEntity player, GrimoireCollection collection) {
		if (player == null || collection == null) {
			WitchWardMod.LOGGER.warn("Skipped grimoire sync because player or collection was null");
			return;
		}
		PacketByteBuf buf = PacketByteBufs.create();
		new GrimoireSyncPayload(collection.runes(), collection.tarot()).write(buf);
		ServerPlayNetworking.send(player, SYNC, buf);
		WitchWardMod.LOGGER.debug("Synced grimoire for {}", player.getName().getString());
	}

	/**
	 * 클라이언트에 그리모어 화면을 열라고 알립니다.
	 *
	 * @param player 대상 플레이어
	 */
	public static void open(ServerPlayerEntity player) {
		if (player == null) {
			WitchWardMod.LOGGER.warn("Skipped opening grimoire because player was null");
			return;
		}
		ServerPlayNetworking.send(player, OPEN, PacketByteBufs.create());
	}
}
