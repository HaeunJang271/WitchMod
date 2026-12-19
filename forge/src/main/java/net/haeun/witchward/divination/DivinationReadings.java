package net.haeun.witchward.divination;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.advancement.WitchAdvancements;
import net.haeun.witchward.grimoire.GrimoireProgress;
import net.haeun.witchward.network.DivinationNetworking;
import net.haeun.witchward.network.DivinationPopupPayload;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/**
 * 룬과 타로 뽑기 결과를 적용하고 메시지를 보냅니다.
 */
public final class DivinationReadings {
	private DivinationReadings() {
	}

	/**
	 * 룬 하나를 뽑아 대상에게 효과를 주고 점괘를 알립니다.
	 *
	 * @param world 서버 월드
	 * @param reader 리딩한 플레이어
	 * @param subject 리딩을 받는 플레이어
	 */
	public static void drawRune(ServerLevel world, ServerPlayer reader, ServerPlayer subject) {
		RuneType rune = RuneType.values()[DivinationRules.pickIndex(world.random.nextInt(RuneType.values().length), RuneType.values().length)];
		GrimoireProgress.unlockRune(reader, rune.id());
		DivinationEffects.applyRune(world, subject, rune);
		announceReader(reader, subject, "message.witch_ward.reading.rune_for");
		Component title = Component.translatable("message.witch_ward.rune.drawn", rune.symbol(), Component.translatable(rune.nameKey()));
		Component body = Component.translatable(rune.fortuneKey());
		Component omen = rune.revealsAnomaly() ? AnomalyForecast.describe(world) : null;
		tellResult(subject, title, body, omen);
		if (reader != subject) {
			tellResult(reader, title, body, omen);
		}
		sendPopups(reader, subject, DivinationPopups.rune(rune, omen));
		WitchAdvancements.grant(reader, "first_rune");
		WitchWardMod.LOGGER.info("Player {} read rune {} for {}", reader.getName().getString(), rune.id(), subject.getName().getString());
	}

	/**
	 * 타로 한 장을 뽑아 대상에게 효과를 주고 해석을 알립니다.
	 *
	 * @param world 서버 월드
	 * @param reader 리딩한 플레이어
	 * @param subject 리딩을 받는 플레이어
	 * @return 역방향이면 true
	 */
	public static boolean drawTarot(ServerLevel world, ServerPlayer reader, ServerPlayer subject) {
		TarotCard card = TarotCard.values()[DivinationRules.pickIndex(world.random.nextInt(TarotCard.values().length), TarotCard.values().length)];
		boolean reversed = world.random.nextBoolean();
		GrimoireProgress.unlockTarot(reader, card.id());
		if (reversed) {
			DivinationEffects.applyReversedTarot(world, subject, card);
		} else {
			DivinationEffects.applyUprightTarot(subject, card);
		}
		announceReader(reader, subject, "message.witch_ward.reading.tarot_for");
		Component orientation = Component.translatable(reversed ? "tarot.witch_ward.reversed" : "tarot.witch_ward.upright");
		Component title = Component.translatable("message.witch_ward.tarot.drawn", Component.translatable(card.nameKey()), orientation);
		Component body = Component.translatable(card.meaningKey(reversed));
		Component omen = card.revealsAnomaly() ? AnomalyForecast.describe(world) : null;
		tellResult(subject, title, body, omen);
		if (reader != subject) {
			tellResult(reader, title, body, omen);
		}
		sendPopups(reader, subject, DivinationPopups.tarot(card, reversed, omen));
		WitchAdvancements.grant(reader, "first_tarot");
		WitchWardMod.LOGGER.info(
				"Player {} read tarot {} {} for {}",
				reader.getName().getString(),
				card.id(),
				reversed ? "reversed" : "upright",
				subject.getName().getString()
		);
		return reversed;
	}

	private static void tellResult(ServerPlayer player, Component title, Component body, Component omen) {
		player.displayClientMessage(title, false);
		player.displayClientMessage(body, false);
		if (omen != null) {
			player.displayClientMessage(omen, false);
		}
	}

	private static void sendPopups(ServerPlayer reader, ServerPlayer subject, DivinationPopupPayload payload) {
		DivinationNetworking.sendPopup(subject, payload);
		if (reader != subject) {
			DivinationNetworking.sendPopup(reader, payload);
		}
	}

	private static void announceReader(ServerPlayer reader, ServerPlayer subject, String key) {
		if (reader != subject) {
			subject.displayClientMessage(Component.translatable(key, reader.getDisplayName()), false);
			reader.displayClientMessage(Component.translatable("message.witch_ward.reading.done", subject.getDisplayName()), true);
		}
	}
}
