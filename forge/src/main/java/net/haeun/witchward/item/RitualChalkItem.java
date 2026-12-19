package net.haeun.witchward.item;

import net.minecraft.world.item.Item;
import net.haeun.witchward.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 단단한 블록 윗면에 마법진을 그리는 의식용 분필입니다.
 */
public class RitualChalkItem extends Item {
	/**
	 * 의식용 분필을 생성합니다.
	 *
	 * @param settings 아이템 설정
	 */
	public RitualChalkItem(Properties settings) {
		super(settings);
	}

	/**
	 * 단단한 윗면을 우클릭하면 마법진 타일을 설치합니다.
	 *
	 * @param context 사용 문맥
	 * @return 설치 결과
	 */
	@Override
	public InteractionResult useOn(UseOnContext context) {
		if (context.getClickedFace() != Direction.UP) {
			return InteractionResult.PASS;
		}
		Level world = context.getLevel();
		BlockPos clicked = context.getClickedPos();
		BlockState clickedState = world.getBlockState(clicked);
		if (!clickedState.isFaceSturdy(world, clicked, Direction.UP)) {
			return InteractionResult.PASS;
		}
		BlockPos placePos = clicked.above();
		if (!world.getBlockState(placePos).canBeReplaced()) {
			return InteractionResult.FAIL;
		}
		BlockState chalk = ModBlocks.CHALK_CIRCLE.defaultBlockState();
		if (!chalk.canSurvive(world, placePos)) {
			return InteractionResult.FAIL;
		}
		if (world.isClientSide) {
			return InteractionResult.SUCCESS;
		}
		world.setBlock(placePos, chalk, Block.UPDATE_ALL);
		world.playSound(null, placePos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 0.8F, 1.2F);
		damageChalk(context);
		return InteractionResult.CONSUME;
	}

	private static void damageChalk(UseOnContext context) {
		Player player = context.getPlayer();
		ItemStack stack = context.getItemInHand();
		if (player == null || player.getAbilities().instabuild) {
			return;
		}
		if (player instanceof ServerPlayer serverPlayer) {
			stack.hurt(1, serverPlayer.level().getRandom(), serverPlayer);
			return;
		}
		stack.hurtAndBreak(1, player, broken -> broken.broadcastBreakEvent(context.getHand()));
	}
}
