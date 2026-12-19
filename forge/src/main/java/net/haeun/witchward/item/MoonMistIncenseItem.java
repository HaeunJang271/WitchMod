package net.haeun.witchward.item;

import net.minecraft.world.item.Item;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.block.entity.IncenseBurnerBlockEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * 향로에 넣어 피우는 달안개 향입니다.
 */
public class MoonMistIncenseItem extends Item {
	/**
	 * 달안개 향을 생성합니다.
	 *
	 * @param settings 아이템 설정
	 */
	public MoonMistIncenseItem(Properties settings) {
		super(settings);
	}

	/**
	 * 설치된 향로를 우클릭하면 향을 피웁니다.
	 *
	 * @param context 사용 문맥
	 * @return 처리 결과
	 */
	@Override
	public InteractionResult useOn(UseOnContext context) {
		if (!(context.getLevel().getBlockEntity(context.getClickedPos()) instanceof IncenseBurnerBlockEntity burner)) {
			return InteractionResult.PASS;
		}
		Player player = context.getPlayer();
		if (player == null) {
			return InteractionResult.PASS;
		}
		if (context.getLevel().isClientSide) {
			return InteractionResult.SUCCESS;
		}
		return burner.tryLight(player, context.getHand()) ? InteractionResult.CONSUME : InteractionResult.PASS;
	}

	/**
	 * 향로 연료임을 툴팁으로 보여 줍니다.
	 *
	 * @param stack 아이템
	 * @param world 월드
	 * @param tooltip 툴팁
	 * @param context 문맥
	 */
	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
		tooltip.add(Component.translatable("tooltip.witch_ward.moon_mist_incense"));
	}
}
