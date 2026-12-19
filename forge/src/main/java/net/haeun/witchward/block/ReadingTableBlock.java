package net.haeun.witchward.block;

import net.minecraft.world.level.block.Block;
import net.haeun.witchward.item.RuneStoneItem;
import net.haeun.witchward.item.TarotDeckItem;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * 룬 스톤이나 타로 덱으로 상대를 리딩하는 점술 테이블입니다.
 */
public class ReadingTableBlock extends Block {
	/**
	 * 점술 테이블을 생성합니다.
	 *
	 * @param settings 블록 설정
	 */
	public ReadingTableBlock(Properties settings) {
		super(settings);
	}

	/**
	 * 빈 손으로 누르면 사용 방법을 안내합니다.
	 *
	 * @param state 블록 상태
	 * @param world 월드
	 * @param pos 위치
	 * @param player 플레이어
	 * @param hand 손
	 * @param hit 히트 결과
	 * @return 처리 결과
	 */
	@Override
	public InteractionResult use(
			BlockState state,
			Level world,
			BlockPos pos,
			Player player,
			InteractionHand hand,
			BlockHitResult hit
	) {
		ItemStack stack = player.getItemInHand(hand);
		if (stack.getItem() instanceof RuneStoneItem || stack.getItem() instanceof TarotDeckItem) {
			return InteractionResult.PASS;
		}
		if (world.isClientSide) {
			return InteractionResult.SUCCESS;
		}
		if (player instanceof ServerPlayer serverPlayer) {
			serverPlayer.displayClientMessage(Component.translatable("message.witch_ward.reading.need_tool"), true);
		}
		return InteractionResult.CONSUME;
	}
}
