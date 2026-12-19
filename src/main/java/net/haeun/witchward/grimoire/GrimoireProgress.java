package net.haeun.witchward.grimoire;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.network.GrimoireNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;

/**
 * 점술 결과를 그리모어에 기록하고 클라이언트와 맞춥니다.
 */
public final class GrimoireProgress {
	private GrimoireProgress() {
	}

	/**
	 * 플레이어 수집 기록을 반환하고 클라이언트로 동기화합니다.
	 *
	 * @param player 플레이어
	 * @return 수집 기록
	 */
	public static GrimoireCollection collection(ServerPlayerEntity player) {
		ServerWorld world = player.getServerWorld();
		return GrimoireState.get(world).collection(player.getUuid());
	}

	/**
	 * 접속한 플레이어에게 수집 목록을 보냅니다.
	 *
	 * @param player 플레이어
	 */
	public static void sync(ServerPlayerEntity player) {
		GrimoireNetworking.sync(player, collection(player));
	}

	/**
	 * 뽑힌 룬을 기록하고 처음이면 알립니다.
	 *
	 * @param player 룬을 뽑은 플레이어
	 * @param runeId 룬 ID
	 */
	public static void unlockRune(ServerPlayerEntity player, String runeId) {
		unlock(player, runeId, true);
	}

	/**
	 * 뽑힌 타로를 기록하고 처음이면 알립니다.
	 *
	 * @param player 타로를 뽑은 플레이어
	 * @param tarotId 타로 ID
	 */
	public static void unlockTarot(ServerPlayerEntity player, String tarotId) {
		unlock(player, tarotId, false);
	}

	/**
	 * 그리모어를 열고 최신 수집 목록을 보냅니다.
	 *
	 * @param player 플레이어
	 */
	public static void open(ServerPlayerEntity player) {
		sync(player);
		GrimoireNetworking.open(player);
		WitchWardMod.LOGGER.info("Opened grimoire for {}", player.getName().getString());
	}

	private static void unlock(ServerPlayerEntity player, String id, boolean rune) {
		GrimoireState state = GrimoireState.get(player.getServerWorld());
		GrimoireCollection collection = state.collection(player.getUuid());
		boolean first = rune ? collection.unlockRune(id) : collection.unlockTarot(id);
		if ((!rune && !GrimoireCatalog.isTarot(id)) || (rune && !GrimoireCatalog.isRune(id))) {
			WitchWardMod.LOGGER.warn("Ignored unknown grimoire id {}", id);
			return;
		}
		if (first) {
			state.markDirty();
			player.sendMessage(Text.translatable("message.witch_ward.grimoire.unlocked"), false);
			WitchWardMod.LOGGER.info("Player {} unlocked {} {}", player.getName().getString(), rune ? "rune" : "tarot", id);
		}
		GrimoireNetworking.sync(player, collection);
	}
}
