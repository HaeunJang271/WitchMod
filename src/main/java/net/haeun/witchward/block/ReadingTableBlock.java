package net.haeun.witchward.block;

import net.haeun.witchward.item.RuneStoneItem;
import net.haeun.witchward.item.TarotDeckItem;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 룬 스톤이나 타로 덱으로 상대를 리딩하는 점술 테이블입니다.
 */
public class ReadingTableBlock extends Block {
	/**
	 * 점술 테이블을 생성합니다.
	 *
	 * @param settings 블록 설정
	 */
	public ReadingTableBlock(Settings settings) {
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
	public ActionResult onUse(
			BlockState state,
			World world,
			BlockPos pos,
			PlayerEntity player,
			Hand hand,
			BlockHitResult hit
	) {
		ItemStack stack = player.getStackInHand(hand);
		if (stack.getItem() instanceof RuneStoneItem || stack.getItem() instanceof TarotDeckItem) {
			return ActionResult.PASS;
		}
		if (world.isClient) {
			return ActionResult.SUCCESS;
		}
		if (player instanceof ServerPlayerEntity serverPlayer) {
			serverPlayer.sendMessage(Text.translatable("message.witch_ward.reading.need_tool"), true);
		}
		return ActionResult.CONSUME;
	}
}
