package net.haeun.witchward.client;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.guide.GuideProgress;

/**
 * 클라이언트가 들고 있는 가이드 진행 상태입니다.
 */
public final class GuideClientData {
	private static GuideProgress progress;

	private GuideClientData() {
	}

	/**
	 * 서버에서 받은 진행 상태로 교체합니다.
	 *
	 * @param received 진행 상태
	 */
	public static void replace(GuideProgress received) {
		progress = received;
	}

	/**
	 * 서버를 나갈 때 진행 상태를 비웁니다.
	 */
	public static void clear() {
		progress = null;
	}

	/** @return 진행 상태. 아직 받지 못했으면 null */
	@Nullable
	public static GuideProgress progress() {
		return progress;
	}
}
