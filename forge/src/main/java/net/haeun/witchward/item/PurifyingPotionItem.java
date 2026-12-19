package net.haeun.witchward.item;

import net.minecraft.world.item.Item;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.entity.PurifyingPotionEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * 던져서 주변을 정화하는 포션입니다.
 */
public class PurifyingPotionItem extends Item {
	/**
	 * 정화 포션을 생성합니다.
	 *
	 * @param settings 아이템 설정
	 */
	public PurifyingPotionItem(Properties settings) {
		super(settings);
	}

	/**
	 * 우클릭하면 정화 포션을 던집니다.
	 *
	 * @param world 월드
	 * @param user 플레이어
	 * @param hand 손
	 * @return 사용 결과
	 */
	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
		ItemStack stack = user.getItemInHand(hand);
		world.playSound(
				null,
				user.getX(),
				user.getY(),
				user.getZ(),
				SoundEvents.SPLASH_POTION_THROW,
				SoundSource.NEUTRAL,
				0.5F,
				0.4F / (world.getRandom().nextFloat() * 0.4F + 0.8F)
		);
		if (!world.isClientSide) {
			PurifyingPotionEntity potion = new PurifyingPotionEntity(world, user);
			potion.setItem(stack);
			potion.shootFromRotation(user, user.getXRot(), user.getYRot(), -20.0F, 0.5F, 1.0F);
			world.addFreshEntity(potion);
		}
		user.awardStat(Stats.ITEM_USED.get(this));
		if (!user.getAbilities().instabuild) {
			stack.shrink(1);
		}
		return InteractionResultHolder.sidedSuccess(stack, world.isClientSide);
	}

	/**
	 * 투척 효과를 툴팁으로 보여 줍니다.
	 *
	 * @param stack 아이템
	 * @param world 월드
	 * @param tooltip 툴팁
	 * @param context 문맥
	 */
	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
		tooltip.add(Component.translatable("tooltip.witch_ward.purifying_potion"));
	}
}
