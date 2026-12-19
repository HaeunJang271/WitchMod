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
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/**
 * 우클릭으로 룬을 뽑는 룬 스톤입니다.
 */
public class RuneStoneItem extends Item {
	/**
	 * 룬 스톤을 생성합니다.
	 *
	 * @param settings 아이템 설정
	 */
	public RuneStoneItem(Settings settings) {
		super(settings);
	}

	/**
	 * 룬을 뽑고 30초 쿨다운을 겁니다.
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
				DivinationRules.RUNE_COOLDOWN_TICKS,
				world,
				user,
				hand,
				(worldRef, reader, subject) -> {
					DivinationReadings.drawRune(worldRef, reader, subject);
					WitchVfx.playRuneCast(worldRef, reader);
				}
		);
	}

	/**
	 * 점술 테이블을 누르면 상대에게 룬을 읽습니다.
	 *
	 * @param context 사용 문맥
	 * @return 처리 결과
	 */
	@Override
	public ActionResult useOnBlock(ItemUsageContext context) {
		return DivinationUse.useOnTable(this, DivinationRules.RUNE_COOLDOWN_TICKS, context, (worldRef, reader, subject) -> {
			DivinationReadings.drawRune(worldRef, reader, subject);
			if (worldRef instanceof ServerWorld) {
				WitchVfx.playRuneCast(worldRef, reader);
			}
		});
	}

	/**
	 * 룬 스톤 툴팁을 추가합니다.
	 *
	 * @param stack 아이템
	 * @param world 월드
	 * @param tooltip 툴팁
	 * @param context 문맥
	 */
	@Override
	public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
		WitchItemTooltips.addPair(tooltip, "rune_stone");
	}
}
