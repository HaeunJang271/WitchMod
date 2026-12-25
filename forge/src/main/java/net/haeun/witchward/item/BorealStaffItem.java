package net.haeun.witchward.item;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.ability.AbilityCooldowns;
import net.haeun.witchward.combat.WitchDamage;
import net.haeun.witchward.registry.ModItems;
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
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 빙결의 인장으로 만드는 지팡이입니다. 한 대상을 얼려 묶거나 주변에 냉기 폭발을 일으킵니다.
 */
public class BorealStaffItem extends Item {
	/**
	 * 극야의 지팡이를 생성합니다.
	 *
	 * @param settings 아이템 설정
	 */
	public BorealStaffItem(Properties settings) {
		super(settings);
	}

	/**
	 * 우클릭으로 빙결 광선을, Shift+우클릭으로 냉기 폭발을 씁니다.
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
		boolean burst = user.isShiftKeyDown();
		AbilityCooldowns cooldowns = burst ? AbilityCooldowns.STAFF_BURST : AbilityCooldowns.STAFF_BIND;
		int remaining = cooldowns.remaining(user.getUUID(), world.getGameTime());
		if (remaining > 0) {
			user.displayClientMessage(Component.translatable(
					burst ? "message.witch_ward.staff.burst_cooldown" : "message.witch_ward.staff.bind_cooldown",
					AbilityCooldowns.seconds(remaining)
			), true);
			return InteractionResultHolder.fail(stack);
		}
		cooldowns.start(user.getUUID(), world.getGameTime(), burst ? BossGearRules.STAFF_BURST_COOLDOWN : BossGearRules.STAFF_BIND_COOLDOWN);
		if (burst) {
			burst(serverWorld, user);
		} else {
			bind(serverWorld, user);
		}
		user.swing(hand, true);
		stack.hurtAndBreak(burst ? 3 : 1, user, player ->
				player.broadcastBreakEvent(hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND));
		return InteractionResultHolder.consume(stack);
	}

	private static void bind(ServerLevel world, Player user) {
		Vec3 start = user.getEyePosition();
		Vec3 reach = user.getViewVector(1.0F).scale(BossGearRules.STAFF_BIND_RANGE);
		Vec3 end = world.clip(new ClipContext(
				start, start.add(reach), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, user
		)).getLocation();
		EntityHitResult hit = ProjectileUtil.getEntityHitResult(
				world,
				user,
				start,
				end,
				user.getBoundingBox().expandTowards(reach).inflate(1.0D),
				entity -> entity instanceof LivingEntity living && EclipseScytheSlash.canHit(user, living),
				0.5F
		);
		if (hit != null && hit.getEntity() instanceof LivingEntity target) {
			end = target.getBoundingBox().getCenter();
			target.invulnerableTime = 0;
			target.hurt(world.damageSources().indirectMagic(user, user), BossGearRules.STAFF_BIND_DAMAGE);
			chill(target, user, BossGearRules.STAFF_BIND_TICKS, 9);
		}
		Vec3 line = end.subtract(start);
		int points = Math.max(1, (int) (line.length() * 2.0D));
		for (int i = 1; i <= points; i++) {
			Vec3 point = start.add(line.scale(i / (double) points));
			world.sendParticles(ParticleTypes.SNOWFLAKE, point.x, point.y - 0.2D, point.z, 1, 0.03D, 0.03D, 0.03D, 0.0D);
		}
		world.playSound(null, user.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.6F);
		world.playSound(null, user.blockPosition(), SoundEvents.PLAYER_HURT_FREEZE, SoundSource.PLAYERS, 0.7F, 1.2F);
	}

	private static void burst(ServerLevel world, Player user) {
		double radius = BossGearRules.STAFF_BURST_RADIUS;
		for (LivingEntity target : world.getEntitiesOfClass(
				LivingEntity.class,
				user.getBoundingBox().inflate(radius),
				entity -> EclipseScytheSlash.canHit(user, entity) && entity.distanceToSqr(user) <= radius * radius
		)) {
			target.invulnerableTime = 0;
			target.hurt(world.damageSources().indirectMagic(user, user), BossGearRules.STAFF_BURST_DAMAGE);
			chill(target, user, BossGearRules.STAFF_BIND_TICKS, 4);
			target.knockback(0.8D, user.getX() - target.getX(), user.getZ() - target.getZ());
		}
		world.sendParticles(ParticleTypes.SNOWFLAKE, user.getX(), user.getY() + 0.8D, user.getZ(), 160, radius * 0.45D, 0.6D, radius * 0.45D, 0.1D);
		world.sendParticles(ParticleTypes.CLOUD, user.getX(), user.getY() + 0.4D, user.getZ(), 40, radius * 0.4D, 0.2D, radius * 0.4D, 0.05D);
		world.playSound(null, user.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.2F, 0.6F);
		world.playSound(null, user.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.6F, 1.6F);
	}

	private static void chill(LivingEntity target, Player user, int ticks, int amplifier) {
		// 보스는 완전히 묶이지 않고 살짝 느려지기만 합니다.
		int slow = WitchDamage.isBoss(target) ? 0 : amplifier;
		target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, slow), user);
		target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, ticks, 0), user);
		if (target.canFreeze()) {
			target.setTicksFrozen(BossGearRules.STAFF_FREEZE_TICKS);
		}
	}

	@Override
	public boolean isValidRepairItem(ItemStack stack, ItemStack ingredient) {
		return ingredient.is(ModItems.AIR_SHARD) || super.isValidRepairItem(stack, ingredient);
	}

	@Override
	public int getEnchantmentValue() {
		return 15;
	}

	/**
	 * 극야의 지팡이 툴팁을 추가합니다.
	 *
	 * @param stack 아이템
	 * @param world 월드
	 * @param tooltip 툴팁
	 * @param context 문맥
	 */
	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
		WitchItemTooltips.addPair(tooltip, "boreal_staff");
		WitchItemTooltips.addUse(tooltip, "tooltip.witch_ward.boreal_staff.burst");
	}
}
