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
 * 공허의 시종 전용 모델입니다. 텍스처는 128×128, 발 위치는 y=24, 정면은 -Z입니다.
 */
public class VoidAcolyteModel<T extends Monster> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation("witch_ward", "void_acolyte"), "main");
    private final ModelPart body, head, rightArm, leftArm, shards, skirt;

    public VoidAcolyteModel(ModelPart root) {
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.shards = root.getChild("shards");
        this.skirt = this.body.getChild("skirt");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(36, 0).addBox(-4F, 0F, -2.5F, 8F, 11F, 5F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        body.addOrReplaceChild("skirt", CubeListBuilder.create().texOffs(0, 0).addBox(-5F, 0F, -4F, 10F, 11F, 8F), PartPose.offsetAndRotation(0F, 11F, 0F, 0F, 0F, 0F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 19).addBox(-3.5F, -7F, -3.5F, 7F, 7F, 7F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        head.addOrReplaceChild("hood_top", CubeListBuilder.create().texOffs(28, 19).addBox(-4.5F, -2F, -4.5F, 9F, 2F, 9F), PartPose.offsetAndRotation(0F, -7F, 0F, 0F, 0F, 0F));
        head.addOrReplaceChild("hood_right", CubeListBuilder.create().texOffs(62, 0).addBox(-0.5F, 0F, -4.5F, 1F, 7F, 9F), PartPose.offsetAndRotation(-4F, -7F, 0F, 0F, 0F, 0F));
        head.addOrReplaceChild("hood_left", CubeListBuilder.create().texOffs(82, 0).addBox(-0.5F, 0F, -4.5F, 1F, 7F, 9F), PartPose.offsetAndRotation(4F, -7F, 0F, 0F, 0F, 0F));
        head.addOrReplaceChild("hood_back", CubeListBuilder.create().texOffs(0, 33).addBox(-3.5F, 0F, -0.5F, 7F, 8F, 1F), PartPose.offsetAndRotation(0F, -7F, 4F, 0F, 0F, 0F));
        head.addOrReplaceChild("hood_tip", CubeListBuilder.create().texOffs(16, 33).addBox(-2F, -2F, 0F, 4F, 4F, 5F), PartPose.offsetAndRotation(0F, -8F, 4F, -0.6F, 0F, 0F));
        PartDefinition rightArm = root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(64, 19).addBox(-1.5F, -1.5F, -1.5F, 3F, 8F, 3F), PartPose.offsetAndRotation(-5.5F, 1.5F, 0F, -0.9F, 0.2F, 0F));
        PartDefinition leftArm = root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(76, 19).addBox(-1.5F, -1.5F, -1.5F, 3F, 8F, 3F), PartPose.offsetAndRotation(5.5F, 1.5F, 0F, -0.9F, -0.2F, 0F));
        rightArm.addOrReplaceChild("right_sleeve", CubeListBuilder.create().texOffs(88, 19).addBox(-2.5F, 0F, -2.5F, 5F, 5F, 5F), PartPose.offsetAndRotation(0F, 5F, 0F, 0F, 0F, 0F));
        leftArm.addOrReplaceChild("left_sleeve", CubeListBuilder.create().texOffs(108, 19).addBox(-2.5F, 0F, -2.5F, 5F, 5F, 5F), PartPose.offsetAndRotation(0F, 5F, 0F, 0F, 0F, 0F));
        rightArm.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(42, 33).addBox(-1F, 0F, -1F, 2F, 2F, 2F), PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, 0F));
        leftArm.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(50, 33).addBox(-1F, 0F, -1F, 2F, 2F, 2F), PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, 0F));
        PartDefinition shards = root.addOrReplaceChild("shards", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 2F, 0F, 0F, 0F, 0F));
        shards.addOrReplaceChild("shard_0", CubeListBuilder.create().texOffs(34, 33).addBox(-1F, -3F, -1F, 2F, 6F, 2F), PartPose.offsetAndRotation(0F, 0F, -11F, 0F, 0.8F, 0.3F));
        shards.addOrReplaceChild("shard_1", CubeListBuilder.create().texOffs(34, 33).addBox(-1F, -3F, -1F, 2F, 6F, 2F), PartPose.offsetAndRotation(9.5F, -3F, 5.5F, 0F, 0.8F, -0.3F));
        shards.addOrReplaceChild("shard_2", CubeListBuilder.create().texOffs(34, 33).addBox(-1F, -3F, -1F, 2F, 6F, 2F), PartPose.offsetAndRotation(-9.5F, 3F, 5.5F, 0F, 0.8F, 0.2F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180F);
        this.head.xRot = headPitch * ((float) Math.PI / 180F);
        float hover = Mth.sin(ageInTicks * 0.1F) * 1.0F;
        this.body.y = hover;
        this.head.y = hover;
        this.rightArm.y = 1.5F + hover;
        this.leftArm.y = 1.5F + hover;
        this.rightArm.xRot = -0.9F + Mth.sin(ageInTicks * 0.09F) * 0.12F;
        this.leftArm.xRot = -0.9F - Mth.sin(ageInTicks * 0.09F) * 0.12F;
        this.skirt.xRot = 0.05F + limbSwingAmount * 0.35F;
        this.shards.yRot = ageInTicks * 0.06F;
        this.shards.y = 2.0F + hover * 1.5F;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float r, float g, float b, float a) {
        body.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        head.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        rightArm.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        leftArm.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        shards.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
    }
}
