package net.haeun.witchward.client.render;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.client.model.AshenWraithModel;
import net.haeun.witchward.entity.AshenWraithEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

/**
 * 잿빛 망령을 전용 모델과 텍스처로 그립니다.
 */
public class AshenWraithRenderer extends MobEntityRenderer<AshenWraithEntity, AshenWraithModel<AshenWraithEntity>> {
	private static final Identifier TEXTURE = WitchWardMod.id("textures/entity/ashen_wraith.png");

	/**
	 * 잿빛 망령 렌더러를 생성합니다.
	 *
	 * @param context 렌더러 컨텍스트
	 */
	public AshenWraithRenderer(EntityRendererFactory.Context context) {
		super(context, new AshenWraithModel<>(context.getPart(AshenWraithModel.LAYER_LOCATION)), 0.5F);
		this.addFeature(new AshenWraithGlowLayer(this));
	}

	/**
	 * 잿빛 망령 텍스처를 반환합니다.
	 *
	 * @param entity 잿빛 망령
	 * @return ashen_wraith 텍스처
	 */
	@Override
	public Identifier getTexture(AshenWraithEntity entity) {
		return TEXTURE;
	}
}
