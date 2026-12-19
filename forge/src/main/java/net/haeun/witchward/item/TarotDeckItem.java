package net.haeun.witchward.item;

import net.minecraft.world.item.Item;
import net.haeun.witchward.divination.DivinationReadings;
import net.haeun.witchward.divination.DivinationRules;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * 우클릭으로 타로를 뽑는 타로 덱입니다.
 */
public class TarotDeckItem extends Item {
	/**
	 * 타로 덱을 생성합니다.
	 *
	 * @param settings 아이템 설정
	 */
	public TarotDeckItem(Properties settings) {
		super(settings);
	}

	/**
	 * 타로를 뽑고 60초 쿨다운을 겁니다.
	 *
	 * @param world 월드
	 * @param user 플레이어
	 * @param hand 손
	 * @return 사용 결과
	 */
	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
		return DivinationUse.use(
				this,
				DivinationRules.TAROT_COOLDOWN_TICKS,
				world,
				user,
				hand,
				DivinationReadings::drawTarot
		);
	}

	/**
	 * 점술 테이블을 누르면 상대에게 타로를 읽습니다.
	 *
	 * @param context 사용 문맥
	 * @return 처리 결과
	 */
	@Override
	public InteractionResult useOn(UseOnContext context) {
		return DivinationUse.useOnTable(this, DivinationRules.TAROT_COOLDOWN_TICKS, context, DivinationReadings::drawTarot);
	}
}
