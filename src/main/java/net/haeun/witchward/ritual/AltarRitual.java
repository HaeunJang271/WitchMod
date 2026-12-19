package net.haeun.witchward.ritual;

import java.util.List;

import net.minecraft.item.Item;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

/**
 * 제단 의식 한 종류의 정의입니다.
 * 이후 룬·빗자루 의식은 이 인터페이스 구현만 추가하면 됩니다.
 */
public interface AltarRitual {
	/**
	 * 의식 ID를 반환합니다.
	 *
	 * @return 레지스트리용 ID
	 */
	String id();

	/**
	 * 필요한 공물 아이템 목록을 반환합니다.
	 *
	 * @return 재료 아이템
	 */
	List<Item> ingredients();

	/**
	 * 성공 메시지 번역 키를 반환합니다.
	 *
	 * @return 번역 키
	 */
	String successMessageKey();

	/**
	 * 재료가 맞을 때 실제 효과를 적용합니다.
	 *
	 * @param world 서버 월드
	 * @param pos 제단 위치
	 * @param player 의식을 발동한 플레이어
	 * @return 효과 적용에 성공하면 true
	 */
	boolean apply(ServerWorld world, BlockPos pos, ServerPlayerEntity player);
}
