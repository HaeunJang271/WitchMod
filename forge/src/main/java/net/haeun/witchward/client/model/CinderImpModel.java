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
 * 잿불 임프 전용 모델입니다. 텍스처는 128×128, 발 위치는 y=24, 정면은 -Z입니다.
 */
public class CinderImpModel<T extends Monster> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation("witch_ward", "cinder_imp"), "main");
    private final ModelPart body, head, rightArm, leftArm, rightLeg, leftLeg, rightWing, leftWing, tail;

    public CinderImpModel(ModelPart root) {
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
        this.rightWing = this.body.getChild("right_wing");
        this.leftWing = this.body.getChild("left_wing");
        this.tail = this.body.getChild("tail");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(28, 0).addBox(-3F, -1F, -2F, 6F, 6F, 4F), PartPose.offsetAndRotation(0F, 16F, 0F, 0F, 0F, 0F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -6F, -3.5F, 7F, 6F, 7F), PartPose.offsetAndRotation(0F, 15F, 0F, 0F, 0F, 0F));
        head.addOrReplaceChild("right_horn", CubeListBuilder.create().texOffs(88, 0).addBox(-1F, -4F, -1F, 2F, 4F, 2F), PartPose.offsetAndRotation(-2.5F, -5F, -1F, -0.35F, 0F, -0.35F));
        head.addOrReplaceChild("left_horn", CubeListBuilder.create().texOffs(88, 0).addBox(-1F, -4F, -1F, 2F, 4F, 2F), PartPose.offsetAndRotation(2.5F, -5F, -1F, -0.35F, 0F, 0.35F));
        head.addOrReplaceChild("right_ear", CubeListBuilder.create().texOffs(116, 0).addBox(-3F, -1F, -0.5F, 3F, 2F, 1F), PartPose.offsetAndRotation(-3.5F, -3F, 0F, 0F, 0.4F, 0F));
        head.addOrReplaceChild("left_ear", CubeListBuilder.create().texOffs(0, 13).addBox(0F, -1F, -0.5F, 3F, 2F, 1F), PartPose.offsetAndRotation(3.5F, -3F, 0F, 0F, -0.4F, 0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(48, 0).addBox(-1F, -1F, -1F, 2F, 6F, 2F), PartPose.offsetAndRotation(-4F, 16F, 0F, 0F, 0F, 0.15F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(48, 0).addBox(-1F, -1F, -1F, 2F, 6F, 2F), PartPose.offsetAndRotation(4F, 16F, 0F, 0F, 0F, -0.15F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(96, 0).addBox(-1F, 0F, -1F, 2F, 4F, 2F), PartPose.offsetAndRotation(-1.7F, 20F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(96, 0).addBox(-1F, 0F, -1F, 2F, 4F, 2F), PartPose.offsetAndRotation(1.7F, 20F, 0F, 0F, 0F, 0F));
        body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(56, 0).addBox(-8F, -4F, 0F, 8F, 7F, 1F), PartPose.offsetAndRotation(-1F, 0F, 2F, 0.1F, 0.55F, 0F));
        body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(56, 0).addBox(0F, -4F, 0F, 8F, 7F, 1F), PartPose.offsetAndRotation(1F, 0F, 2F, 0.1F, -0.55F, 0F));
        PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(74, 0).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 6F), PartPose.offsetAndRotation(0F, 4F, 2F, 0.45F, 0F, 0F));
        tail.addOrReplaceChild("tail_flame", CubeListBuilder.create().texOffs(104, 0).addBox(-1.5F, -1.5F, -0.5F, 3F, 3F, 3F), PartPose.offsetAndRotation(0F, 0F, 6F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180F);
        this.head.xRot = headPitch * ((float) Math.PI / 180F);
        this.rightArm.xRot = Mth.cos(limbSwing * 0.9F + (float) Math.PI) * 1.1F * limbSwingAmount;
        this.leftArm.xRot = Mth.cos(limbSwing * 0.9F) * 1.1F * limbSwingAmount;
        this.rightLeg.xRot = Mth.cos(limbSwing * 0.9F) * 1.2F * limbSwingAmount;
        this.leftLeg.xRot = Mth.cos(limbSwing * 0.9F + (float) Math.PI) * 1.2F * limbSwingAmount;
        float flap = Mth.sin(ageInTicks * 0.6F) * 0.35F;
        this.rightWing.yRot = 0.55F + flap;
        this.leftWing.yRot = -0.55F - flap;
        this.tail.yRot = Mth.sin(ageInTicks * 0.15F) * 0.4F;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float r, float g, float b, float a) {
        body.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        head.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        rightArm.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        leftArm.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        rightLeg.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        leftLeg.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
    }
}
