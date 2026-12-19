package net.haeun.witchward.item;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.minecraft.world.item.Item;
import net.haeun.witchward.grimoire.GrimoireProgress;
import net.haeun.witchward.vfx.WitchVfx;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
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
		WitchVfx.playGrimoireOpen(user);
		if (world.isClientSide) {
			return InteractionResultHolder.success(stack);
		}
		if (!(user instanceof ServerPlayer player)) {
			return InteractionResultHolder.pass(stack);
		}
		GrimoireProgress.open(player);
		return InteractionResultHolder.success(stack);
	}

	/**
	 * 그리모어 툴팁을 추가합니다.
	 *
	 * @param stack 아이템
	 * @param world 월드
	 * @param tooltip 툴팁
	 * @param context 문맥
	 */
	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
		WitchItemTooltips.addPair(tooltip, "grimoire");
	}
}
