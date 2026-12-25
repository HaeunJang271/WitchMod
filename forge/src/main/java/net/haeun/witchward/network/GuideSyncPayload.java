package net.haeun.witchward.network;

import net.haeun.witchward.guide.GuideProgress;
import net.haeun.witchward.guide.GuideTask;
import net.minecraft.network.FriendlyByteBuf;

/**
 * 클라이언트에 보낼 가이드 진행 상태입니다.
 */
public record GuideSyncPayload(GuideProgress progress) {
	/**
	 * 패킷에 진행 상태를 씁니다.
	 *
	 * @param buf 패킷 버퍼
	 */
	public void write(FriendlyByteBuf buf) {
		GuideTask[] tasks = GuideTask.values();
		buf.writeVarInt(tasks.length);
		for (GuideTask task : tasks) {
			buf.writeVarInt(progress.value(task));
		}
	}

	/**
	 * 패킷에서 진행 상태를 읽습니다. 모르는 조건은 건너뜁니다.
	 *
	 * @param buf 패킷 버퍼
	 * @return 동기화 데이터
	 */
	public static GuideSyncPayload read(FriendlyByteBuf buf) {
		GuideTask[] tasks = GuideTask.values();
		GuideProgress progress = new GuideProgress();
		int size = buf.readVarInt();
		for (int i = 0; i < size; i++) {
			int value = buf.readVarInt();
			if (i < tasks.length) {
				progress.record(tasks[i], value);
			}
		}
		return new GuideSyncPayload(progress);
	}
}
