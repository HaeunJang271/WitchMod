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
 * 서리 망령 전용 모델입니다. 텍스처는 128×128, 발 위치는 y=24, 정면은 -Z입니다.
 */
public class FrostRevenantModel<T extends HostileEntity> extends EntityModel<T> {
    public static final EntityModelLayer LAYER_LOCATION = new EntityModelLayer(new Identifier("witch_ward", "frost_revenant"), "main");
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

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData root = modelData.getRoot();
        ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(60, 0).cuboid(-4F, 0F, -2.5F, 8F, 12F, 5F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        body.addChild("cape", ModelPartBuilder.create().uv(38, 0).cuboid(-5F, 0F, 0F, 10F, 18F, 1F), ModelTransform.of(0F, 0F, 2.5F, 0.12F, 0F, 0F));
        body.addChild("tabard", ModelPartBuilder.create().uv(68, 22).cuboid(-4.5F, 0F, -3F, 9F, 6F, 6F), ModelTransform.of(0F, 12F, 0F, 0F, 0F, 0F));
        ModelPartData head = root.addChild("head", ModelPartBuilder.create().uv(86, 0).cuboid(-4F, -8F, -4F, 8F, 8F, 8F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        head.addChild("helm", ModelPartBuilder.create().uv(32, 22).cuboid(-4.5F, -1F, -4.5F, 9F, 4F, 9F), ModelTransform.of(0F, -8F, 0F, 0F, 0F, 0F));
        head.addChild("spike_c", ModelPartBuilder.create().uv(24, 38).cuboid(-1F, -7F, -1F, 2F, 7F, 2F), ModelTransform.of(0F, -9F, -2F, -0.1F, 0F, 0F));
        head.addChild("spike_r", ModelPartBuilder.create().uv(32, 38).cuboid(-1F, -5F, -1F, 2F, 5F, 2F), ModelTransform.of(-3F, -9F, -1F, -0.1F, 0F, -0.3F));
        head.addChild("spike_l", ModelPartBuilder.create().uv(32, 38).cuboid(-1F, -5F, -1F, 2F, 5F, 2F), ModelTransform.of(3F, -9F, -1F, -0.1F, 0F, 0.3F));
        ModelPartData rightArm = root.addChild("right_arm", ModelPartBuilder.create().uv(0, 22).cuboid(-2F, -2F, -2F, 4F, 12F, 4F), ModelTransform.of(-6F, 2F, 0F, 0F, 0F, 0F));
        ModelPartData leftArm = root.addChild("left_arm", ModelPartBuilder.create().uv(0, 22).cuboid(-2F, -2F, -2F, 4F, 12F, 4F), ModelTransform.of(6F, 2F, 0F, 0F, 0F, 0F));
        ModelPartData rightPauldron = rightArm.addChild("right_pauldron", ModelPartBuilder.create().uv(98, 22).cuboid(-3.5F, -2F, -3F, 6F, 4F, 6F), ModelTransform.of(0F, -2F, 0F, 0F, 0F, -0.15F));
        ModelPartData leftPauldron = leftArm.addChild("left_pauldron", ModelPartBuilder.create().uv(0, 38).cuboid(-2.5F, -2F, -3F, 6F, 4F, 6F), ModelTransform.of(0F, -2F, 0F, 0F, 0F, 0.15F));
        rightPauldron.addChild("shard_r", ModelPartBuilder.create().uv(54, 38).cuboid(-1F, -4F, -1F, 2F, 4F, 2F), ModelTransform.of(-2F, -2F, 0F, 0F, 0F, -0.4F));
        leftPauldron.addChild("shard_l", ModelPartBuilder.create().uv(54, 38).cuboid(-1F, -4F, -1F, 2F, 4F, 2F), ModelTransform.of(2F, -2F, 0F, 0F, 0F, 0.4F));
        rightArm.addChild("blade_grip", ModelPartBuilder.create().uv(40, 38).cuboid(-1F, -1F, -3F, 2F, 2F, 5F), ModelTransform.of(0F, 9F, 0F, 0F, 0F, 0F));
        rightArm.addChild("blade", ModelPartBuilder.create().uv(0, 0).cuboid(-0.5F, -2F, -18F, 1F, 4F, 18F), ModelTransform.of(0F, 9F, -3F, 0F, 0F, 0F));
        root.addChild("right_leg", ModelPartBuilder.create().uv(16, 22).cuboid(-2F, 0F, -2F, 4F, 12F, 4F), ModelTransform.of(-2F, 12F, 0F, 0F, 0F, 0F));
        root.addChild("left_leg", ModelPartBuilder.create().uv(16, 22).cuboid(-2F, 0F, -2F, 4F, 12F, 4F), ModelTransform.of(2F, 12F, 0F, 0F, 0F, 0F));
        return TexturedModelData.of(modelData, 128, 128);
    }

    @Override
    public void setAngles(T entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        this.head.yaw = headYaw * ((float) Math.PI / 180F);
        this.head.pitch = headPitch * ((float) Math.PI / 180F);
        this.rightLeg.pitch = MathHelper.cos(limbAngle * 0.6662F) * 1.0F * limbDistance;
        this.leftLeg.pitch = MathHelper.cos(limbAngle * 0.6662F + (float) Math.PI) * 1.0F * limbDistance;
        this.rightArm.pitch = -0.25F + MathHelper.cos(limbAngle * 0.6662F + (float) Math.PI) * 0.5F * limbDistance;
        this.leftArm.pitch = MathHelper.cos(limbAngle * 0.6662F) * 0.7F * limbDistance;
        if (this.handSwingProgress > 0.0F) {
            this.rightArm.pitch -= MathHelper.sin(this.handSwingProgress * (float) Math.PI) * 1.6F;
        }
        this.cape.pitch = 0.12F + limbDistance * 0.5F + MathHelper.sin(animationProgress * 0.07F) * 0.05F;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float r, float g, float b, float a) {
        body.render(matrices, vertices, light, overlay, r, g, b, a);
        head.render(matrices, vertices, light, overlay, r, g, b, a);
        rightArm.render(matrices, vertices, light, overlay, r, g, b, a);
        leftArm.render(matrices, vertices, light, overlay, r, g, b, a);
        rightLeg.render(matrices, vertices, light, overlay, r, g, b, a);
        leftLeg.render(matrices, vertices, light, overlay, r, g, b, a);
    }
}
