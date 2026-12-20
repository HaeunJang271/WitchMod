package net.haeun.witchward.night;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.furniture.FurnitureRules;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * 달빛 이슬, 밤의 허브, 달빛 허브차의 섭취 효과입니다.
 */
public final class ConsumableEffects {
	private ConsumableEffects() {
	}

	/**
	 * 달빛 이슬을 마시고 빈 유리병을 돌려줍니다.
	 *
	 * @param stack 마신 아이템
	 * @param world 월드
	 * @param user 사용자
	 * @return 남은 아이템 또는 유리병
	 */
	public static ItemStack drinkMoonDew(ItemStack stack, Level world, LivingEntity user) {
		if (!world.isClientSide) {
			user.heal(NightConsumableRules.DEW_HEAL);
			user.removeEffect(MobEffects.DARKNESS);
			user.removeEffect(MobEffects.POISON);
			user.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
			user.addEffect(effect(MobEffects.NIGHT_VISION, NightConsumableRules.DEW_NIGHT_VISION_TICKS));
			WitchWardMod.LOGGER.info("{} drank moon dew", user.getName().getString());
		}
		return replaceWithBottle(stack, user);
	}

	/**
	 * 밤의 허브를 먹습니다.
	 *
	 * @param stack 먹은 아이템
	 * @param world 월드
	 * @param user 사용자
	 * @return 남은 아이템
	 */
	public static ItemStack eatNightHerb(ItemStack stack, Level world, LivingEntity user) {
		if (user instanceof Player player) {
			boolean night = NightRules.isNight(world.getDayTime());
			if (!world.isClientSide) {
				if (NightConsumableRules.herbGrantsRegen(night)) {
					player.addEffect(effect(MobEffects.REGENERATION, NightConsumableRules.HERB_REGEN_TICKS));
				} else {
					player.getFoodData().eat(
							NightConsumableRules.herbDayHunger(false),
							NightConsumableRules.HERB_DAY_SATURATION
					);
				}
				WitchWardMod.LOGGER.info("{} ate night herb at night={}", player.getName().getString(), night);
			}
			if (!player.getAbilities().instabuild) {
				stack.shrink(1);
			}
		}
		return stack;
	}

	/**
	 * 말린 밤의 허브를 먹습니다. 밤낮과 관계없이 재생과 허기를 줍니다.
	 *
	 * @param stack 먹은 아이템
	 * @param world 월드
	 * @param user 사용자
	 * @return 남은 아이템
	 */
	public static ItemStack eatDriedNightHerb(ItemStack stack, Level world, LivingEntity user) {
		if (user instanceof Player player) {
			if (!world.isClientSide) {
				player.addEffect(effect(MobEffects.REGENERATION, FurnitureRules.DRIED_REGEN_TICKS));
				player.getFoodData().eat(FurnitureRules.DRIED_HUNGER, FurnitureRules.DRIED_SATURATION);
				WitchWardMod.LOGGER.info("{} ate dried night herb", player.getName().getString());
			}
			if (!player.getAbilities().instabuild) {
				stack.shrink(1);
			}
		}
		return stack;
	}

	/**
	 * 달빛 허브차를 마시고 빈 유리병을 돌려줍니다.
	 *
	 * @param stack 마신 아이템
	 * @param world 월드
	 * @param user 사용자
	 * @return 남은 아이템 또는 유리병
	 */
	public static ItemStack drinkMoonlightTea(ItemStack stack, Level world, LivingEntity user) {
		if (!world.isClientSide) {
			int duration = NightConsumableRules.TEA_DURATION_TICKS;
			user.addEffect(effect(MobEffects.REGENERATION, duration));
			user.addEffect(effect(MobEffects.MOVEMENT_SPEED, duration));
			user.addEffect(effect(MobEffects.DIG_SPEED, duration));
			user.addEffect(effect(MobEffects.DAMAGE_RESISTANCE, duration));
			WitchWardMod.LOGGER.info("{} drank moonlight tea", user.getName().getString());
		}
		return replaceWithBottle(stack, user);
	}

	private static MobEffectInstance effect(net.minecraft.world.effect.MobEffect type, int duration) {
		return new MobEffectInstance(type, duration, 0, false, true, true);
	}

	private static ItemStack replaceWithBottle(ItemStack stack, LivingEntity user) {
		Player player = user instanceof Player found ? found : null;
		if (player == null || !player.getAbilities().instabuild) {
			stack.shrink(1);
		}
		ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);
		if (stack.isEmpty()) {
			return bottle;
		}
		if (player != null) {
			player.getInventory().placeItemBackInInventory(bottle);
		}
		return stack;
	}
}
