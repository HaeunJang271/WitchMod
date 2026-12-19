package net.haeun.witchward.entity;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.familiar.FamiliarKind;
import net.haeun.witchward.familiar.FamiliarOwlFlight;
import net.haeun.witchward.familiar.FamiliarPassives;
import net.haeun.witchward.familiar.FamiliarService;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * 주인을 따라다니며 앉기와 종류 전환이 되는 사역마입니다.
 */
public class FamiliarEntity extends TamableAnimal {
	private static final EntityDataAccessor<String> KIND = SynchedEntityData.defineId(FamiliarEntity.class, EntityDataSerializers.STRING);
	private boolean flying;

	/**
	 * 사역마 엔티티를 생성합니다.
	 *
	 * @param type 엔티티 타입
	 * @param world 월드
	 */
	public FamiliarEntity(EntityType<? extends FamiliarEntity> type, Level world) {
		super(type, world);
		this.setTame(true);
	}

	/**
	 * 사역마 기본 능력치를 만듭니다.
	 *
	 * @return 능력치 빌더
	 */
	public static AttributeSupplier.Builder createFamiliarAttributes() {
		return createMobAttributes()
				.add(Attributes.MAX_HEALTH, 16.0D)
				.add(Attributes.MOVEMENT_SPEED, 0.32D)
				.add(Attributes.FLYING_SPEED, 0.6D)
				.add(Attributes.FOLLOW_RANGE, 32.0D);
	}

	/**
	 * 현재 종류를 반환합니다.
	 *
	 * @return 고양이 또는 부엉이
	 */
	public FamiliarKind getKind() {
		return FamiliarKind.fromId(this.entityData.get(KIND));
	}

	/**
	 * 종류를 바꿉니다.
	 *
	 * @param kind 새 종류
	 */
	public void setKind(FamiliarKind kind) {
		this.entityData.set(KIND, kind.id());
		this.flying = FamiliarOwlFlight.syncMode(this, this.flying);
	}

	/**
	 * 비행용 길찾기를 바꿉니다.
	 *
	 * @param navigation 새 길찾기
	 */
	public void setFamiliarNavigation(PathNavigation navigation) {
		this.navigation = navigation;
	}

	/**
	 * 지상 길찾기를 다시 만듭니다.
	 *
	 * @return 기본 길찾기
	 */
	public PathNavigation createFamiliarNavigation() {
		return super.createNavigation(this.level());
	}

	/**
	 * 이동 제어기를 바꿉니다.
	 *
	 * @param moveControl 새 제어기
	 */
	public void setFamiliarMoveControl(MoveControl moveControl) {
		this.moveControl = moveControl;
	}

	/**
	 * 고양이 사역마인지 확인합니다.
	 *
	 * @return 고양이면 true
	 */
	public boolean isCat() {
		return getKind() == FamiliarKind.CAT;
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(KIND, FamiliarKind.CAT.id());
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
		this.goalSelector.addGoal(2, new PanicGoal(this, 1.4D) {
			@Override
			public boolean canUse() {
				return FamiliarEntity.this.isCat() && super.canUse();
			}
		});
		this.goalSelector.addGoal(3, new FollowOwnerGoal(this, 1.15D, 6.0F, 2.0F, false) {
			@Override
			public boolean canUse() {
				return FamiliarEntity.this.isCat() && super.canUse();
			}

			@Override
			public boolean canContinueToUse() {
				return FamiliarEntity.this.isCat() && super.canContinueToUse();
			}
		});
		this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.9D) {
			@Override
			public boolean canUse() {
				return FamiliarEntity.this.isCat() && super.canUse();
			}
		});
		this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
	}

	@Override
	public void tick() {
		super.tick();
		this.flying = FamiliarOwlFlight.syncMode(this, this.flying);
		if (this.level().isClientSide) {
			return;
		}
		if (FamiliarService.discardIfDuplicate(this)) {
			return;
		}
		this.setInSittingPose(this.isOrderedToSit());
		FamiliarOwlFlight.tick(this);
		FamiliarPassives.tick(this);
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		if (!this.isTame() || !this.isOwnedBy(player)) {
			return super.mobInteract(player, hand);
		}
		if (this.level().isClientSide) {
			return InteractionResult.SUCCESS;
		}
		this.setOrderedToSit(!this.isOrderedToSit());
		this.getNavigation().stop();
		this.setInSittingPose(this.isOrderedToSit());
		return InteractionResult.CONSUME;
	}

	@Override
	public void addAdditionalSaveData(CompoundTag nbt) {
		super.addAdditionalSaveData(nbt);
		nbt.putString("FamiliarKind", getKind().id());
	}

	@Override
	public void readAdditionalSaveData(CompoundTag nbt) {
		super.readAdditionalSaveData(nbt);
		setKind(FamiliarKind.fromId(nbt.getString("FamiliarKind")));
		this.setTame(true);
	}

	@Override
	public void die(DamageSource damageSource) {
		FamiliarService.markDead(this);
		super.die(damageSource);
	}

	@Override
	public boolean causeFallDamage(float fallDistance, float damageMultiplier, DamageSource damageSource) {
		if (!this.isCat()) {
			return false;
		}
		return super.causeFallDamage(fallDistance, damageMultiplier, damageSource);
	}

	@Override
	public boolean requiresCustomPersistence() {
		return true;
	}

	@Override
	public boolean removeWhenFarAway(double distanceSquared) {
		return false;
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return false;
	}

	@Nullable
	@Override
	public AgeableMob getBreedOffspring(ServerLevel world, AgeableMob entity) {
		return null;
	}
}
