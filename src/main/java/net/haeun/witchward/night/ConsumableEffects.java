package net.haeun.witchward.night;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.furniture.FurnitureRules;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.World;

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
	public static ItemStack drinkMoonDew(ItemStack stack, World world, LivingEntity user) {
		if (!world.isClient) {
			user.heal(NightConsumableRules.DEW_HEAL);
			user.removeStatusEffect(StatusEffects.DARKNESS);
			user.removeStatusEffect(StatusEffects.POISON);
			user.removeStatusEffect(StatusEffects.SLOWNESS);
			user.addStatusEffect(effect(StatusEffects.NIGHT_VISION, NightConsumableRules.DEW_NIGHT_VISION_TICKS));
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
	public static ItemStack eatNightHerb(ItemStack stack, World world, LivingEntity user) {
		if (user instanceof PlayerEntity player) {
			boolean night = NightRules.isNight(world.getTimeOfDay());
			if (!world.isClient) {
				if (NightConsumableRules.herbGrantsRegen(night)) {
					player.addStatusEffect(effect(StatusEffects.REGENERATION, NightConsumableRules.HERB_REGEN_TICKS));
				} else {
					player.getHungerManager().add(
							NightConsumableRules.herbDayHunger(false),
							NightConsumableRules.HERB_DAY_SATURATION
					);
				}
				WitchWardMod.LOGGER.info("{} ate night herb at night={}", player.getName().getString(), night);
			}
			if (!player.getAbilities().creativeMode) {
				stack.decrement(1);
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
	public static ItemStack eatDriedNightHerb(ItemStack stack, World world, LivingEntity user) {
		if (user instanceof PlayerEntity player) {
			if (!world.isClient) {
				player.addStatusEffect(effect(StatusEffects.REGENERATION, FurnitureRules.DRIED_REGEN_TICKS));
				player.getHungerManager().add(FurnitureRules.DRIED_HUNGER, FurnitureRules.DRIED_SATURATION);
				WitchWardMod.LOGGER.info("{} ate dried night herb", player.getName().getString());
			}
			if (!player.getAbilities().creativeMode) {
				stack.decrement(1);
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
	public static ItemStack drinkMoonlightTea(ItemStack stack, World world, LivingEntity user) {
		if (!world.isClient) {
			int duration = NightConsumableRules.TEA_DURATION_TICKS;
			user.addStatusEffect(effect(StatusEffects.REGENERATION, duration));
			user.addStatusEffect(effect(StatusEffects.SPEED, duration));
			user.addStatusEffect(effect(StatusEffects.HASTE, duration));
			user.addStatusEffect(effect(StatusEffects.RESISTANCE, duration));
			WitchWardMod.LOGGER.info("{} drank moonlight tea", user.getName().getString());
		}
		return replaceWithBottle(stack, user);
	}

	private static StatusEffectInstance effect(net.minecraft.entity.effect.StatusEffect type, int duration) {
		return new StatusEffectInstance(type, duration, 0, false, true, true);
	}

	private static ItemStack replaceWithBottle(ItemStack stack, LivingEntity user) {
		PlayerEntity player = user instanceof PlayerEntity found ? found : null;
		if (player == null || !player.getAbilities().creativeMode) {
			stack.decrement(1);
		}
		ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);
		if (stack.isEmpty()) {
			return bottle;
		}
		if (player != null) {
			player.getInventory().offerOrDrop(bottle);
		}
		return stack;
	}
}
