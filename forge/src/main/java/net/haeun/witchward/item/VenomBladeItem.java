package net.haeun.witchward.item;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * 수렁의 송곳니로 만드는 독검입니다. 독 III, 치명타 회복, 쿨다운 베기를 가집니다.
 */
public class VenomBladeItem extends SwordItem {
	/**
	 * 수렁의 독검을 생성합니다.
	 *
	 * @param settings 아이템 설정
	 */
	public VenomBladeItem(Properties settings) {
		super(Tiers.NETHERITE, BossGearRules.VENOM_DAMAGE_BONUS, BossGearRules.VENOM_SPEED, settings);
	}

	@Override
	public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		if (!attacker.level().isClientSide) {
			poison(target, attacker);
		}
		return super.hurtEnemy(stack, target, attacker);
	}

	/**
	 * 치명타가 들어갔을 때 체력을 회복합니다. 서버 플레이어 치명타 Mixin이 호출합니다.
	 *
	 * @param player 공격한 플레이어
	 */
	public static void onCriticalHit(Player player) {
		if (player.getMainHandItem().getItem() instanceof VenomBladeItem && player.level() instanceof ServerLevel world) {
			player.heal(BossGearRules.VENOM_CRIT_HEAL);
			world.sendParticles(ParticleTypes.HEART, player.getX(), player.getY() + 1.8D, player.getZ(), 2, 0.3D, 0.2D, 0.3D, 0.0D);
		}
	}

	/**
	 * 앞쪽 부채꼴을 베어 독 III을 겁니다.
	 *
	 * @param world 월드
	 * @param user 사용자
	 * @param hand 사용한 손
	 * @return 사용 결과
	 */
	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
		ItemStack stack = user.getItemInHand(hand);
		if (!(world instanceof ServerLevel serverWorld)) {
			return InteractionResultHolder.consume(stack);
		}
		Vec3 look = user.getViewVector(1.0F);
		for (LivingEntity target : serverWorld.getEntitiesOfClass(
				LivingEntity.class,
				user.getBoundingBox().inflate(BossGearRules.VENOM_SLASH_RANGE),
				entity -> EclipseScytheSlash.canHit(user, entity)
		)) {
			if (BossGearRules.insideCone(
					look.x, look.z, target.getX() - user.getX(), target.getZ() - user.getZ(), BossGearRules.VENOM_SLASH_RANGE
			) && user.hasLineOfSight(target)) {
				// 평타 직후의 무적 시간에 베기 피해가 묻히지 않게 합니다.
				target.invulnerableTime = 0;
				target.hurt(serverWorld.damageSources().playerAttack(user), BossGearRules.VENOM_SLASH_DAMAGE);
				poison(target, user);
			}
		}
		for (int i = -4; i <= 4; i++) {
			Vec3 point = user.getEyePosition().add(look.yRot((float) Math.toRadians(i * 14.0D)).scale(2.8D));
			serverWorld.sendParticles(ParticleTypes.SWEEP_ATTACK, point.x, point.y - 0.5D, point.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
			serverWorld.sendParticles(ParticleTypes.ITEM_SLIME, point.x, point.y - 0.5D, point.z, 4, 0.2D, 0.2D, 0.2D, 0.05D);
		}
		serverWorld.playSound(null, user.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0F, 0.7F);
		user.getCooldowns().addCooldown(this, BossGearRules.VENOM_SLASH_COOLDOWN);
		user.swing(hand, true);
		stack.hurtAndBreak(1, user, player -> player.broadcastBreakEvent(hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND));
		return InteractionResultHolder.consume(stack);
	}

	private static void poison(LivingEntity target, LivingEntity attacker) {
		target.addEffect(new MobEffectInstance(
				MobEffects.POISON, BossGearRules.VENOM_POISON_TICKS, BossGearRules.VENOM_POISON_AMPLIFIER
		), attacker);
	}

	/**
	 * 수렁의 독검 툴팁을 추가합니다.
	 *
	 * @param stack 아이템
	 * @param world 월드
	 * @param tooltip 툴팁
	 * @param context 문맥
	 */
	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
		WitchItemTooltips.addPair(tooltip, "venom_grimoire_blade");
	}
}
