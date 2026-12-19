package net.haeun.witchward.item;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.broom.BroomFuel;
import net.haeun.witchward.entity.BroomEntity;
import net.haeun.witchward.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * 땅에 설치하면 비행 빗자루를 소환하는 아이템입니다.
 */
public class BroomItem extends Item {
	/**
	 * 빗자루 아이템을 생성합니다.
	 *
	 * @param settings 아이템 설정
	 */
	public BroomItem(Properties settings) {
		super(settings);
	}

	/**
	 * 아이템에 저장된 연료를 읽습니다. 없으면 기본값 50입니다.
	 *
	 * @param stack 아이템
	 * @return 연료
	 */
	public static int readFuel(ItemStack stack) {
		CompoundTag nbt = stack.getTag();
		if (nbt == null || !nbt.contains(BroomFuel.NBT_KEY)) {
			return BroomFuel.DEFAULT;
		}
		return BroomFuel.clamp(nbt.getInt(BroomFuel.NBT_KEY));
	}

	/**
	 * 블록 위에 빗자루 엔티티를 소환합니다.
	 *
	 * @param context 사용 문맥
	 * @return 처리 결과
	 */
	@Override
	public InteractionResult useOn(UseOnContext context) {
		Level world = context.getLevel();
		if (world.isClientSide) {
			return InteractionResult.SUCCESS;
		}
		Player player = context.getPlayer();
		ItemStack stack = context.getItemInHand();
		BlockPos placePos = context.getClickedPos().relative(context.getClickedFace() == null ? Direction.UP : context.getClickedFace());
		BroomEntity broom = ModEntities.BROOM.create(world);
		if (broom == null) {
			WitchWardMod.LOGGER.warn("Failed to create broom entity");
			return InteractionResult.FAIL;
		}
		broom.moveTo(placePos.getX() + 0.5D, placePos.getY() + 0.1D, placePos.getZ() + 0.5D, player == null ? 0.0F : player.getYRot(), 0.0F);
		broom.setFuel(readFuel(stack));
		world.addFreshEntity(broom);
		if (player == null || !player.getAbilities().instabuild) {
			stack.shrink(1);
		}
		WitchWardMod.LOGGER.info("Placed broom with fuel {}", broom.getFuel());
		return InteractionResult.CONSUME;
	}

	/**
	 * 툴팁에 현재 마력을 표시합니다.
	 *
	 * @param stack 아이템
	 * @param world 월드
	 * @param tooltip 툴팁 목록
	 * @param context 툴팁 문맥
	 */
	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
		WitchItemTooltips.addEffect(tooltip, "tooltip.witch_ward.broom.fuel", readFuel(stack));
		WitchItemTooltips.addUse(tooltip, "tooltip.witch_ward.witch_broom.use");
	}
}
