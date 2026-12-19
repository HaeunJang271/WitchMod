package net.haeun.witchward.network;

import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.network.FriendlyByteBuf;

/**
 * 클라이언트에 보낼 그리모어 수집 목록입니다.
 */
public record GrimoireSyncPayload(Set<String> runes, Set<String> tarot) {
	/**
	 * 패킷에 수집 목록을 씁니다.
	 *
	 * @param buf 패킷 버퍼
	 */
	public void write(FriendlyByteBuf buf) {
		writeIds(buf, runes);
		writeIds(buf, tarot);
	}

	/**
	 * 패킷에서 수집 목록을 읽습니다.
	 *
	 * @param buf 패킷 버퍼
	 * @return 동기화 데이터
	 */
	public static GrimoireSyncPayload read(FriendlyByteBuf buf) {
		return new GrimoireSyncPayload(readIds(buf), readIds(buf));
	}

	private static void writeIds(FriendlyByteBuf buf, Set<String> ids) {
		buf.writeVarInt(ids.size());
		for (String id : ids) {
			buf.writeUtf(id);
		}
	}

	private static Set<String> readIds(FriendlyByteBuf buf) {
		int size = buf.readVarInt();
		Set<String> ids = new LinkedHashSet<>();
		for (int i = 0; i < size; i++) {
			ids.add(buf.readUtf());
		}
		return ids;
	}
}
