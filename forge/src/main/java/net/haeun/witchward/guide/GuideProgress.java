package net.haeun.witchward.guide;

import org.jetbrains.annotations.Nullable;

/**
 * 한 플레이어의 가이드 진행 기록입니다.
 * Minecraft 없이 단위 테스트할 수 있습니다.
 */
public final class GuideProgress {
	private final int[] values = new int[GuideTask.values().length];

	/**
	 * 조건의 진행을 기록합니다. 한 번 채운 진행은 줄어들지 않습니다.
	 *
	 * @param task 조건
	 * @param value 새 값
	 * @return 기록이 바뀌었으면 true
	 */
	public boolean record(GuideTask task, int value) {
		int before = values[task.ordinal()];
		int after = task.merge(before, value);
		values[task.ordinal()] = after;
		return before != after;
	}

	/**
	 * 저장할 원본 값을 반환합니다.
	 *
	 * @param task 조건
	 * @return 원본 값
	 */
	public int value(GuideTask task) {
		return values[task.ordinal()];
	}

	/**
	 * 화면에 보일 개수를 반환합니다.
	 *
	 * @param task 조건
	 * @return 현재 개수
	 */
	public int count(GuideTask task) {
		return task.count(value(task));
	}

	/**
	 * 조건을 채웠는지 확인합니다.
	 *
	 * @param task 조건
	 * @return 채웠으면 true
	 */
	public boolean isDone(GuideTask task) {
		return count(task) >= task.required();
	}

	/**
	 * 단계에서 채운 조건 수를 셉니다.
	 *
	 * @param stage 단계
	 * @return 채운 조건 수
	 */
	public int doneCount(GuideStage stage) {
		int done = 0;
		for (GuideTask task : stage.tasks()) {
			if (isDone(task)) {
				done++;
			}
		}
		return done;
	}

	/**
	 * 지금 진행할 단계를 찾습니다. 최종 무기를 이미 만들었다면 남은 단계와 관계없이 끝난 것으로 봅니다.
	 *
	 * @return 현재 단계. 모두 끝났으면 null
	 */
	@Nullable
	public GuideStage currentStage() {
		if (isDone(GuideTask.CRAFT_ASTRAL_SCYTHE)) {
			return null;
		}
		for (GuideStage stage : GuideStage.values()) {
			if (doneCount(stage) < stage.tasks().size()) {
				return stage;
			}
		}
		return null;
	}

	/** @return 모든 목표를 끝내 자유 탐험 상태이면 true */
	public boolean isComplete() {
		return currentStage() == null;
	}
}
