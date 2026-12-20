package net.haeun.witchward.client.render;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.client.model.ThornGolemModel;
import net.haeun.witchward.entity.ThornGolemEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

/**
 * 가시 골렘을 전용 모델과 텍스처로 그립니다.
 */
public class ThornGolemRenderer extends MobEntityRenderer<ThornGolemEntity, ThornGolemModel<ThornGolemEntity>> {
	private static final Identifier TEXTURE = WitchWardMod.id("textures/entity/thorn_golem.png");

	/**
	 * 가시 골렘 렌더러를 생성합니다.
	 *
	 * @param context 렌더러 컨텍스트
	 */
	public ThornGolemRenderer(EntityRendererFactory.Context context) {
		super(context, new ThornGolemModel<>(context.getPart(ThornGolemModel.LAYER_LOCATION)), 0.8F);
		this.addFeature(new ThornGolemGlowLayer(this));
	}

	/**
	 * 가시 골렘 텍스처를 반환합니다.
	 *
	 * @param entity 가시 골렘
	 * @return thorn_golem 텍스처
	 */
	@Override
	public Identifier getTexture(ThornGolemEntity entity) {
		return TEXTURE;
	}
}
