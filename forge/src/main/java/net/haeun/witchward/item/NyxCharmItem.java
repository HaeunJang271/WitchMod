package net.haeun.witchward.item;

import net.minecraft.world.item.Item;
import net.haeun.witchward.night.NightRules;
import net.haeun.witchward.nyx.NyxBlessing;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * 밤의 닉스 가호를 담은 부적입니다.
 */
public class NyxCharmItem extends Item {
	/**
	 * 닉스의 부적을 생성합니다.
	 *
	 * @param settings 아이템 설정
	 */
	public NyxCharmItem(Properties settings) {
		super(settings);
	}

	/**
	 * 밤에 우클릭하면 정화 파동을 일으킵니다.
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
		if (!(world instanceof ServerLevel serverWorld) || !(user instanceof ServerPlayer player)) {
			return InteractionResultHolder.pass(stack);
		}
		if (player.getCooldowns().isOnCooldown(this)) {
			return InteractionResultHolder.fail(stack);
		}
		if (!NyxBlessing.pulse(serverWorld, player)) {
			return InteractionResultHolder.fail(stack);
		}
		player.getCooldowns().addCooldown(this, NightRules.NYX_COOLDOWN_TICKS);
		return InteractionResultHolder.success(stack);
	}
}
