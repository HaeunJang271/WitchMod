package net.haeun.witchward.network;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.Text;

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
	public void write(PacketByteBuf buf) {
		buf.writeBoolean(tarot);
		buf.writeString(id);
		buf.writeBoolean(reversed);
		buf.writeString(titleJson);
		buf.writeString(bodyJson);
		buf.writeString(omenJson);
	}

	/**
	 * 패킷에서 결과를 읽습니다.
	 *
	 * @param buf 패킷 버퍼
	 * @return 팝업 데이터
	 */
	public static DivinationPopupPayload read(PacketByteBuf buf) {
		return new DivinationPopupPayload(
				buf.readBoolean(),
				buf.readString(),
				buf.readBoolean(),
				buf.readString(),
				buf.readString(),
				buf.readString()
		);
	}

	/**
	 * 텍스트를 패킷용 JSON으로 바꿉니다.
	 *
	 * @param text 원본 텍스트
	 * @return JSON 문자열, 없으면 빈 문자열
	 */
	public static String toJson(Text text) {
		return text == null ? "" : Text.Serializer.toJson(text);
	}
}
