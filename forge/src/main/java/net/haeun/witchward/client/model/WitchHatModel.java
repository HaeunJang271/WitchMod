package net.haeun.witchward.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.haeun.witchward.WitchWardMod;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.LivingEntity;

/**
 * 뾰족하고 살짝 휜 마녀 모자 모델입니다.
 * 텍스처: {@code textures/models/armor/witch_hat_model.png}
 */
public class WitchHatModel extends Model {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(WitchWardMod.id("witch_hat"), "main");
	private static final float HEAD_TOP_OFFSET = -7.5F;

	private final ModelPart root;
	private final ModelPart hatGroup;

	/**
	 * 구운 모델 파트로 모자 모델을 만듭니다.
	 *
	 * @param root 루트 파트
	 */
	public WitchHatModel(ModelPart root) {
		super(RenderType::entityCutoutNoCull);
		this.root = root;
		this.hatGroup = root.getChild("hat_group");
	}

	/**
	 * 모자 큐브 UV를 정의합니다.
	 * 챙, 띠, 원뿔이 서로 맞닿도록 쌓습니다.
	 *
	 * @return 텍스처 모델 데이터
	 */
	public static LayerDefinition getTexturedModelData() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition root = data.getRoot();
		PartDefinition hat = root.addOrReplaceChild("hat_group", CubeListBuilder.create(), PartPose.offset(0.0F, -7.5F, 0.0F));
		hat.addOrReplaceChild(
				"brim",
				CubeListBuilder.create().texOffs(0, 0).addBox(-7.0F, -1.0F, -7.0F, 14.0F, 1.0F, 14.0F),
				PartPose.ZERO
		);
		hat.addOrReplaceChild(
				"band",
				CubeListBuilder.create().texOffs(0, 16).addBox(-4.5F, -3.0F, -4.5F, 9.0F, 2.0F, 9.0F),
				PartPose.ZERO
		);
		hat.addOrReplaceChild(
				"mid",
				CubeListBuilder.create().texOffs(0, 28).addBox(-3.5F, -7.0F, -3.5F, 7.0F, 4.0F, 7.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.3F, -0.08F, 0.0F, 0.04F)
		);
		hat.addOrReplaceChild(
				"upper",
				CubeListBuilder.create().texOffs(30, 28).addBox(-2.5F, -4.0F, -2.5F, 5.0F, 4.0F, 5.0F),
				PartPose.offsetAndRotation(0.3F, -6.8F, 0.9F, -0.22F, 0.0F, 0.12F)
		);
		hat.addOrReplaceChild(
				"tip",
				CubeListBuilder.create().texOffs(0, 40).addBox(-1.5F, -4.0F, -1.5F, 3.0F, 4.0F, 3.0F),
				PartPose.offsetAndRotation(0.8F, -10.6F, 2.2F, -0.45F, 0.0F, 0.18F)
		);
		return LayerDefinition.create(data, 64, 64);
	}

	/**
	 * 플레이어 머리 회전에 모자를 맞추고, 챙이 머리 맨 위에 오게 합니다.
	 *
	 * @param parent 바이페드 모델
	 * @param <T> 엔티티 타입
	 */
	public <T extends LivingEntity> void copyHeadTransform(HumanoidModel<T> parent) {
		this.hatGroup.copyFrom(parent.head);
		this.hatGroup.y += HEAD_TOP_OFFSET;
	}

	@Override
	public void renderToBuffer(
			PoseStack matrices,
			VertexConsumer vertices,
			int light,
			int overlay,
			float red,
			float green,
			float blue,
			float alpha
	) {
		this.root.render(matrices, vertices, light, overlay, red, green, blue, alpha);
	}
}
