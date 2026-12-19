package net.haeun.witchward.item;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.divination.DivinationReadings;
import net.haeun.witchward.divination.DivinationRules;
import net.haeun.witchward.vfx.WitchVfx;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.text.Text;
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
				(worldRef, reader, subject) -> WitchVfx.playTarotDraw(
						worldRef,
						reader,
						DivinationReadings.drawTarot(worldRef, reader, subject)
				)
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
		return DivinationUse.useOnTable(this, DivinationRules.TAROT_COOLDOWN_TICKS, context, (worldRef, reader, subject) ->
				WitchVfx.playTarotDraw(worldRef, reader, DivinationReadings.drawTarot(worldRef, reader, subject))
		);
	}

	/**
	 * 타로 덱 툴팁을 추가합니다.
	 *
	 * @param stack 아이템
	 * @param world 월드
	 * @param tooltip 툴팁
	 * @param context 문맥
	 */
	@Override
	public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
		WitchItemTooltips.addPair(tooltip, "tarot_deck");
	}
}
