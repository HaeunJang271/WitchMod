package net.haeun.witchward.item;

import java.util.Optional;

import net.haeun.witchward.divination.DivinationEffects;
import net.haeun.witchward.gear.WitchGearEffects;
import net.haeun.witchward.divination.ReadingTargetFinder;
import net.haeun.witchward.registry.ModBlocks;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * 점술 아이템의 쿨다운, 서버 실행, 연출을 공통 처리합니다.
 */
public final class DivinationUse {
	private DivinationUse() {
	}

	/**
	 * 쿨다운을 확인한 뒤 자신에게 점술을 실행합니다.
	 *
	 * @param item 사용한 아이템
	 * @param cooldownTicks 쿨다운 틱
	 * @param world 월드
	 * @param user 플레이어
	 * @param hand 손
	 * @param action 서버에서 실행할 점술
	 * @return 사용 결과
	 */
	public static InteractionResultHolder<ItemStack> use(
			Item item,
			int cooldownTicks,
			Level world,
			Player user,
			InteractionHand hand,
			ReadingAction action
	) {
		ItemStack stack = user.getItemInHand(hand);
		if (world.isClientSide) {
			return InteractionResultHolder.success(stack);
		}
		if (!(world instanceof ServerLevel serverWorld) || !(user instanceof ServerPlayer player)) {
			return InteractionResultHolder.pass(stack);
		}
		if (player.getCooldowns().isOnCooldown(item)) {
			return InteractionResultHolder.fail(stack);
		}
		action.read(serverWorld, player, player);
		player.getCooldowns().addCooldown(item, WitchGearEffects.divinationCooldown(player, cooldownTicks));
		playEffects(serverWorld, player);
		return InteractionResultHolder.success(stack);
	}

	/**
	 * 점술 테이블을 우클릭하면 상대에게 리딩합니다.
	 *
	 * @param item 사용한 아이템
	 * @param cooldownTicks 쿨다운 틱
	 * @param context 사용 문맥
	 * @param action 서버에서 실행할 점술
	 * @return 처리 결과
	 */
	public static InteractionResult useOnTable(
			Item item,
			int cooldownTicks,
			UseOnContext context,
			ReadingAction action
	) {
		if (!context.getLevel().getBlockState(context.getClickedPos()).is(ModBlocks.READING_TABLE)) {
			return InteractionResult.PASS;
		}
		if (context.getLevel().isClientSide) {
			return InteractionResult.SUCCESS;
		}
		if (!(context.getLevel() instanceof ServerLevel serverWorld) || !(context.getPlayer() instanceof ServerPlayer reader)) {
			return InteractionResult.PASS;
		}
		if (reader.getCooldowns().isOnCooldown(item)) {
			return InteractionResult.FAIL;
		}
		Optional<ServerPlayer> target = ReadingTargetFinder.find(serverWorld, reader, context.getClickedPos());
		if (target.isEmpty()) {
			reader.displayClientMessage(Component.translatable("message.witch_ward.reading.no_target"), true);
			return InteractionResult.CONSUME;
		}
		action.read(serverWorld, reader, target.get());
		reader.getCooldowns().addCooldown(item, WitchGearEffects.divinationCooldown(reader, cooldownTicks));
		playEffects(serverWorld, target.get());
		return InteractionResult.CONSUME;
	}

	private static void playEffects(ServerLevel world, ServerPlayer player) {
		var pos = DivinationEffects.effectPos(player);
		world.sendParticles(ParticleTypes.WITCH, pos.x, pos.y, pos.z, 18, 0.35D, 0.45D, 0.35D, 0.02D);
		world.sendParticles(ParticleTypes.END_ROD, pos.x, pos.y, pos.z, 8, 0.25D, 0.35D, 0.25D, 0.01D);
		world.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9F, 1.2F);
	}

	/**
	 * 서버에서 실행되는 점술 동작입니다.
	 */
	@FunctionalInterface
	public interface ReadingAction {
		/**
		 * 점술을 실행합니다.
		 *
		 * @param world 서버 월드
		 * @param reader 리딩한 플레이어
		 * @param subject 리딩을 받는 플레이어
		 */
		void read(ServerLevel world, ServerPlayer reader, ServerPlayer subject);
	}
}
