package net.haeun.witchward.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.Monster;

/**
 * 늪지 수확자 전용 모델입니다. 텍스처는 128×128, 발 위치는 y=24, 정면은 -Z입니다.
 */
public class SwampWidowModel<T extends Monster> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation("witch_ward", "swamp_widow"), "main");
    private final ModelPart thorax, abdomen, head, rightScythe, leftScythe, rightLeg0, leftLeg0, rightLeg1, leftLeg1, rightLeg2, leftLeg2, rightLeg3, leftLeg3;

    public SwampWidowModel(ModelPart root) {
        this.thorax = root.getChild("thorax");
        this.abdomen = root.getChild("abdomen");
        this.head = root.getChild("head");
        this.rightScythe = root.getChild("right_scythe");
        this.leftScythe = root.getChild("left_scythe");
        this.rightLeg0 = root.getChild("right_leg0");
        this.leftLeg0 = root.getChild("left_leg0");
        this.rightLeg1 = root.getChild("right_leg1");
        this.leftLeg1 = root.getChild("left_leg1");
        this.rightLeg2 = root.getChild("right_leg2");
        this.leftLeg2 = root.getChild("left_leg2");
        this.rightLeg3 = root.getChild("right_leg3");
        this.leftLeg3 = root.getChild("left_leg3");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("thorax", CubeListBuilder.create().texOffs(48, 0).addBox(-4F, -3F, -4F, 8F, 6F, 8F), PartPose.offsetAndRotation(0F, 15F, 0F, 0F, 0F, 0F));
        PartDefinition abdomen = root.addOrReplaceChild("abdomen", CubeListBuilder.create().texOffs(0, 0).addBox(-6F, -6F, 0F, 12F, 10F, 12F), PartPose.offsetAndRotation(0F, 14F, 3F, 0.25F, 0F, 0F));
        abdomen.addOrReplaceChild("moss_crest", CubeListBuilder.create().texOffs(28, 22).addBox(-4F, -2F, 0F, 8F, 2F, 8F), PartPose.offsetAndRotation(0F, -6F, 3F, 0F, 0F, 0F));
        abdomen.addOrReplaceChild("spore_l", CubeListBuilder.create().texOffs(104, 22).addBox(-1F, -3F, -1F, 2F, 3F, 2F), PartPose.offsetAndRotation(3F, -8F, 3F, 0F, 0F, 0.2F));
        abdomen.addOrReplaceChild("spore_r", CubeListBuilder.create().texOffs(96, 22).addBox(-1F, -4F, -1F, 2F, 4F, 2F), PartPose.offsetAndRotation(-2F, -8F, 7F, 0F, 0F, -0.25F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 22).addBox(-4F, -3F, -6F, 8F, 6F, 6F), PartPose.offsetAndRotation(0F, 16F, -4F, 0F, 0F, 0F));
        head.addOrReplaceChild("right_fang", CubeListBuilder.create().texOffs(112, 22).addBox(-0.5F, 0F, -0.5F, 1F, 4F, 1F), PartPose.offsetAndRotation(-2F, 2F, -6F, 0.2F, 0F, 0.1F));
        head.addOrReplaceChild("left_fang", CubeListBuilder.create().texOffs(112, 22).addBox(-0.5F, 0F, -0.5F, 1F, 4F, 1F), PartPose.offsetAndRotation(2F, 2F, -6F, 0.2F, 0F, -0.1F));
        PartDefinition rightScythe = root.addOrReplaceChild("right_scythe", CubeListBuilder.create().texOffs(60, 22).addBox(-1F, -1F, -7F, 2F, 2F, 7F), PartPose.offsetAndRotation(-3.5F, 14F, -4F, -0.9F, 0.25F, 0F));
        PartDefinition leftScythe = root.addOrReplaceChild("left_scythe", CubeListBuilder.create().texOffs(78, 22).addBox(-1F, -1F, -7F, 2F, 2F, 7F), PartPose.offsetAndRotation(3.5F, 14F, -4F, -0.9F, -0.25F, 0F));
        rightScythe.addOrReplaceChild("right_blade", CubeListBuilder.create().texOffs(80, 0).addBox(-0.5F, 0F, -10F, 1F, 3F, 10F), PartPose.offsetAndRotation(0F, 0F, -7F, 1.5F, 0F, 0F));
        leftScythe.addOrReplaceChild("left_blade", CubeListBuilder.create().texOffs(80, 0).addBox(-0.5F, 0F, -10F, 1F, 3F, 10F), PartPose.offsetAndRotation(0F, 0F, -7F, 1.5F, 0F, 0F));
        root.addOrReplaceChild("right_leg0", CubeListBuilder.create().texOffs(0, 34).addBox(-14F, -1F, -1F, 14F, 2F, 2F), PartPose.offsetAndRotation(-4F, 15F, 2.5F, 0F, 0.75F, -0.72F));
        root.addOrReplaceChild("left_leg0", CubeListBuilder.create().texOffs(32, 34).addBox(0F, -1F, -1F, 14F, 2F, 2F), PartPose.offsetAndRotation(4F, 15F, 2.5F, 0F, -0.75F, 0.72F));
        root.addOrReplaceChild("right_leg1", CubeListBuilder.create().texOffs(0, 34).addBox(-14F, -1F, -1F, 14F, 2F, 2F), PartPose.offsetAndRotation(-4F, 15F, 1F, 0F, 0.3F, -0.6F));
        root.addOrReplaceChild("left_leg1", CubeListBuilder.create().texOffs(32, 34).addBox(0F, -1F, -1F, 14F, 2F, 2F), PartPose.offsetAndRotation(4F, 15F, 1F, 0F, -0.3F, 0.6F));
        root.addOrReplaceChild("right_leg2", CubeListBuilder.create().texOffs(0, 34).addBox(-14F, -1F, -1F, 14F, 2F, 2F), PartPose.offsetAndRotation(-4F, 15F, -0.5F, 0F, -0.3F, -0.6F));
        root.addOrReplaceChild("left_leg2", CubeListBuilder.create().texOffs(32, 34).addBox(0F, -1F, -1F, 14F, 2F, 2F), PartPose.offsetAndRotation(4F, 15F, -0.5F, 0F, 0.3F, 0.6F));
        root.addOrReplaceChild("right_leg3", CubeListBuilder.create().texOffs(0, 34).addBox(-14F, -1F, -1F, 14F, 2F, 2F), PartPose.offsetAndRotation(-4F, 15F, -2F, 0F, -0.75F, -0.72F));
        root.addOrReplaceChild("left_leg3", CubeListBuilder.create().texOffs(32, 34).addBox(0F, -1F, -1F, 14F, 2F, 2F), PartPose.offsetAndRotation(4F, 15F, -2F, 0F, 0.75F, 0.72F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180F);
        this.head.xRot = headPitch * ((float) Math.PI / 180F);
        this.abdomen.xRot = 0.25F + Mth.sin(ageInTicks * 0.08F) * 0.04F;
        float reap = Mth.sin(ageInTicks * 0.12F) * 0.12F;
        this.rightScythe.xRot = -0.9F + reap;
        this.leftScythe.xRot = -0.9F - reap;
        float[] baseYaw = {0.75F, 0.3F, -0.3F, -0.75F};
        float[] baseRoll = {0.72F, 0.6F, 0.6F, 0.72F};
        ModelPart[] right = {this.rightLeg0, this.rightLeg1, this.rightLeg2, this.rightLeg3};
        ModelPart[] left = {this.leftLeg0, this.leftLeg1, this.leftLeg2, this.leftLeg3};
        for (int i = 0; i < right.length; i++) {
            float phase = i * (float) Math.PI * 0.5F;
            float swing = Mth.cos(limbSwing * 1.3324F + phase) * 0.4F * limbSwingAmount;
            float lift = Math.abs(Mth.sin(limbSwing * 0.6662F + phase)) * 0.4F * limbSwingAmount;
            right[i].yRot = baseYaw[i] + swing;
            left[i].yRot = -baseYaw[i] - swing;
            right[i].zRot = -baseRoll[i] + lift;
            left[i].zRot = baseRoll[i] - lift;
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float r, float g, float b, float a) {
        thorax.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        abdomen.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        head.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        rightScythe.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        leftScythe.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        rightLeg0.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        leftLeg0.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        rightLeg1.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        leftLeg1.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        rightLeg2.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        leftLeg2.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        rightLeg3.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        leftLeg3.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
    }
}
