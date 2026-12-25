package net.haeun.witchward.client.model;

import net.minecraft.client.model.*;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

public class MireMatriarchModel<T extends HostileEntity> extends EntityModel<T> {
    public static final EntityModelLayer LAYER_LOCATION = new EntityModelLayer(new Identifier("witch_ward", "mire_matriarch"), "main");
    private final ModelPart skirt, body, head, rightArm, leftArm, spores;

    public MireMatriarchModel(ModelPart root) {
        this.skirt = root.getChild("skirt");
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.rightArm = this.body.getChild("right_arm");
        this.leftArm = this.body.getChild("left_arm");
        this.spores = root.getChild("spores");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData root = modelData.getRoot();
        ModelPartData skirt = root.addChild("skirt", ModelPartBuilder.create().uv(0, 0).cuboid(-15.0F, -7.0F, -8.0F, 30.0F, 7.0F, 16.0F), ModelTransform.of(0.0F, 24.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        skirt.addChild("skirt_mid", ModelPartBuilder.create().uv(0, 23).cuboid(-12.0F, -14.0F, -6.0F, 24.0F, 7.0F, 12.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        skirt.addChild("skirt_upper", ModelPartBuilder.create().uv(0, 42).cuboid(-9.0F, -22.0F, -5.0F, 18.0F, 8.0F, 10.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        skirt.addChild("moss_hem_l", ModelPartBuilder.create().uv(48, 84).cuboid(-12.0F, -6.0F, -9.0F, 9.0F, 4.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        skirt.addChild("moss_hem_r", ModelPartBuilder.create().uv(64, 79).cuboid(3.0F, -6.0F, -9.0F, 9.0F, 4.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        skirt.addChild("root_l", ModelPartBuilder.create().uv(20, 113).cuboid(-20.0F, -2.0F, -3.0F, 5.0F, 2.0F, 5.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        skirt.addChild("root_r", ModelPartBuilder.create().uv(20, 120).cuboid(15.0F, -2.0F, -3.0F, 5.0F, 2.0F, 5.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        skirt.addChild("root_f", ModelPartBuilder.create().uv(62, 74).cuboid(-4.0F, -2.0F, -11.0F, 8.0F, 2.0F, 3.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        skirt.addChild("root_b", ModelPartBuilder.create().uv(42, 79).cuboid(-4.0F, -2.0F, 8.0F, 8.0F, 2.0F, 3.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        skirt.addChild("vine_l", ModelPartBuilder.create().uv(120, 0).cuboid(-16.0F, -13.0F, -5.0F, 1.0F, 13.0F, 3.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        skirt.addChild("vine_r", ModelPartBuilder.create().uv(120, 16).cuboid(15.0F, -13.0F, -5.0F, 1.0F, 13.0F, 3.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(72, 23).cuboid(-7.0F, -14.0F, -5.0F, 14.0F, 14.0F, 10.0F), ModelTransform.of(0.0F, 2.0F, 0.0F, 0.12F, 0.0F, 0.0F));
        body.addChild("chest_moss", ModelPartBuilder.create().uv(50, 64).cuboid(-6.0F, -12.0F, -6.0F, 12.0F, 4.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        body.addChild("core_frame", ModelPartBuilder.create().uv(36, 94).cuboid(-3.0F, -8.0F, -6.0F, 6.0F, 6.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        body.addChild("back_hump", ModelPartBuilder.create().uv(0, 60).cuboid(-6.0F, -11.0F, 5.0F, 12.0F, 9.0F, 3.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData head = body.addChild("head", ModelPartBuilder.create().uv(56, 47).cuboid(-6.0F, -8.0F, -4.0F, 12.0F, 9.0F, 8.0F), ModelTransform.of(0.0F, -14.0F, -3.0F, 0.0F, 0.0F, 0.0F));
        head.addChild("face_bark", ModelPartBuilder.create().uv(20, 77).cuboid(-5.0F, -7.0F, -5.0F, 10.0F, 7.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        head.addChild("brow", ModelPartBuilder.create().uv(20, 85).cuboid(-6.0F, -9.0F, -5.0F, 12.0F, 2.0F, 2.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        head.addChild("jaw", ModelPartBuilder.create().uv(36, 89).cuboid(-4.0F, 0.0F, -6.0F, 8.0F, 3.0F, 2.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        head.addChild("mush_c_stem", ModelPartBuilder.create().uv(40, 123).cuboid(-1.0F, -11.0F, -1.0F, 2.0F, 3.0F, 2.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        head.addChild("mush_c_cap", ModelPartBuilder.create().uv(92, 14).cuboid(-3.0F, -13.0F, -3.0F, 7.0F, 2.0F, 7.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        head.addChild("mush_l_stem", ModelPartBuilder.create().uv(20, 72).cuboid(-6.0F, -11.0F, -3.0F, 2.0F, 3.0F, 2.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        head.addChild("mush_l_cap", ModelPartBuilder.create().uv(16, 99).cuboid(-8.0F, -13.0F, -5.0F, 5.0F, 2.0F, 5.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        head.addChild("mush_r_stem", ModelPartBuilder.create().uv(62, 69).cuboid(4.0F, -11.0F, -4.0F, 2.0F, 3.0F, 2.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        head.addChild("mush_r_cap", ModelPartBuilder.create().uv(16, 106).cuboid(2.0F, -13.0F, -6.0F, 5.0F, 2.0F, 5.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData hornL1 = head.addChild("horn_l1", ModelPartBuilder.create().uv(76, 64).cuboid(-1.5F, -7.0F, -1.5F, 3.0F, 7.0F, 3.0F), ModelTransform.of(5.0F, -8.0F, 0.0F, 0.0F, 0.0F, 0.55F));
        ModelPartData hornL2 = hornL1.addChild("horn_l2", ModelPartBuilder.create().uv(88, 64).cuboid(-1.0F, -6.0F, -1.0F, 2.0F, 7.0F, 2.0F), ModelTransform.of(0.0F, -7.0F, 0.0F, 0.0F, 0.0F, 0.5F));
        ModelPartData hornL3 = hornL1.addChild("horn_l3", ModelPartBuilder.create().uv(40, 116).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 5.0F, 2.0F), ModelTransform.of(0.0F, -5.0F, 0.0F, 0.0F, 0.0F, -0.5F));
        ModelPartData hornR1 = head.addChild("horn_r1", ModelPartBuilder.create().uv(50, 69).cuboid(-1.5F, -7.0F, -1.5F, 3.0F, 7.0F, 3.0F), ModelTransform.of(-5.0F, -8.0F, 0.0F, 0.0F, 0.0F, -0.55F));
        ModelPartData hornR2 = hornR1.addChild("horn_r2", ModelPartBuilder.create().uv(120, 32).cuboid(-1.0F, -6.0F, -1.0F, 2.0F, 7.0F, 2.0F), ModelTransform.of(0.0F, -7.0F, 0.0F, 0.0F, 0.0F, -0.5F));
        ModelPartData hornR3 = hornR1.addChild("horn_r3", ModelPartBuilder.create().uv(48, 101).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 5.0F, 2.0F), ModelTransform.of(0.0F, -5.0F, 0.0F, 0.0F, 0.0F, 0.5F));
        ModelPartData rightArm = body.addChild("right_arm", ModelPartBuilder.create().uv(96, 62).cuboid(-4.5F, -4.0F, -3.5F, 9.0F, 8.0F, 7.0F), ModelTransform.of(-11.0F, -12.0F, 0.0F, 0.0F, 0.0F, 0.22F));
        rightArm.addChild("r_upper", ModelPartBuilder.create().uv(0, 72).cuboid(-2.5F, 3.0F, -2.5F, 5.0F, 12.0F, 5.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        rightArm.addChild("r_forearm", ModelPartBuilder.create().uv(0, 103).cuboid(-2.0F, 15.0F, -2.0F, 4.0F, 10.0F, 4.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData rightClaws = rightArm.addChild("right_claws", ModelPartBuilder.create().uv(48, 120).cuboid(-2.5F, 0.0F, -3.0F, 2.0F, 4.0F, 2.0F), ModelTransform.of(0.0F, 25.0F, 0.0F, 0.35F, 0.0F, 0.0F));
        rightClaws.addChild("r_claw2", ModelPartBuilder.create().uv(56, 101).cuboid(0.5F, 0.0F, -3.0F, 2.0F, 4.0F, 2.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        rightClaws.addChild("r_claw3", ModelPartBuilder.create().uv(58, 89).cuboid(-1.0F, 0.0F, -5.0F, 2.0F, 4.0F, 2.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData leftArm = body.addChild("left_arm", ModelPartBuilder.create().uv(96, 47).cuboid(-4.5F, -4.0F, -3.5F, 9.0F, 8.0F, 7.0F), ModelTransform.of(11.0F, -12.0F, 0.0F, 0.0F, 0.0F, -0.22F));
        leftArm.addChild("l_upper", ModelPartBuilder.create().uv(30, 60).cuboid(-2.5F, 3.0F, -2.5F, 5.0F, 12.0F, 5.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        leftArm.addChild("l_forearm", ModelPartBuilder.create().uv(0, 89).cuboid(-2.0F, 15.0F, -2.0F, 4.0F, 10.0F, 4.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData leftClaws = leftArm.addChild("left_claws", ModelPartBuilder.create().uv(120, 41).cuboid(-2.5F, 0.0F, -3.0F, 2.0F, 4.0F, 2.0F), ModelTransform.of(0.0F, 25.0F, 0.0F, 0.35F, 0.0F, 0.0F));
        leftClaws.addChild("l_claw2", ModelPartBuilder.create().uv(48, 108).cuboid(0.5F, 0.0F, -3.0F, 2.0F, 4.0F, 2.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        leftClaws.addChild("l_claw3", ModelPartBuilder.create().uv(48, 114).cuboid(-1.0F, 0.0F, -5.0F, 2.0F, 4.0F, 2.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData spores = root.addChild("spores", ModelPartBuilder.create().uv(92, 0).cuboid(-3.5F, -4.5F, -3.5F, 7.0F, 7.0F, 7.0F), ModelTransform.of(0.0F, -2.0F, 9.0F, 0.0F, 0.0F, 0.0F));
        spores.addChild("sac_l", ModelPartBuilder.create().uv(0, 117).cuboid(-12.0F, -9.0F, -3.0F, 5.0F, 5.0F, 5.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        spores.addChild("sac_r", ModelPartBuilder.create().uv(16, 89).cuboid(8.0F, 0.0F, -2.0F, 5.0F, 5.0F, 5.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        spores.addChild("pod_l", ModelPartBuilder.create().uv(84, 74).cuboid(-8.0F, 2.0F, -2.0F, 3.0F, 3.0F, 3.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        spores.addChild("pod_r", ModelPartBuilder.create().uv(36, 101).cuboid(7.0F, -13.0F, -1.0F, 3.0F, 3.0F, 3.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        spores.addChild("tendril1", ModelPartBuilder.create().uv(40, 107).cuboid(-2.0F, 3.0F, 1.0F, 2.0F, 7.0F, 2.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        spores.addChild("tendril2", ModelPartBuilder.create().uv(50, 94).cuboid(2.0F, 4.0F, 2.0F, 2.0F, 5.0F, 2.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        return TexturedModelData.of(modelData, 128, 128);
    }

    @Override
    public void setAngles(T entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        this.head.yaw = headYaw * ((float) Math.PI / 180F);
        this.head.pitch = headPitch * ((float) Math.PI / 180F);
        float breathe = MathHelper.sin(animationProgress * 0.06F);
        this.body.pitch = 0.12F + breathe * 0.03F;
        this.skirt.roll = MathHelper.sin(animationProgress * 0.05F) * 0.02F;
        this.rightArm.roll = 0.22F + MathHelper.sin(animationProgress * 0.05F) * 0.06F;
        this.leftArm.roll = -0.22F - MathHelper.sin(animationProgress * 0.05F + 1.0F) * 0.06F;
        this.rightArm.pitch = MathHelper.cos(limbAngle * 0.5F) * 0.3F * limbDistance;
        this.leftArm.pitch = MathHelper.cos(limbAngle * 0.5F + (float) Math.PI) * 0.3F * limbDistance;
        this.spores.yaw = animationProgress * 0.06F;
        this.spores.pivotY = -2.0F + MathHelper.sin(animationProgress * 0.08F) * 1.6F;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float r, float g, float b, float a) {
        skirt.render(matrices, vertices, light, overlay, r, g, b, a);
        body.render(matrices, vertices, light, overlay, r, g, b, a);
        spores.render(matrices, vertices, light, overlay, r, g, b, a);
    }
}
