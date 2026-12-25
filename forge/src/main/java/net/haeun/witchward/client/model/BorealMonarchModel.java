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

public class BorealMonarchModel<T extends Monster> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation("witch_ward", "boreal_monarch"), "main");
    private final ModelPart robes, body, head, halo, rightArm, leftArm, rightLeg, leftLeg;

    public BorealMonarchModel(ModelPart root) {
        this.robes = root.getChild("robes");
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.halo = root.getChild("halo");
        this.rightArm = this.body.getChild("right_arm");
        this.leftArm = this.body.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition rightLeg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 97).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 10.0F, 5.0F), PartPose.offsetAndRotation(-4.5F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        rightLeg.addOrReplaceChild("r_knee", CubeListBuilder.create().texOffs(30, 119).addBox(-3.0F, 3.0F, -3.5F, 6.0F, 3.0F, 2.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        rightLeg.addOrReplaceChild("r_boot", CubeListBuilder.create().texOffs(96, 73).addBox(-3.0F, 9.0F, -3.5F, 6.0F, 3.0F, 6.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition leftLeg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 82).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 10.0F, 5.0F), PartPose.offsetAndRotation(4.5F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        leftLeg.addOrReplaceChild("l_knee", CubeListBuilder.create().texOffs(68, 33).addBox(-3.0F, 3.0F, -3.5F, 6.0F, 3.0F, 2.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        leftLeg.addOrReplaceChild("l_boot", CubeListBuilder.create().texOffs(34, 77).addBox(-3.0F, 9.0F, -3.5F, 6.0F, 3.0F, 6.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition robes = root.addOrReplaceChild("robes", CubeListBuilder.create().texOffs(0, 61).addBox(-7.0F, -1.0F, -4.0F, 14.0F, 3.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        robes.addOrReplaceChild("coat_l", CubeListBuilder.create().texOffs(94, 16).addBox(-11.0F, -1.0F, -5.0F, 4.0F, 16.0F, 8.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        robes.addOrReplaceChild("coat_r", CubeListBuilder.create().texOffs(0, 23).addBox(7.0F, -1.0F, -5.0F, 4.0F, 16.0F, 8.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        robes.addOrReplaceChild("tabard", CubeListBuilder.create().texOffs(110, 40).addBox(-4.0F, -1.0F, -6.0F, 8.0F, 19.0F, 1.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        robes.addOrReplaceChild("tabard_tip", CubeListBuilder.create().texOffs(96, 53).addBox(-2.5F, 18.0F, -6.0F, 5.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        robes.addOrReplaceChild("train", CubeListBuilder.create().texOffs(44, 0).addBox(-11.0F, 0.0F, 3.0F, 22.0F, 19.0F, 1.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        robes.addOrReplaceChild("train_tip_l", CubeListBuilder.create().texOffs(30, 124).addBox(-11.0F, 19.0F, 3.0F, 5.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        robes.addOrReplaceChild("train_tip_c", CubeListBuilder.create().texOffs(28, 86).addBox(-3.0F, 19.0F, 3.0F, 6.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        robes.addOrReplaceChild("train_tip_r", CubeListBuilder.create().texOffs(56, 115).addBox(6.0F, 19.0F, 3.0F, 5.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-7.0F, -15.0F, -4.0F, 14.0F, 15.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("chest_plate", CubeListBuilder.create().texOffs(0, 72).addBox(-8.0F, -14.0F, -5.0F, 16.0F, 9.0F, 1.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        body.addOrReplaceChild("abdomen", CubeListBuilder.create().texOffs(44, 86).addBox(-5.0F, -6.0F, -5.0F, 10.0F, 7.0F, 1.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        body.addOrReplaceChild("collar", CubeListBuilder.create().texOffs(24, 33).addBox(-6.0F, -16.0F, -5.5F, 12.0F, 3.0F, 10.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        body.addOrReplaceChild("back_collar", CubeListBuilder.create().texOffs(96, 60).addBox(-6.0F, -23.0F, 5.0F, 12.0F, 12.0F, 1.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        body.addOrReplaceChild("back_ice", CubeListBuilder.create().texOffs(76, 68).addBox(-4.0F, -13.0F, 4.0F, 8.0F, 10.0F, 2.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        body.addOrReplaceChild("spine_1", CubeListBuilder.create().texOffs(84, 33).addBox(-1.5F, -17.0F, 6.0F, 3.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        body.addOrReplaceChild("spine_2", CubeListBuilder.create().texOffs(68, 111).addBox(-1.0F, -21.0F, 6.0F, 2.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(90, 0).addBox(-5.0F, -7.0F, -4.0F, 10.0F, 8.0F, 8.0F), PartPose.offsetAndRotation(0.0F, -15.0F, -2.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("jaw_guard", CubeListBuilder.create().texOffs(0, 125).addBox(-4.0F, 0.0F, -5.0F, 8.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        head.addOrReplaceChild("hair_top", CubeListBuilder.create().texOffs(68, 40).addBox(-5.5F, -9.0F, -5.0F, 11.0F, 3.0F, 10.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        head.addOrReplaceChild("hair_l", CubeListBuilder.create().texOffs(20, 106).addBox(-7.0F, -6.0F, -5.0F, 2.0F, 9.0F, 3.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        head.addOrReplaceChild("hair_r", CubeListBuilder.create().texOffs(30, 106).addBox(5.0F, -6.0F, -5.0F, 2.0F, 9.0F, 3.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        head.addOrReplaceChild("hair_back", CubeListBuilder.create().texOffs(20, 90).addBox(-5.0F, -6.0F, 4.0F, 10.0F, 6.0F, 2.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        head.addOrReplaceChild("crown_band", CubeListBuilder.create().texOffs(44, 20).addBox(-7.0F, -9.5F, -6.0F, 14.0F, 2.0F, 11.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition cs1 = head.addOrReplaceChild("cs1", CubeListBuilder.create().texOffs(36, 98).addBox(-1.0F, -6.0F, -1.0F, 2.0F, 6.0F, 2.0F), PartPose.offsetAndRotation(-6.5F, -9.0F, -1.0F, 0.0F, 0.0F, -0.29F));
        PartDefinition cs2 = head.addOrReplaceChild("cs2", CubeListBuilder.create().texOffs(40, 108).addBox(-1.0F, -9.0F, -1.0F, 2.0F, 9.0F, 2.0F), PartPose.offsetAndRotation(-4.0F, -9.0F, -1.0F, 0.0F, 0.0F, -0.18F));
        PartDefinition cs3 = head.addOrReplaceChild("cs3", CubeListBuilder.create().texOffs(44, 94).addBox(-1.0F, -12.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offsetAndRotation(-1.4F, -9.0F, -1.0F, 0.0F, 0.0F, -0.06F));
        PartDefinition cs4 = head.addOrReplaceChild("cs4", CubeListBuilder.create().texOffs(52, 94).addBox(-1.0F, -12.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offsetAndRotation(1.4F, -9.0F, -1.0F, 0.0F, 0.0F, 0.06F));
        PartDefinition cs5 = head.addOrReplaceChild("cs5", CubeListBuilder.create().texOffs(48, 108).addBox(-1.0F, -9.0F, -1.0F, 2.0F, 9.0F, 2.0F), PartPose.offsetAndRotation(4.0F, -9.0F, -1.0F, 0.0F, 0.0F, 0.18F));
        PartDefinition cs6 = head.addOrReplaceChild("cs6", CubeListBuilder.create().texOffs(120, 73).addBox(-1.0F, -6.0F, -1.0F, 2.0F, 6.0F, 2.0F), PartPose.offsetAndRotation(6.5F, -9.0F, -1.0F, 0.0F, 0.0F, 0.29F));
        PartDefinition rightArm = body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(60, 53).addBox(-5.0F, -4.5F, -4.0F, 10.0F, 7.0F, 8.0F), PartPose.offsetAndRotation(-10.0F, -12.0F, 0.0F, 0.0F, 0.0F, 0.16F));
        rightArm.addOrReplaceChild("r_pauldron_top", CubeListBuilder.create().texOffs(102, 82).addBox(-4.0F, -6.5F, -3.0F, 7.0F, 2.0F, 6.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        rightArm.addOrReplaceChild("r_upper", CubeListBuilder.create().texOffs(60, 68).addBox(-2.0F, 2.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        rightArm.addOrReplaceChild("r_gauntlet", CubeListBuilder.create().texOffs(0, 112).addBox(-2.5F, 14.0F, -2.5F, 5.0F, 8.0F, 5.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        rightArm.addOrReplaceChild("r_hand", CubeListBuilder.create().texOffs(20, 98).addBox(-2.0F, 22.0F, -2.0F, 4.0F, 4.0F, 4.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition rightGlaive = rightArm.addOrReplaceChild("right_glaive", CubeListBuilder.create().texOffs(66, 84).addBox(-1.5F, -13.0F, 0.0F, 3.0F, 14.0F, 1.0F), PartPose.offsetAndRotation(-1.0F, -3.0F, 0.5F, 0.0F, 0.0F, -0.22F));
        rightGlaive.addOrReplaceChild("r_blade_side", CubeListBuilder.create().texOffs(60, 94).addBox(1.5F, -7.0F, 0.0F, 2.0F, 8.0F, 1.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition rightGlaiveTip = rightGlaive.addOrReplaceChild("right_glaive_tip", CubeListBuilder.create().texOffs(64, 103).addBox(-1.0F, -6.0F, 0.0F, 2.0F, 7.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -13.0F, 0.5F, 0.0F, 0.0F, -0.35F));
        PartDefinition leftArm = body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(24, 46).addBox(-5.0F, -4.5F, -4.0F, 10.0F, 7.0F, 8.0F), PartPose.offsetAndRotation(10.0F, -12.0F, 0.0F, 0.0F, 0.0F, -0.16F));
        leftArm.addOrReplaceChild("l_pauldron_top", CubeListBuilder.create().texOffs(76, 82).addBox(-3.0F, -6.5F, -3.0F, 7.0F, 2.0F, 6.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        leftArm.addOrReplaceChild("l_upper", CubeListBuilder.create().texOffs(44, 61).addBox(-2.0F, 2.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        leftArm.addOrReplaceChild("l_gauntlet", CubeListBuilder.create().texOffs(0, 47).addBox(-2.5F, 14.0F, -2.5F, 5.0F, 8.0F, 5.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        leftArm.addOrReplaceChild("l_hand", CubeListBuilder.create().texOffs(24, 23).addBox(-2.0F, 22.0F, -2.0F, 4.0F, 4.0F, 4.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition leftGlaive = leftArm.addOrReplaceChild("left_glaive", CubeListBuilder.create().texOffs(118, 16).addBox(-1.5F, -13.0F, 0.0F, 3.0F, 14.0F, 1.0F), PartPose.offsetAndRotation(1.0F, -3.0F, 0.5F, 0.0F, 0.0F, 0.22F));
        leftGlaive.addOrReplaceChild("l_blade_side", CubeListBuilder.create().texOffs(122, 60).addBox(-3.5F, -7.0F, 0.0F, 2.0F, 8.0F, 1.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition leftGlaiveTip = leftGlaive.addOrReplaceChild("left_glaive_tip", CubeListBuilder.create().texOffs(62, 119).addBox(-1.0F, -6.0F, 0.0F, 2.0F, 7.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -13.0F, 0.5F, 0.0F, 0.0F, 0.35F));
        PartDefinition halo = root.addOrReplaceChild("halo", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -20.0F, 7.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition shard0 = halo.addOrReplaceChild("shard0", CubeListBuilder.create().texOffs(60, 46).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F), PartPose.offsetAndRotation(-10.39F, 6.0F, 0.0F, 0.0F, 0.0F, -2.0944F));
        PartDefinition shard1 = halo.addOrReplaceChild("shard1", CubeListBuilder.create().texOffs(46, 119).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F), PartPose.offsetAndRotation(-11.82F, -2.08F, 0.0F, 0.0F, 0.0F, -1.3963F));
        PartDefinition shard2 = halo.addOrReplaceChild("shard2", CubeListBuilder.create().texOffs(20, 82).addBox(-1.0F, -6.0F, -1.0F, 2.0F, 6.0F, 2.0F), PartPose.offsetAndRotation(-7.71F, -9.19F, 0.0F, 0.0F, 0.0F, -0.6981F));
        PartDefinition shard3 = halo.addOrReplaceChild("shard3", CubeListBuilder.create().texOffs(20, 118).addBox(-1.5F, -8.0F, -1.0F, 3.0F, 8.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition shard4 = halo.addOrReplaceChild("shard4", CubeListBuilder.create().texOffs(118, 31).addBox(-1.0F, -6.0F, -1.0F, 2.0F, 6.0F, 2.0F), PartPose.offsetAndRotation(7.71F, -9.19F, 0.0F, 0.0F, 0.0F, 0.6981F));
        PartDefinition shard5 = halo.addOrReplaceChild("shard5", CubeListBuilder.create().texOffs(54, 119).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F), PartPose.offsetAndRotation(11.82F, -2.08F, 0.0F, 0.0F, 0.0F, 1.3963F));
        PartDefinition shard6 = halo.addOrReplaceChild("shard6", CubeListBuilder.create().texOffs(56, 108).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F), PartPose.offsetAndRotation(10.39F, 6.0F, 0.0F, 0.0F, 0.0F, 2.0944F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180F);
        this.head.xRot = headPitch * ((float) Math.PI / 180F);
        this.halo.zRot = ageInTicks * 0.025F;
        this.halo.y = -20.0F + Mth.sin(ageInTicks * 0.07F) * 1.2F;
        this.robes.xRot = Mth.sin(ageInTicks * 0.05F) * 0.025F;
        this.rightLeg.xRot = Mth.cos(limbSwing * 0.6F) * 0.6F * limbSwingAmount;
        this.leftLeg.xRot = Mth.cos(limbSwing * 0.6F + (float) Math.PI) * 0.6F * limbSwingAmount;
        this.rightArm.xRot = Mth.cos(limbSwing * 0.5F + (float) Math.PI) * 0.35F * limbSwingAmount;
        this.leftArm.xRot = Mth.cos(limbSwing * 0.5F) * 0.35F * limbSwingAmount;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float r, float g, float b, float a) {
        rightLeg.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        leftLeg.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        robes.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        body.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        halo.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
    }
}
