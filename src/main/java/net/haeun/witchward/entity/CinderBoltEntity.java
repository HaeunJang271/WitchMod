package net.haeun.witchward.entity;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.world.World;

/**
 * 잿불 임프의 화염구입니다. 자연 스폰 몹이 초원과 숲을 태우지 않도록 블록에는 불을 붙이지 않습니다.
 */
public class CinderBoltEntity extends SmallFireballEntity {
	/**
	 * 화염구를 만듭니다.
	 *
	 * @param world 월드
	 * @param owner 발사한 몹
	 * @param velocityX X 방향
	 * @param velocityY Y 방향
	 * @param velocityZ Z 방향
	 */
	public CinderBoltEntity(World world, LivingEntity owner, double velocityX, double velocityY, double velocityZ) {
		super(world, owner, velocityX, velocityY, velocityZ);
	}

	@Override
	protected void onBlockHit(BlockHitResult hit) {
		discard();
	}
}
