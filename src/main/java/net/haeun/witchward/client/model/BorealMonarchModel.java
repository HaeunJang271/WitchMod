package net.haeun.witchward.client.model;

import net.minecraft.client.model.*;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

public class BorealMonarchModel<T extends HostileEntity> extends EntityModel<T> {
    public static final EntityModelLayer LAYER_LOCATION = new EntityModelLayer(new Identifier("witch_ward", "boreal_monarch"), "main");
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

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData root = modelData.getRoot();
        ModelPartData rightLeg = root.addChild("right_leg", ModelPartBuilder.create().uv(0, 97).cuboid(-2.5F, 0.0F, -2.5F, 5.0F, 10.0F, 5.0F), ModelTransform.of(-4.5F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        rightLeg.addChild("r_knee", ModelPartBuilder.create().uv(30, 119).cuboid(-3.0F, 3.0F, -3.5F, 6.0F, 3.0F, 2.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        rightLeg.addChild("r_boot", ModelPartBuilder.create().uv(96, 73).cuboid(-3.0F, 9.0F, -3.5F, 6.0F, 3.0F, 6.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData leftLeg = root.addChild("left_leg", ModelPartBuilder.create().uv(0, 82).cuboid(-2.5F, 0.0F, -2.5F, 5.0F, 10.0F, 5.0F), ModelTransform.of(4.5F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        leftLeg.addChild("l_knee", ModelPartBuilder.create().uv(68, 33).cuboid(-3.0F, 3.0F, -3.5F, 6.0F, 3.0F, 2.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        leftLeg.addChild("l_boot", ModelPartBuilder.create().uv(34, 77).cuboid(-3.0F, 9.0F, -3.5F, 6.0F, 3.0F, 6.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData robes = root.addChild("robes", ModelPartBuilder.create().uv(0, 61).cuboid(-7.0F, -1.0F, -4.0F, 14.0F, 3.0F, 8.0F), ModelTransform.of(0.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        robes.addChild("coat_l", ModelPartBuilder.create().uv(94, 16).cuboid(-11.0F, -1.0F, -5.0F, 4.0F, 16.0F, 8.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        robes.addChild("coat_r", ModelPartBuilder.create().uv(0, 23).cuboid(7.0F, -1.0F, -5.0F, 4.0F, 16.0F, 8.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        robes.addChild("tabard", ModelPartBuilder.create().uv(110, 40).cuboid(-4.0F, -1.0F, -6.0F, 8.0F, 19.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        robes.addChild("tabard_tip", ModelPartBuilder.create().uv(96, 53).cuboid(-2.5F, 18.0F, -6.0F, 5.0F, 4.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        robes.addChild("train", ModelPartBuilder.create().uv(44, 0).cuboid(-11.0F, 0.0F, 3.0F, 22.0F, 19.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        robes.addChild("train_tip_l", ModelPartBuilder.create().uv(30, 124).cuboid(-11.0F, 19.0F, 3.0F, 5.0F, 3.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        robes.addChild("train_tip_c", ModelPartBuilder.create().uv(28, 86).cuboid(-3.0F, 19.0F, 3.0F, 6.0F, 3.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        robes.addChild("train_tip_r", ModelPartBuilder.create().uv(56, 115).cuboid(6.0F, 19.0F, 3.0F, 5.0F, 3.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-7.0F, -15.0F, -4.0F, 14.0F, 15.0F, 8.0F), ModelTransform.of(0.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        body.addChild("chest_plate", ModelPartBuilder.create().uv(0, 72).cuboid(-8.0F, -14.0F, -5.0F, 16.0F, 9.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        body.addChild("abdomen", ModelPartBuilder.create().uv(44, 86).cuboid(-5.0F, -6.0F, -5.0F, 10.0F, 7.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        body.addChild("collar", ModelPartBuilder.create().uv(24, 33).cuboid(-6.0F, -16.0F, -5.5F, 12.0F, 3.0F, 10.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        body.addChild("back_collar", ModelPartBuilder.create().uv(96, 60).cuboid(-6.0F, -23.0F, 5.0F, 12.0F, 12.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        body.addChild("back_ice", ModelPartBuilder.create().uv(76, 68).cuboid(-4.0F, -13.0F, 4.0F, 8.0F, 10.0F, 2.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        body.addChild("spine_1", ModelPartBuilder.create().uv(84, 33).cuboid(-1.5F, -17.0F, 6.0F, 3.0F, 4.0F, 2.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        body.addChild("spine_2", ModelPartBuilder.create().uv(68, 111).cuboid(-1.0F, -21.0F, 6.0F, 2.0F, 4.0F, 2.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData head = body.addChild("head", ModelPartBuilder.create().uv(90, 0).cuboid(-5.0F, -7.0F, -4.0F, 10.0F, 8.0F, 8.0F), ModelTransform.of(0.0F, -15.0F, -2.0F, 0.0F, 0.0F, 0.0F));
        head.addChild("jaw_guard", ModelPartBuilder.create().uv(0, 125).cuboid(-4.0F, 0.0F, -5.0F, 8.0F, 2.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        head.addChild("hair_top", ModelPartBuilder.create().uv(68, 40).cuboid(-5.5F, -9.0F, -5.0F, 11.0F, 3.0F, 10.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        head.addChild("hair_l", ModelPartBuilder.create().uv(20, 106).cuboid(-7.0F, -6.0F, -5.0F, 2.0F, 9.0F, 3.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        head.addChild("hair_r", ModelPartBuilder.create().uv(30, 106).cuboid(5.0F, -6.0F, -5.0F, 2.0F, 9.0F, 3.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        head.addChild("hair_back", ModelPartBuilder.create().uv(20, 90).cuboid(-5.0F, -6.0F, 4.0F, 10.0F, 6.0F, 2.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        head.addChild("crown_band", ModelPartBuilder.create().uv(44, 20).cuboid(-7.0F, -9.5F, -6.0F, 14.0F, 2.0F, 11.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData cs1 = head.addChild("cs1", ModelPartBuilder.create().uv(36, 98).cuboid(-1.0F, -6.0F, -1.0F, 2.0F, 6.0F, 2.0F), ModelTransform.of(-6.5F, -9.0F, -1.0F, 0.0F, 0.0F, -0.29F));
        ModelPartData cs2 = head.addChild("cs2", ModelPartBuilder.create().uv(40, 108).cuboid(-1.0F, -9.0F, -1.0F, 2.0F, 9.0F, 2.0F), ModelTransform.of(-4.0F, -9.0F, -1.0F, 0.0F, 0.0F, -0.18F));
        ModelPartData cs3 = head.addChild("cs3", ModelPartBuilder.create().uv(44, 94).cuboid(-1.0F, -12.0F, -1.0F, 2.0F, 12.0F, 2.0F), ModelTransform.of(-1.4F, -9.0F, -1.0F, 0.0F, 0.0F, -0.06F));
        ModelPartData cs4 = head.addChild("cs4", ModelPartBuilder.create().uv(52, 94).cuboid(-1.0F, -12.0F, -1.0F, 2.0F, 12.0F, 2.0F), ModelTransform.of(1.4F, -9.0F, -1.0F, 0.0F, 0.0F, 0.06F));
        ModelPartData cs5 = head.addChild("cs5", ModelPartBuilder.create().uv(48, 108).cuboid(-1.0F, -9.0F, -1.0F, 2.0F, 9.0F, 2.0F), ModelTransform.of(4.0F, -9.0F, -1.0F, 0.0F, 0.0F, 0.18F));
        ModelPartData cs6 = head.addChild("cs6", ModelPartBuilder.create().uv(120, 73).cuboid(-1.0F, -6.0F, -1.0F, 2.0F, 6.0F, 2.0F), ModelTransform.of(6.5F, -9.0F, -1.0F, 0.0F, 0.0F, 0.29F));
        ModelPartData rightArm = body.addChild("right_arm", ModelPartBuilder.create().uv(60, 53).cuboid(-5.0F, -4.5F, -4.0F, 10.0F, 7.0F, 8.0F), ModelTransform.of(-10.0F, -12.0F, 0.0F, 0.0F, 0.0F, 0.16F));
        rightArm.addChild("r_pauldron_top", ModelPartBuilder.create().uv(102, 82).cuboid(-4.0F, -6.5F, -3.0F, 7.0F, 2.0F, 6.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        rightArm.addChild("r_upper", ModelPartBuilder.create().uv(60, 68).cuboid(-2.0F, 2.0F, -2.0F, 4.0F, 12.0F, 4.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        rightArm.addChild("r_gauntlet", ModelPartBuilder.create().uv(0, 112).cuboid(-2.5F, 14.0F, -2.5F, 5.0F, 8.0F, 5.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        rightArm.addChild("r_hand", ModelPartBuilder.create().uv(20, 98).cuboid(-2.0F, 22.0F, -2.0F, 4.0F, 4.0F, 4.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData rightGlaive = rightArm.addChild("right_glaive", ModelPartBuilder.create().uv(66, 84).cuboid(-1.5F, -13.0F, 0.0F, 3.0F, 14.0F, 1.0F), ModelTransform.of(-1.0F, -3.0F, 0.5F, 0.0F, 0.0F, -0.22F));
        rightGlaive.addChild("r_blade_side", ModelPartBuilder.create().uv(60, 94).cuboid(1.5F, -7.0F, 0.0F, 2.0F, 8.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData rightGlaiveTip = rightGlaive.addChild("right_glaive_tip", ModelPartBuilder.create().uv(64, 103).cuboid(-1.0F, -6.0F, 0.0F, 2.0F, 7.0F, 1.0F), ModelTransform.of(0.0F, -13.0F, 0.5F, 0.0F, 0.0F, -0.35F));
        ModelPartData leftArm = body.addChild("left_arm", ModelPartBuilder.create().uv(24, 46).cuboid(-5.0F, -4.5F, -4.0F, 10.0F, 7.0F, 8.0F), ModelTransform.of(10.0F, -12.0F, 0.0F, 0.0F, 0.0F, -0.16F));
        leftArm.addChild("l_pauldron_top", ModelPartBuilder.create().uv(76, 82).cuboid(-3.0F, -6.5F, -3.0F, 7.0F, 2.0F, 6.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        leftArm.addChild("l_upper", ModelPartBuilder.create().uv(44, 61).cuboid(-2.0F, 2.0F, -2.0F, 4.0F, 12.0F, 4.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        leftArm.addChild("l_gauntlet", ModelPartBuilder.create().uv(0, 47).cuboid(-2.5F, 14.0F, -2.5F, 5.0F, 8.0F, 5.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        leftArm.addChild("l_hand", ModelPartBuilder.create().uv(24, 23).cuboid(-2.0F, 22.0F, -2.0F, 4.0F, 4.0F, 4.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData leftGlaive = leftArm.addChild("left_glaive", ModelPartBuilder.create().uv(118, 16).cuboid(-1.5F, -13.0F, 0.0F, 3.0F, 14.0F, 1.0F), ModelTransform.of(1.0F, -3.0F, 0.5F, 0.0F, 0.0F, 0.22F));
        leftGlaive.addChild("l_blade_side", ModelPartBuilder.create().uv(122, 60).cuboid(-3.5F, -7.0F, 0.0F, 2.0F, 8.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData leftGlaiveTip = leftGlaive.addChild("left_glaive_tip", ModelPartBuilder.create().uv(62, 119).cuboid(-1.0F, -6.0F, 0.0F, 2.0F, 7.0F, 1.0F), ModelTransform.of(0.0F, -13.0F, 0.5F, 0.0F, 0.0F, 0.35F));
        ModelPartData halo = root.addChild("halo", ModelPartBuilder.create(), ModelTransform.of(0.0F, -20.0F, 7.0F, 0.0F, 0.0F, 0.0F));
        ModelPartData shard0 = halo.addChild("shard0", ModelPartBuilder.create().uv(60, 46).cuboid(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F), ModelTransform.of(-10.39F, 6.0F, 0.0F, 0.0F, 0.0F, -2.0944F));
        ModelPartData shard1 = halo.addChild("shard1", ModelPartBuilder.create().uv(46, 119).cuboid(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F), ModelTransform.of(-11.82F, -2.08F, 0.0F, 0.0F, 0.0F, -1.3963F));
        ModelPartData shard2 = halo.addChild("shard2", ModelPartBuilder.create().uv(20, 82).cuboid(-1.0F, -6.0F, -1.0F, 2.0F, 6.0F, 2.0F), ModelTransform.of(-7.71F, -9.19F, 0.0F, 0.0F, 0.0F, -0.6981F));
        ModelPartData shard3 = halo.addChild("shard3", ModelPartBuilder.create().uv(20, 118).cuboid(-1.5F, -8.0F, -1.0F, 3.0F, 8.0F, 2.0F), ModelTransform.of(0.0F, -12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        ModelPartData shard4 = halo.addChild("shard4", ModelPartBuilder.create().uv(118, 31).cuboid(-1.0F, -6.0F, -1.0F, 2.0F, 6.0F, 2.0F), ModelTransform.of(7.71F, -9.19F, 0.0F, 0.0F, 0.0F, 0.6981F));
        ModelPartData shard5 = halo.addChild("shard5", ModelPartBuilder.create().uv(54, 119).cuboid(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F), ModelTransform.of(11.82F, -2.08F, 0.0F, 0.0F, 0.0F, 1.3963F));
        ModelPartData shard6 = halo.addChild("shard6", ModelPartBuilder.create().uv(56, 108).cuboid(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F), ModelTransform.of(10.39F, 6.0F, 0.0F, 0.0F, 0.0F, 2.0944F));
        return TexturedModelData.of(modelData, 128, 128);
    }

    @Override
    public void setAngles(T entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        this.head.yaw = headYaw * ((float) Math.PI / 180F);
        this.head.pitch = headPitch * ((float) Math.PI / 180F);
        this.halo.roll = animationProgress * 0.025F;
        this.halo.pivotY = -20.0F + MathHelper.sin(animationProgress * 0.07F) * 1.2F;
        this.robes.pitch = MathHelper.sin(animationProgress * 0.05F) * 0.025F;
        this.rightLeg.pitch = MathHelper.cos(limbAngle * 0.6F) * 0.6F * limbDistance;
        this.leftLeg.pitch = MathHelper.cos(limbAngle * 0.6F + (float) Math.PI) * 0.6F * limbDistance;
        this.rightArm.pitch = MathHelper.cos(limbAngle * 0.5F + (float) Math.PI) * 0.35F * limbDistance;
        this.leftArm.pitch = MathHelper.cos(limbAngle * 0.5F) * 0.35F * limbDistance;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float r, float g, float b, float a) {
        rightLeg.render(matrices, vertices, light, overlay, r, g, b, a);
        leftLeg.render(matrices, vertices, light, overlay, r, g, b, a);
        robes.render(matrices, vertices, light, overlay, r, g, b, a);
        body.render(matrices, vertices, light, overlay, r, g, b, a);
        halo.render(matrices, vertices, light, overlay, r, g, b, a);
    }
}
