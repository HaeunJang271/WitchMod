package net.haeun.witchward.client.render;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.client.model.ThornGolemModel;
import net.haeun.witchward.entity.ThornGolemEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * 가시 골렘을 전용 모델과 텍스처로 그립니다.
 */
public class ThornGolemRenderer extends MobRenderer<ThornGolemEntity, ThornGolemModel<ThornGolemEntity>> {
	private static final ResourceLocation TEXTURE = WitchWardMod.id("textures/entity/thorn_golem.png");

	/**
	 * 가시 골렘 렌더러를 생성합니다.
	 *
	 * @param context 렌더러 컨텍스트
	 */
	public ThornGolemRenderer(EntityRendererProvider.Context context) {
		super(context, new ThornGolemModel<>(context.bakeLayer(ThornGolemModel.LAYER_LOCATION)), 0.8F);
		this.addLayer(new ThornGolemGlowLayer(this));
	}

	/**
	 * 가시 골렘 텍스처를 반환합니다.
	 *
	 * @param entity 가시 골렘
	 * @return thorn_golem 텍스처
	 */
	@Override
	public ResourceLocation getTextureLocation(ThornGolemEntity entity) {
		return TEXTURE;
	}
}
