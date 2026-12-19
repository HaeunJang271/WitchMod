package net.haeun.witchward.item;

import net.minecraft.world.item.Item;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.night.ConsumableEffects;
import net.haeun.witchward.night.NightConsumableRules;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/**
 * 밤에는 재생을, 낮에는 허기를 채워 주는 밤의 허브입니다.
 */
public class NightHerbItem extends Item {
	/**
	 * 밤의 허브를 생성합니다.
	 *
	 * @param settings 아이템 설정
	 */
	public NightHerbItem(Properties settings) {
		super(settings);
	}

	/**
	 * 우클릭하면 먹기 동작을 시작합니다.
	 *
	 * @param world 월드
	 * @param user 플레이어
	 * @param hand 손
	 * @return 사용 결과
	 */
	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
		user.startUsingItem(hand);
		return InteractionResultHolder.consume(user.getItemInHand(hand));
	}

	/**
	 * 먹기 동작이 끝나면 허브 효과를 적용합니다.
	 *
	 * @param stack 아이템
	 * @param world 월드
	 * @param user 사용자
	 * @return 남은 아이템
	 */
	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level world, LivingEntity user) {
		return ConsumableEffects.eatNightHerb(stack, world, user);
	}

	@Override
	public int getUseDuration(ItemStack stack) {
		return NightConsumableRules.USE_TICKS;
	}

	@Override
	public UseAnim getUseAnimation(ItemStack stack) {
		return UseAnim.EAT;
	}

	/**
	 * 밤과 낮의 효과를 툴팁으로 보여 줍니다.
	 *
	 * @param stack 아이템
	 * @param world 월드
	 * @param tooltip 툴팁
	 * @param context 문맥
	 */
	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
		WitchItemTooltips.addEffect(tooltip, "tooltip.witch_ward.night_herb");
		WitchItemTooltips.addUse(tooltip, "tooltip.witch_ward.night_herb.use");
	}
}
