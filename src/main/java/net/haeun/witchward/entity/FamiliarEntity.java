package net.haeun.witchward.entity;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.familiar.FamiliarKind;
import net.haeun.witchward.familiar.FamiliarOwlFlight;
import net.haeun.witchward.familiar.FamiliarPassives;
import net.haeun.witchward.familiar.FamiliarService;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.control.MoveControl;
import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SitGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.ai.pathing.EntityNavigation;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.EntityView;
import net.minecraft.world.World;

/**
 * 주인을 따라다니며 앉기와 종류 전환이 되는 사역마입니다.
 */
public class FamiliarEntity extends TameableEntity {
	private static final TrackedData<String> KIND = DataTracker.registerData(FamiliarEntity.class, TrackedDataHandlerRegistry.STRING);
	private boolean flying;

	/**
	 * 사역마 엔티티를 생성합니다.
	 *
	 * @param type 엔티티 타입
	 * @param world 월드
	 */
	public FamiliarEntity(EntityType<? extends FamiliarEntity> type, World world) {
		super(type, world);
		this.setTamed(true);
	}

	/**
	 * 사역마 기본 능력치를 만듭니다.
	 *
	 * @return 능력치 빌더
	 */
	public static DefaultAttributeContainer.Builder createFamiliarAttributes() {
		return createMobAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, 16.0D)
				.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.32D)
				.add(EntityAttributes.GENERIC_FLYING_SPEED, 0.6D)
				.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 32.0D);
	}

	/**
	 * 현재 종류를 반환합니다.
	 *
	 * @return 고양이 또는 부엉이
	 */
	public FamiliarKind getKind() {
		return FamiliarKind.fromId(this.dataTracker.get(KIND));
	}

	/**
	 * 종류를 바꿉니다.
	 *
	 * @param kind 새 종류
	 */
	public void setKind(FamiliarKind kind) {
		this.dataTracker.set(KIND, kind.id());
		this.flying = FamiliarOwlFlight.syncMode(this, this.flying);
	}

	/**
	 * 비행용 길찾기를 바꿉니다.
	 *
	 * @param navigation 새 길찾기
	 */
	public void setFamiliarNavigation(EntityNavigation navigation) {
		this.navigation = navigation;
	}

	/**
	 * 지상 길찾기를 다시 만듭니다.
	 *
	 * @return 기본 길찾기
	 */
	public EntityNavigation createFamiliarNavigation() {
		return super.createNavigation(this.getWorld());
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
	protected void initDataTracker() {
		super.initDataTracker();
		this.dataTracker.startTracking(KIND, FamiliarKind.CAT.id());
	}

	@Override
	protected void initGoals() {
		this.goalSelector.add(0, new SwimGoal(this));
		this.goalSelector.add(1, new SitGoal(this));
		this.goalSelector.add(2, new EscapeDangerGoal(this, 1.4D) {
			@Override
			public boolean canStart() {
				return FamiliarEntity.this.isCat() && super.canStart();
			}
		});
		this.goalSelector.add(3, new FollowOwnerGoal(this, 1.15D, 6.0F, 2.0F, false) {
			@Override
			public boolean canStart() {
				return FamiliarEntity.this.isCat() && super.canStart();
			}

			@Override
			public boolean shouldContinue() {
				return FamiliarEntity.this.isCat() && super.shouldContinue();
			}
		});
		this.goalSelector.add(4, new WanderAroundFarGoal(this, 0.9D) {
			@Override
			public boolean canStart() {
				return FamiliarEntity.this.isCat() && super.canStart();
			}
		});
		this.goalSelector.add(5, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
	}

	@Override
	public void tick() {
		super.tick();
		this.flying = FamiliarOwlFlight.syncMode(this, this.flying);
		if (this.getWorld().isClient) {
			return;
		}
		if (FamiliarService.discardIfDuplicate(this)) {
			return;
		}
		this.setInSittingPose(this.isSitting());
		FamiliarOwlFlight.tick(this);
		FamiliarPassives.tick(this);
	}

	@Override
	public ActionResult interactMob(PlayerEntity player, Hand hand) {
		if (!this.isTamed() || !this.isOwner(player)) {
			return super.interactMob(player, hand);
		}
		if (this.getWorld().isClient) {
			return ActionResult.SUCCESS;
		}
		this.setSitting(!this.isSitting());
		this.getNavigation().stop();
		this.setInSittingPose(this.isSitting());
		return ActionResult.CONSUME;
	}

	@Override
	public void writeCustomDataToNbt(NbtCompound nbt) {
		super.writeCustomDataToNbt(nbt);
		nbt.putString("FamiliarKind", getKind().id());
	}

	@Override
	public void readCustomDataFromNbt(NbtCompound nbt) {
		super.readCustomDataFromNbt(nbt);
		setKind(FamiliarKind.fromId(nbt.getString("FamiliarKind")));
		this.setTamed(true);
	}

	@Override
	public void onDeath(DamageSource damageSource) {
		FamiliarService.markDead(this);
		super.onDeath(damageSource);
	}

	@Override
	public boolean handleFallDamage(float fallDistance, float damageMultiplier, DamageSource damageSource) {
		if (!this.isCat()) {
			return false;
		}
		return super.handleFallDamage(fallDistance, damageMultiplier, damageSource);
	}

	@Override
	public boolean cannotDespawn() {
		return true;
	}

	@Override
	public boolean canImmediatelyDespawn(double distanceSquared) {
		return false;
	}

	@Override
	public boolean isBreedingItem(ItemStack stack) {
		return false;
	}

	@Nullable
	@Override
	public PassiveEntity createChild(ServerWorld world, PassiveEntity entity) {
		return null;
	}

	/**
	 * 1.20.1 Yarn에서 이름이 남지 않은 Tameable 월드 조회를 구현합니다.
	 *
	 * @return 현재 월드
	 */
	@Override
	public EntityView method_48926() {
		return this.getWorld();
	}
}
