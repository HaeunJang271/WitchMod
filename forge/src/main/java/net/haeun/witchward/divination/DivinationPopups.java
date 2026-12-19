package net.haeun.witchward.divination;

import net.haeun.witchward.network.DivinationPopupPayload;
import net.minecraft.network.chat.Component;

/**
 * 점술 결과를 팝업 패킷 데이터로 만듭니다.
 */
public final class DivinationPopups {
	private DivinationPopups() {
	}

	/**
	 * 룬 결과를 팝업 데이터로 만듭니다.
	 *
	 * @param rune 뽑힌 룬
	 * @param omen 이변 예보, 없으면 null
	 * @return 팝업 데이터
	 */
	public static DivinationPopupPayload rune(RuneType rune, Component omen) {
		Component title = Component.translatable("message.witch_ward.rune.drawn", rune.symbol(), Component.translatable(rune.nameKey()));
		Component body = Component.translatable(rune.readingKey());
		return new DivinationPopupPayload(
				false,
				rune.id(),
				false,
				DivinationPopupPayload.toJson(title),
				DivinationPopupPayload.toJson(body),
				DivinationPopupPayload.toJson(omen)
		);
	}

	/**
	 * 타로 결과를 팝업 데이터로 만듭니다.
	 *
	 * @param card 뽑힌 카드
	 * @param reversed 역방향이면 true
	 * @param omen 이변 예보, 없으면 null
	 * @return 팝업 데이터
	 */
	public static DivinationPopupPayload tarot(TarotCard card, boolean reversed, Component omen) {
		Component orientation = Component.translatable(reversed ? "tarot.witch_ward.reversed" : "tarot.witch_ward.upright");
		Component title = Component.translatable("message.witch_ward.tarot.drawn", Component.translatable(card.nameKey()), orientation);
		Component body = Component.translatable(card.readingKey(reversed));
		return new DivinationPopupPayload(
				true,
				card.id(),
				reversed,
				DivinationPopupPayload.toJson(title),
				DivinationPopupPayload.toJson(body),
				DivinationPopupPayload.toJson(omen)
		);
	}
}
