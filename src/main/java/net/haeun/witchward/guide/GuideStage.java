package net.haeun.witchward.guide;

import java.util.List;

/**
 * 가이드 단계입니다. 앞 단계를 모두 끝내야 다음 단계가 표시됩니다.
 */
public enum GuideStage {
	GATHER("gather", GuideTask.COLLECT_SHARDS, GuideTask.COLLECT_HERBS),
	WORKBENCH("workbench", GuideTask.CRAFT_GRIMOIRE, GuideTask.PLACE_WARD, GuideTask.CHARGE_WARD),
	ARMAMENT("armament", GuideTask.CRAFT_WAND, GuideTask.ALTAR_RITUAL, GuideTask.CIRCLE_RITUAL),
	ANOMALY("anomaly", GuideTask.CLEAR_ANOMALY, GuideTask.GET_ECLIPSE_CORE, GuideTask.CRAFT_ECLIPSE_SCYTHE),
	BOSSES("bosses", GuideTask.SLAY_MATRIARCH, GuideTask.SLAY_MONARCH, GuideTask.SLAY_PHARAOH, GuideTask.COLLECT_TROPHIES),
	FINAL_WEAPON("final_weapon", GuideTask.PREPARE_CORE, GuideTask.CRAFT_ASTRAL_SCYTHE);

	private final String id;
	private final List<GuideTask> tasks;

	GuideStage(String id, GuideTask... tasks) {
		this.id = id;
		this.tasks = List.of(tasks);
	}

	/** @return 번역에 쓰는 ID */
	public String id() {
		return id;
	}

	/** @return 1부터 시작하는 단계 번호 */
	public int number() {
		return ordinal() + 1;
	}

	/** @return 완료 조건 */
	public List<GuideTask> tasks() {
		return tasks;
	}

	/** @return 제목 번역 키 */
	public String titleKey() {
		return "guide.witch_ward.stage." + id;
	}

	/** @return 팁 번역 키 */
	public String tipKey() {
		return "guide.witch_ward.tip." + id;
	}
}
