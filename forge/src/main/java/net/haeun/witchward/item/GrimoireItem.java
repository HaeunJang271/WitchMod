package net.haeun.witchward.item;

import net.minecraft.world.item.Item;
import net.haeun.witchward.grimoire.GrimoireProgress;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * 우클릭으로 수집 도감을 여는 마녀 그리모어입니다.
 */
public class GrimoireItem extends Item {
	/**
	 * 그리모어를 생성합니다.
	 *
	 * @param settings 아이템 설정
	 */
	public GrimoireItem(Properties settings) {
		super(settings);
	}

	/**
	 * 서버에서 수집 목록을 보낸 뒤 그리모어 화면을 엽니다.
	 *
	 * @param world 월드
	 * @param user 플레이어
	 * @param hand 손
	 * @return 사용 결과
	 */
	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
		ItemStack stack = user.getItemInHand(hand);
		if (world.isClientSide) {
			return InteractionResultHolder.success(stack);
		}
		if (!(user instanceof ServerPlayer player)) {
			return InteractionResultHolder.pass(stack);
		}
		GrimoireProgress.open(player);
		return InteractionResultHolder.success(stack);
	}
}
