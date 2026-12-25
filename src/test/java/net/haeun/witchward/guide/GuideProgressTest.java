package net.haeun.witchward.guide;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

/**
 * 가이드 단계 진행 규칙을 검증합니다.
 */
class GuideProgressTest {
	@Test
	void stagesAdvanceInOrder() {
		GuideProgress progress = new GuideProgress();
		for (GuideStage stage : GuideStage.values()) {
			assertEquals(stage, progress.currentStage());
			for (GuideTask task : stage.tasks()) {
				assertFalse(progress.isComplete());
				assertTrue(progress.record(task, task == GuideTask.COLLECT_TROPHIES ? 0b111 : task.required()));
			}
			assertEquals(stage.tasks().size(), progress.doneCount(stage));
		}
		assertTrue(progress.isComplete());
	}

	@Test
	void progressNeverDecreases() {
		GuideProgress progress = new GuideProgress();
		assertTrue(progress.record(GuideTask.COLLECT_SHARDS, 3));
		assertFalse(progress.record(GuideTask.COLLECT_SHARDS, 0));
		assertEquals(3, progress.count(GuideTask.COLLECT_SHARDS));
		assertTrue(progress.record(GuideTask.COLLECT_SHARDS, 64));
		assertEquals(4, progress.count(GuideTask.COLLECT_SHARDS));
		assertFalse(progress.record(GuideTask.COLLECT_SHARDS, 65));
	}

	@Test
	void trophiesCountKindsNotDuplicates() {
		GuideProgress progress = new GuideProgress();
		progress.record(GuideTask.COLLECT_TROPHIES, 0b001);
		assertFalse(progress.record(GuideTask.COLLECT_TROPHIES, 0b001));
		progress.record(GuideTask.COLLECT_TROPHIES, 0b100);
		assertEquals(2, progress.count(GuideTask.COLLECT_TROPHIES));
		assertFalse(progress.isDone(GuideTask.COLLECT_TROPHIES));
		progress.record(GuideTask.COLLECT_TROPHIES, 0b010);
		assertTrue(progress.isDone(GuideTask.COLLECT_TROPHIES));
	}

	@Test
	void astralScytheFinishesTheGuide() {
		GuideProgress progress = new GuideProgress();
		progress.record(GuideTask.CRAFT_ASTRAL_SCYTHE, 1);
		assertNull(progress.currentStage());
	}

	@Test
	void everyTaskBelongsToOneShortStage() {
		Set<GuideTask> seen = EnumSet.noneOf(GuideTask.class);
		for (GuideStage stage : GuideStage.values()) {
			assertTrue(stage.tasks().size() >= 2 && stage.tasks().size() <= 4);
			for (GuideTask task : stage.tasks()) {
				assertTrue(seen.add(task));
			}
		}
		assertEquals(EnumSet.allOf(GuideTask.class), seen);
	}
}
