package net.haeun.witchward.item;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterials;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * 수렁의 송곳니로 만드는 독검입니다. 독 III, 치명타 회복, 쿨다운 베기를 가집니다.
 */
public class VenomBladeItem extends SwordItem {
	/**
	 * 수렁의 독검을 생성합니다.
	 *
	 * @param settings 아이템 설정
	 */
	public VenomBladeItem(Settings settings) {
		super(ToolMaterials.NETHERITE, BossGearRules.VENOM_DAMAGE_BONUS, BossGearRules.VENOM_SPEED, settings);
	}

	@Override
	public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		if (!attacker.getWorld().isClient) {
			poison(target, attacker);
		}
		return super.postHit(stack, target, attacker);
	}

	/**
	 * 치명타가 들어갔을 때 체력을 회복합니다. 서버 플레이어 치명타 Mixin이 호출합니다.
	 *
	 * @param player 공격한 플레이어
	 */
	public static void onCriticalHit(PlayerEntity player) {
		if (player.getMainHandStack().getItem() instanceof VenomBladeItem && player.getWorld() instanceof ServerWorld world) {
			player.heal(BossGearRules.VENOM_CRIT_HEAL);
			world.spawnParticles(ParticleTypes.HEART, player.getX(), player.getY() + 1.8D, player.getZ(), 2, 0.3D, 0.2D, 0.3D, 0.0D);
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
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		if (!(world instanceof ServerWorld serverWorld)) {
			return TypedActionResult.consume(stack);
		}
		Vec3d look = user.getRotationVec(1.0F);
		for (LivingEntity target : serverWorld.getEntitiesByClass(
				LivingEntity.class,
				user.getBoundingBox().expand(BossGearRules.VENOM_SLASH_RANGE),
				entity -> EclipseScytheSlash.canHit(user, entity)
		)) {
			if (BossGearRules.insideCone(
					look.x, look.z, target.getX() - user.getX(), target.getZ() - user.getZ(), BossGearRules.VENOM_SLASH_RANGE
			) && user.canSee(target)) {
				// 평타 직후의 무적 시간에 베기 피해가 묻히지 않게 합니다.
				target.timeUntilRegen = 0;
				target.damage(serverWorld.getDamageSources().playerAttack(user), BossGearRules.VENOM_SLASH_DAMAGE);
				poison(target, user);
			}
		}
		for (int i = -4; i <= 4; i++) {
			Vec3d point = user.getEyePos().add(look.rotateY((float) Math.toRadians(i * 14.0D)).multiply(2.8D));
			serverWorld.spawnParticles(ParticleTypes.SWEEP_ATTACK, point.x, point.y - 0.5D, point.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
			serverWorld.spawnParticles(ParticleTypes.ITEM_SLIME, point.x, point.y - 0.5D, point.z, 4, 0.2D, 0.2D, 0.2D, 0.05D);
		}
		serverWorld.playSound(null, user.getBlockPos(), SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 1.0F, 0.7F);
		user.getItemCooldownManager().set(this, BossGearRules.VENOM_SLASH_COOLDOWN);
		user.swingHand(hand, true);
		stack.damage(1, user, player -> player.sendEquipmentBreakStatus(hand == Hand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND));
		return TypedActionResult.consume(stack);
	}

	private static void poison(LivingEntity target, LivingEntity attacker) {
		target.addStatusEffect(new StatusEffectInstance(
				StatusEffects.POISON, BossGearRules.VENOM_POISON_TICKS, BossGearRules.VENOM_POISON_AMPLIFIER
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
	public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
		WitchItemTooltips.addPair(tooltip, "venom_grimoire_blade");
	}
}
