package net.haeun.witchward.familiar;

/**
 * 사역마 종류입니다. 계약서는 고양이와 부엉이를 번갈아 고릅니다.
 */
public enum FamiliarKind {
	CAT("cat"),
	OWL("owl");

	private final String id;

	FamiliarKind(String id) {
		this.id = id;
	}

	/**
	 * 저장과 동기화에 쓰는 식별자를 반환합니다.
	 *
	 * @return cat 또는 owl
	 */
	public String id() {
		return id;
	}

	/**
	 * 다른 종류로 바꿉니다.
	 *
	 * @return 전환된 종류
	 */
	public FamiliarKind toggle() {
		return this == CAT ? OWL : CAT;
	}

	/**
	 * 저장된 식별자에서 종류를 복원합니다.
	 *
	 * @param id 식별자
	 * @return 일치하는 종류, 없으면 고양이
	 */
	public static FamiliarKind fromId(String id) {
		if (OWL.id.equals(id)) {
			return OWL;
		}
		return CAT;
	}
}
