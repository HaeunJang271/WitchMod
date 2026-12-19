package net.haeun.witchward.item;

import net.haeun.witchward.divination.DivinationReadings;
import net.haeun.witchward.divination.DivinationRules;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/**
 * 우클릭으로 타로를 뽑는 타로 덱입니다.
 */
public class TarotDeckItem extends Item {
	/**
	 * 타로 덱을 생성합니다.
	 *
	 * @param settings 아이템 설정
	 */
	public TarotDeckItem(Settings settings) {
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
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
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
	public ActionResult useOnBlock(ItemUsageContext context) {
		return DivinationUse.useOnTable(this, DivinationRules.TAROT_COOLDOWN_TICKS, context, DivinationReadings::drawTarot);
	}
}
