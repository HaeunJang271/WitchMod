package net.haeun.witchward.client.model;

import net.minecraft.client.model.*;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/**
 * 늪지 수확자 전용 모델입니다. 텍스처는 128×128, 발 위치는 y=24, 정면은 -Z입니다.
 */
public class SwampWidowModel<T extends HostileEntity> extends EntityModel<T> {
    public static final EntityModelLayer LAYER_LOCATION = new EntityModelLayer(new Identifier("witch_ward", "swamp_widow"), "main");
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

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData root = modelData.getRoot();
        root.addChild("thorax", ModelPartBuilder.create().uv(48, 0).cuboid(-4F, -3F, -4F, 8F, 6F, 8F), ModelTransform.of(0F, 15F, 0F, 0F, 0F, 0F));
        ModelPartData abdomen = root.addChild("abdomen", ModelPartBuilder.create().uv(0, 0).cuboid(-6F, -6F, 0F, 12F, 10F, 12F), ModelTransform.of(0F, 14F, 3F, 0.25F, 0F, 0F));
        abdomen.addChild("moss_crest", ModelPartBuilder.create().uv(28, 22).cuboid(-4F, -2F, 0F, 8F, 2F, 8F), ModelTransform.of(0F, -6F, 3F, 0F, 0F, 0F));
        abdomen.addChild("spore_l", ModelPartBuilder.create().uv(104, 22).cuboid(-1F, -3F, -1F, 2F, 3F, 2F), ModelTransform.of(3F, -8F, 3F, 0F, 0F, 0.2F));
        abdomen.addChild("spore_r", ModelPartBuilder.create().uv(96, 22).cuboid(-1F, -4F, -1F, 2F, 4F, 2F), ModelTransform.of(-2F, -8F, 7F, 0F, 0F, -0.25F));
        ModelPartData head = root.addChild("head", ModelPartBuilder.create().uv(0, 22).cuboid(-4F, -3F, -6F, 8F, 6F, 6F), ModelTransform.of(0F, 16F, -4F, 0F, 0F, 0F));
        head.addChild("right_fang", ModelPartBuilder.create().uv(112, 22).cuboid(-0.5F, 0F, -0.5F, 1F, 4F, 1F), ModelTransform.of(-2F, 2F, -6F, 0.2F, 0F, 0.1F));
        head.addChild("left_fang", ModelPartBuilder.create().uv(112, 22).cuboid(-0.5F, 0F, -0.5F, 1F, 4F, 1F), ModelTransform.of(2F, 2F, -6F, 0.2F, 0F, -0.1F));
        ModelPartData rightScythe = root.addChild("right_scythe", ModelPartBuilder.create().uv(60, 22).cuboid(-1F, -1F, -7F, 2F, 2F, 7F), ModelTransform.of(-3.5F, 14F, -4F, -0.9F, 0.25F, 0F));
        ModelPartData leftScythe = root.addChild("left_scythe", ModelPartBuilder.create().uv(78, 22).cuboid(-1F, -1F, -7F, 2F, 2F, 7F), ModelTransform.of(3.5F, 14F, -4F, -0.9F, -0.25F, 0F));
        rightScythe.addChild("right_blade", ModelPartBuilder.create().uv(80, 0).cuboid(-0.5F, 0F, -10F, 1F, 3F, 10F), ModelTransform.of(0F, 0F, -7F, 1.5F, 0F, 0F));
        leftScythe.addChild("left_blade", ModelPartBuilder.create().uv(80, 0).cuboid(-0.5F, 0F, -10F, 1F, 3F, 10F), ModelTransform.of(0F, 0F, -7F, 1.5F, 0F, 0F));
        root.addChild("right_leg0", ModelPartBuilder.create().uv(0, 34).cuboid(-14F, -1F, -1F, 14F, 2F, 2F), ModelTransform.of(-4F, 15F, 2.5F, 0F, 0.75F, -0.72F));
        root.addChild("left_leg0", ModelPartBuilder.create().uv(32, 34).cuboid(0F, -1F, -1F, 14F, 2F, 2F), ModelTransform.of(4F, 15F, 2.5F, 0F, -0.75F, 0.72F));
        root.addChild("right_leg1", ModelPartBuilder.create().uv(0, 34).cuboid(-14F, -1F, -1F, 14F, 2F, 2F), ModelTransform.of(-4F, 15F, 1F, 0F, 0.3F, -0.6F));
        root.addChild("left_leg1", ModelPartBuilder.create().uv(32, 34).cuboid(0F, -1F, -1F, 14F, 2F, 2F), ModelTransform.of(4F, 15F, 1F, 0F, -0.3F, 0.6F));
        root.addChild("right_leg2", ModelPartBuilder.create().uv(0, 34).cuboid(-14F, -1F, -1F, 14F, 2F, 2F), ModelTransform.of(-4F, 15F, -0.5F, 0F, -0.3F, -0.6F));
        root.addChild("left_leg2", ModelPartBuilder.create().uv(32, 34).cuboid(0F, -1F, -1F, 14F, 2F, 2F), ModelTransform.of(4F, 15F, -0.5F, 0F, 0.3F, 0.6F));
        root.addChild("right_leg3", ModelPartBuilder.create().uv(0, 34).cuboid(-14F, -1F, -1F, 14F, 2F, 2F), ModelTransform.of(-4F, 15F, -2F, 0F, -0.75F, -0.72F));
        root.addChild("left_leg3", ModelPartBuilder.create().uv(32, 34).cuboid(0F, -1F, -1F, 14F, 2F, 2F), ModelTransform.of(4F, 15F, -2F, 0F, 0.75F, 0.72F));
        return TexturedModelData.of(modelData, 128, 128);
    }

    @Override
    public void setAngles(T entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        this.head.yaw = headYaw * ((float) Math.PI / 180F);
        this.head.pitch = headPitch * ((float) Math.PI / 180F);
        this.abdomen.pitch = 0.25F + MathHelper.sin(animationProgress * 0.08F) * 0.04F;
        float reap = MathHelper.sin(animationProgress * 0.12F) * 0.12F;
        this.rightScythe.pitch = -0.9F + reap;
        this.leftScythe.pitch = -0.9F - reap;
        float[] baseYaw = {0.75F, 0.3F, -0.3F, -0.75F};
        float[] baseRoll = {0.72F, 0.6F, 0.6F, 0.72F};
        ModelPart[] right = {this.rightLeg0, this.rightLeg1, this.rightLeg2, this.rightLeg3};
        ModelPart[] left = {this.leftLeg0, this.leftLeg1, this.leftLeg2, this.leftLeg3};
        for (int i = 0; i < right.length; i++) {
            float phase = i * (float) Math.PI * 0.5F;
            float swing = MathHelper.cos(limbAngle * 1.3324F + phase) * 0.4F * limbDistance;
            float lift = Math.abs(MathHelper.sin(limbAngle * 0.6662F + phase)) * 0.4F * limbDistance;
            right[i].yaw = baseYaw[i] + swing;
            left[i].yaw = -baseYaw[i] - swing;
            right[i].roll = -baseRoll[i] + lift;
            left[i].roll = baseRoll[i] - lift;
        }
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float r, float g, float b, float a) {
        thorax.render(matrices, vertices, light, overlay, r, g, b, a);
        abdomen.render(matrices, vertices, light, overlay, r, g, b, a);
        head.render(matrices, vertices, light, overlay, r, g, b, a);
        rightScythe.render(matrices, vertices, light, overlay, r, g, b, a);
        leftScythe.render(matrices, vertices, light, overlay, r, g, b, a);
        rightLeg0.render(matrices, vertices, light, overlay, r, g, b, a);
        leftLeg0.render(matrices, vertices, light, overlay, r, g, b, a);
        rightLeg1.render(matrices, vertices, light, overlay, r, g, b, a);
        leftLeg1.render(matrices, vertices, light, overlay, r, g, b, a);
        rightLeg2.render(matrices, vertices, light, overlay, r, g, b, a);
        leftLeg2.render(matrices, vertices, light, overlay, r, g, b, a);
        rightLeg3.render(matrices, vertices, light, overlay, r, g, b, a);
        leftLeg3.render(matrices, vertices, light, overlay, r, g, b, a);
    }
}
