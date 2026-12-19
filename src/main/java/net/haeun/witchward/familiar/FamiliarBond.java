package net.haeun.witchward.familiar;

import java.util.UUID;

import net.minecraft.nbt.NbtCompound;

/**
 * 플레이어 한 명과 사역마 한 마리의 계약 기록입니다.
 */
public final class FamiliarBond {
	private UUID familiarId;
	private FamiliarKind kind;
	private boolean dead;

	/**
	 * 새 계약 기록을 만듭니다.
	 *
	 * @param familiarId 사역마 UUID
	 * @param kind 종류
	 * @param dead 쓰러졌으면 true
	 */
	public FamiliarBond(UUID familiarId, FamiliarKind kind, boolean dead) {
		this.familiarId = familiarId;
		this.kind = kind == null ? FamiliarKind.CAT : kind;
		this.dead = dead;
	}

	/**
	 * NBT에서 계약 기록을 읽습니다.
	 *
	 * @param nbt 저장된 NBT
	 * @return 복원된 기록, UUID가 없으면 null
	 */
	public static FamiliarBond fromNbt(NbtCompound nbt) {
		if (nbt == null || !nbt.containsUuid("familiar")) {
			return null;
		}
		return new FamiliarBond(nbt.getUuid("familiar"), FamiliarKind.fromId(nbt.getString("kind")), nbt.getBoolean("dead"));
	}

	/**
	 * 계약 기록을 NBT로 씁니다.
	 *
	 * @return 저장된 NBT
	 */
	public NbtCompound toNbt() {
		NbtCompound nbt = new NbtCompound();
		if (familiarId != null) {
			nbt.putUuid("familiar", familiarId);
		}
		nbt.putString("kind", kind.id());
		nbt.putBoolean("dead", dead);
		return nbt;
	}

	/**
	 * 사역마 UUID를 반환합니다.
	 *
	 * @return 사역마 UUID
	 */
	public UUID familiarId() {
		return familiarId;
	}

	/**
	 * 사역마 UUID를 바꿉니다.
	 *
	 * @param familiarId 새 UUID
	 */
	public void setFamiliarId(UUID familiarId) {
		this.familiarId = familiarId;
	}

	/**
	 * 현재 종류를 반환합니다.
	 *
	 * @return 종류
	 */
	public FamiliarKind kind() {
		return kind;
	}

	/**
	 * 종류를 바꿉니다.
	 *
	 * @param kind 새 종류
	 */
	public void setKind(FamiliarKind kind) {
		this.kind = kind == null ? FamiliarKind.CAT : kind;
	}

	/**
	 * 사역마가 쓰러졌는지 반환합니다.
	 *
	 * @return 쓰러졌으면 true
	 */
	public boolean dead() {
		return dead;
	}

	/**
	 * 생사 상태를 바꿉니다.
	 *
	 * @param dead 쓰러졌으면 true
	 */
	public void setDead(boolean dead) {
		this.dead = dead;
	}
}
