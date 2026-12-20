package net.haeun.witchward.item;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.night.ConsumableEffects;
import net.haeun.witchward.night.NightConsumableRules;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.world.World;

/**
 * 밤낮 없이 재생과 허기를 주는 말린 밤의 허브입니다.
 */
public class DriedNightHerbItem extends Item {
	/**
	 * 말린 밤의 허브를 생성합니다.
	 *
	 * @param settings 아이템 설정
	 */
	public DriedNightHerbItem(Settings settings) {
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
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		user.setCurrentHand(hand);
		return TypedActionResult.consume(user.getStackInHand(hand));
	}

	/**
	 * 먹기 동작이 끝나면 말린 허브 효과를 적용합니다.
	 *
	 * @param stack 아이템
	 * @param world 월드
	 * @param user 사용자
	 * @return 남은 아이템
	 */
	@Override
	public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
		return ConsumableEffects.eatDriedNightHerb(stack, world, user);
	}

	@Override
	public int getMaxUseTime(ItemStack stack) {
		return NightConsumableRules.USE_TICKS;
	}

	@Override
	public UseAction getUseAction(ItemStack stack) {
		return UseAction.EAT;
	}

	/**
	 * 말린 허브 효과를 툴팁으로 보여 줍니다.
	 *
	 * @param stack 아이템
	 * @param world 월드
	 * @param tooltip 툴팁
	 * @param context 문맥
	 */
	@Override
	public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
		WitchItemTooltips.addPair(tooltip, "dried_night_herb");
	}
}
