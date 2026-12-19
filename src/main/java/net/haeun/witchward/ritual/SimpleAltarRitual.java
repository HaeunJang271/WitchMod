package net.haeun.witchward.ritual;

import java.util.List;

import net.minecraft.item.Item;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

/**
 * 재료와 효과만 연결하는 기본 의식 구현입니다.
 */
public final class SimpleAltarRitual implements AltarRitual {
	private final String id;
	private final List<Item> ingredients;
	private final String successMessageKey;
	private final RitualEffect effect;

	/**
	 * 단순 의식을 생성합니다.
	 *
	 * @param id 의식 ID
	 * @param ingredients 재료
	 * @param successMessageKey 성공 메시지 키
	 * @param effect 성공 효과
	 */
	public SimpleAltarRitual(String id, List<Item> ingredients, String successMessageKey, RitualEffect effect) {
		this.id = id;
		this.ingredients = List.copyOf(ingredients);
		this.successMessageKey = successMessageKey;
		this.effect = effect;
	}

	@Override
	public String id() {
		return id;
	}

	@Override
	public List<Item> ingredients() {
		return ingredients;
	}

	@Override
	public String successMessageKey() {
		return successMessageKey;
	}

	@Override
	public boolean apply(ServerWorld world, BlockPos pos, ServerPlayerEntity player) {
		return effect.apply(world, pos, player);
	}

	/**
	 * 의식 성공 시 실행되는 효과입니다.
	 */
	@FunctionalInterface
	public interface RitualEffect {
		/**
		 * 효과를 적용합니다.
		 *
		 * @param world 서버 월드
		 * @param pos 제단 위치
		 * @param player 플레이어
		 * @return 성공하면 true
		 */
		boolean apply(ServerWorld world, BlockPos pos, ServerPlayerEntity player);
	}
}
