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

public class ThornGolemModel<T extends Monster> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation("witch_ward", "thorn_golem"), "main");
    private final ModelPart torso, head, rightArm, leftArm, rightLeg, leftLeg;

    public ThornGolemModel(ModelPart root) {
        this.torso = root.getChild("torso");
        this.head = root.getChild("head");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition torso = root.addOrReplaceChild("torso", CubeListBuilder.create().texOffs(0, 0).addBox(-7F, -14F, -5F, 14F, 15F, 10F), PartPose.offsetAndRotation(0F, 10F, 0F, 0.0000F, 0.0000F, 0.0000F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(91, 0).addBox(-4F, -6F, -4F, 8F, 7F, 7F), PartPose.offsetAndRotation(0F, -5F, -2F, 0.0000F, 0.0000F, 0.0000F));
        PartDefinition rightArm = root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(18, 26).addBox(-3F, -1F, -3F, 6F, 19F, 6F), PartPose.offsetAndRotation(-10F, -2F, 0F, 0.0000F, 0.0000F, 0.0000F));
        PartDefinition leftArm = root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(0, 52).addBox(-3F, -1F, -3F, 6F, 19F, 6F), PartPose.offsetAndRotation(10F, -2F, 0F, 0.0000F, 0.0000F, 0.0000F));
        PartDefinition rightLeg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(91, 52).addBox(-3F, 0F, -3F, 6F, 13F, 6F), PartPose.offsetAndRotation(-4F, 11F, 0F, 0.0000F, 0.0000F, 0.0000F));
        PartDefinition leftLeg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 78).addBox(-3F, 0F, -3F, 6F, 13F, 6F), PartPose.offsetAndRotation(4F, 11F, 0F, 0.0000F, 0.0000F, 0.0000F));
        torso.addOrReplaceChild("rune_core", CubeListBuilder.create().texOffs(49, 0).addBox(-3F, -3F, -0.5F, 6F, 6F, 1F), PartPose.offsetAndRotation(0F, -8F, -5.2F, 0.0000F, 0.0000F, 0.0000F));
        torso.addOrReplaceChild("back_shrine", CubeListBuilder.create().texOffs(64, 0).addBox(-4F, -5F, -2F, 8F, 6F, 5F), PartPose.offsetAndRotation(0F, -14F, 3F, 0.0000F, 0.0000F, 0.0000F));
        head.addOrReplaceChild("antler_l", CubeListBuilder.create().texOffs(0, 26).addBox(-1F, -6F, -1F, 2F, 6F, 2F), PartPose.offsetAndRotation(-4F, -6F, 0F, 0.0000F, 0.0000F, -0.4189F));
        head.addOrReplaceChild("antler_r", CubeListBuilder.create().texOffs(9, 26).addBox(-1F, -6F, -1F, 2F, 6F, 2F), PartPose.offsetAndRotation(4F, -6F, 0F, 0.0000F, 0.0000F, 0.4189F));
        rightArm.addOrReplaceChild("right_shldr", CubeListBuilder.create().texOffs(43, 26).addBox(-4F, -3F, -4F, 8F, 7F, 8F), PartPose.offsetAndRotation(0F, -2F, 0F, 0.0000F, 0.0000F, -0.1396F));
        rightArm.addOrReplaceChild("right_fist", CubeListBuilder.create().texOffs(76, 26).addBox(-4F, 0F, -4F, 8F, 6F, 8F), PartPose.offsetAndRotation(0F, 16F, 0F, 0.0000F, 0.0000F, 0.0000F));
        leftArm.addOrReplaceChild("left_shldr", CubeListBuilder.create().texOffs(25, 52).addBox(-4F, -3F, -4F, 8F, 7F, 8F), PartPose.offsetAndRotation(0F, -2F, 0F, 0.0000F, 0.0000F, 0.1396F));
        leftArm.addOrReplaceChild("left_fist", CubeListBuilder.create().texOffs(58, 52).addBox(-4F, 0F, -4F, 8F, 6F, 8F), PartPose.offsetAndRotation(0F, 16F, 0F, 0.0000F, 0.0000F, 0.0000F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180F);
        this.head.xRot = headPitch * ((float) Math.PI / 180F);
        this.rightLeg.xRot = Mth.cos(limbSwing * 0.6F) * 0.7F * limbSwingAmount;
        this.leftLeg.xRot = Mth.cos(limbSwing * 0.6F + (float) Math.PI) * 0.7F * limbSwingAmount;
        this.rightArm.xRot = Mth.cos(limbSwing * 0.6F + (float) Math.PI) * 0.9F * limbSwingAmount;
        this.leftArm.xRot = Mth.cos(limbSwing * 0.6F) * 0.9F * limbSwingAmount;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float r, float g, float b, float a) {
        torso.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        head.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        rightArm.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        leftArm.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        rightLeg.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        leftLeg.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
    }
}
