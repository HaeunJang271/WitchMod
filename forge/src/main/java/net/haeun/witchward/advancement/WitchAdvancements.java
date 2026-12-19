package net.haeun.witchward.advancement;

import java.util.Set;
import java.util.UUID;

import net.haeun.witchward.WitchWardMod;
import net.minecraft.advancements.Advancement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/**
 * 코드로만 달성되는 도전과제를 지급합니다.
 */
public final class WitchAdvancements {
	private WitchAdvancements() {
	}

	/**
	 * 지정한 도전과제의 granted 조건을 달성 처리합니다.
	 *
	 * @param player 플레이어
	 * @param path 도전과제 경로
	 */
	public static void grant(ServerPlayer player, String path) {
		if (player == null || path == null || path.isBlank()) {
			WitchWardMod.LOGGER.warn("Skipped advancement grant because player or path was missing");
			return;
		}
		ResourceLocation id = WitchWardMod.id(path);
		Advancement advancement = player.server.getAdvancements().getAdvancement(id);
		if (advancement == null) {
			WitchWardMod.LOGGER.warn("Missing advancement {}", id);
			return;
		}
		if (player.getAdvancements().getOrStartProgress(advancement).isDone()) {
			return;
		}
		player.getAdvancements().award(advancement, "granted");
		WitchWardMod.LOGGER.debug("Granted advancement {} to {}", id, player.getName().getString());
	}

	/**
	 * 참가자들에게 같은 도전과제를 지급합니다.
	 *
	 * @param world 서버 월드
	 * @param participantIds 참가자 UUID
	 * @param path 도전과제 경로
	 */
	public static void grantParticipants(ServerLevel world, Set<UUID> participantIds, String path) {
		if (world == null || participantIds == null) {
			WitchWardMod.LOGGER.warn("Skipped participant advancement grant because world or ids were missing");
			return;
		}
		for (ServerPlayer player : world.players()) {
			if (participantIds.contains(player.getUUID())) {
				grant(player, path);
			}
		}
	}
}
