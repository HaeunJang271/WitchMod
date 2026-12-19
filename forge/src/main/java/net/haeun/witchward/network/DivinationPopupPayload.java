package net.haeun.witchward.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;

/**
 * 점술 팝업에 필요한 결과 데이터입니다.
 */
public record DivinationPopupPayload(
		boolean tarot,
		String id,
		boolean reversed,
		String titleJson,
		String bodyJson,
		String omenJson
) {
	/**
	 * 패킷에 결과를 씁니다.
	 *
	 * @param buf 패킷 버퍼
	 */
	public void write(FriendlyByteBuf buf) {
		buf.writeBoolean(tarot);
		buf.writeUtf(id);
		buf.writeBoolean(reversed);
		buf.writeUtf(titleJson);
		buf.writeUtf(bodyJson);
		buf.writeUtf(omenJson);
	}

	/**
	 * 패킷에서 결과를 읽습니다.
	 *
	 * @param buf 패킷 버퍼
	 * @return 팝업 데이터
	 */
	public static DivinationPopupPayload read(FriendlyByteBuf buf) {
		return new DivinationPopupPayload(
				buf.readBoolean(),
				buf.readUtf(),
				buf.readBoolean(),
				buf.readUtf(),
				buf.readUtf(),
				buf.readUtf()
		);
	}

	/**
	 * 텍스트를 패킷용 JSON으로 바꿉니다.
	 *
	 * @param text 원본 텍스트
	 * @return JSON 문자열, 없으면 빈 문자열
	 */
	public static String toJson(Component text) {
		return text == null ? "" : Component.Serializer.toJson(text);
	}
}
