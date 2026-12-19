package net.haeun.witchward.divination;

import net.haeun.witchward.network.DivinationPopupPayload;
import net.minecraft.text.Text;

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
	public static DivinationPopupPayload rune(RuneType rune, Text omen) {
		Text title = Text.translatable("message.witch_ward.rune.drawn", rune.symbol(), Text.translatable(rune.nameKey()));
		Text body = Text.translatable(rune.readingKey());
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
	public static DivinationPopupPayload tarot(TarotCard card, boolean reversed, Text omen) {
		Text orientation = Text.translatable(reversed ? "tarot.witch_ward.reversed" : "tarot.witch_ward.upright");
		Text title = Text.translatable("message.witch_ward.tarot.drawn", Text.translatable(card.nameKey()), orientation);
		Text body = Text.translatable(card.readingKey(reversed));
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
