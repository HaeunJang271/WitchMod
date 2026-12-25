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
 * 서리 망령 전용 모델입니다. 텍스처는 128×128, 발 위치는 y=24, 정면은 -Z입니다.
 */
public class FrostRevenantModel<T extends Monster> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation("witch_ward", "frost_revenant"), "main");
    private final ModelPart body, head, rightArm, leftArm, rightLeg, leftLeg, cape;

    public FrostRevenantModel(ModelPart root) {
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
        this.cape = this.body.getChild("cape");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(60, 0).addBox(-4F, 0F, -2.5F, 8F, 12F, 5F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        body.addOrReplaceChild("cape", CubeListBuilder.create().texOffs(38, 0).addBox(-5F, 0F, 0F, 10F, 18F, 1F), PartPose.offsetAndRotation(0F, 0F, 2.5F, 0.12F, 0F, 0F));
        body.addOrReplaceChild("tabard", CubeListBuilder.create().texOffs(68, 22).addBox(-4.5F, 0F, -3F, 9F, 6F, 6F), PartPose.offsetAndRotation(0F, 12F, 0F, 0F, 0F, 0F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(86, 0).addBox(-4F, -8F, -4F, 8F, 8F, 8F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        head.addOrReplaceChild("helm", CubeListBuilder.create().texOffs(32, 22).addBox(-4.5F, -1F, -4.5F, 9F, 4F, 9F), PartPose.offsetAndRotation(0F, -8F, 0F, 0F, 0F, 0F));
        head.addOrReplaceChild("spike_c", CubeListBuilder.create().texOffs(24, 38).addBox(-1F, -7F, -1F, 2F, 7F, 2F), PartPose.offsetAndRotation(0F, -9F, -2F, -0.1F, 0F, 0F));
        head.addOrReplaceChild("spike_r", CubeListBuilder.create().texOffs(32, 38).addBox(-1F, -5F, -1F, 2F, 5F, 2F), PartPose.offsetAndRotation(-3F, -9F, -1F, -0.1F, 0F, -0.3F));
        head.addOrReplaceChild("spike_l", CubeListBuilder.create().texOffs(32, 38).addBox(-1F, -5F, -1F, 2F, 5F, 2F), PartPose.offsetAndRotation(3F, -9F, -1F, -0.1F, 0F, 0.3F));
        PartDefinition rightArm = root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 22).addBox(-2F, -2F, -2F, 4F, 12F, 4F), PartPose.offsetAndRotation(-6F, 2F, 0F, 0F, 0F, 0F));
        PartDefinition leftArm = root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(0, 22).addBox(-2F, -2F, -2F, 4F, 12F, 4F), PartPose.offsetAndRotation(6F, 2F, 0F, 0F, 0F, 0F));
        PartDefinition rightPauldron = rightArm.addOrReplaceChild("right_pauldron", CubeListBuilder.create().texOffs(98, 22).addBox(-3.5F, -2F, -3F, 6F, 4F, 6F), PartPose.offsetAndRotation(0F, -2F, 0F, 0F, 0F, -0.15F));
        PartDefinition leftPauldron = leftArm.addOrReplaceChild("left_pauldron", CubeListBuilder.create().texOffs(0, 38).addBox(-2.5F, -2F, -3F, 6F, 4F, 6F), PartPose.offsetAndRotation(0F, -2F, 0F, 0F, 0F, 0.15F));
        rightPauldron.addOrReplaceChild("shard_r", CubeListBuilder.create().texOffs(54, 38).addBox(-1F, -4F, -1F, 2F, 4F, 2F), PartPose.offsetAndRotation(-2F, -2F, 0F, 0F, 0F, -0.4F));
        leftPauldron.addOrReplaceChild("shard_l", CubeListBuilder.create().texOffs(54, 38).addBox(-1F, -4F, -1F, 2F, 4F, 2F), PartPose.offsetAndRotation(2F, -2F, 0F, 0F, 0F, 0.4F));
        rightArm.addOrReplaceChild("blade_grip", CubeListBuilder.create().texOffs(40, 38).addBox(-1F, -1F, -3F, 2F, 2F, 5F), PartPose.offsetAndRotation(0F, 9F, 0F, 0F, 0F, 0F));
        rightArm.addOrReplaceChild("blade", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -2F, -18F, 1F, 4F, 18F), PartPose.offsetAndRotation(0F, 9F, -3F, 0F, 0F, 0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(16, 22).addBox(-2F, 0F, -2F, 4F, 12F, 4F), PartPose.offsetAndRotation(-2F, 12F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(16, 22).addBox(-2F, 0F, -2F, 4F, 12F, 4F), PartPose.offsetAndRotation(2F, 12F, 0F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180F);
        this.head.xRot = headPitch * ((float) Math.PI / 180F);
        this.rightLeg.xRot = Mth.cos(limbSwing * 0.6662F) * 1.0F * limbSwingAmount;
        this.leftLeg.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.0F * limbSwingAmount;
        this.rightArm.xRot = -0.25F + Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 0.5F * limbSwingAmount;
        this.leftArm.xRot = Mth.cos(limbSwing * 0.6662F) * 0.7F * limbSwingAmount;
        if (this.attackTime > 0.0F) {
            this.rightArm.xRot -= Mth.sin(this.attackTime * (float) Math.PI) * 1.6F;
        }
        this.cape.xRot = 0.12F + limbSwingAmount * 0.5F + Mth.sin(ageInTicks * 0.07F) * 0.05F;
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
