package net.haeun.witchward.client.model;

import net.minecraft.client.model.*;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

public class SolarPharaohModel<T extends HostileEntity> extends EntityModel<T> {
    public static final EntityModelLayer LAYER_LOCATION = new EntityModelLayer(new Identifier("witch_ward", "solar_pharaoh"), "main");
    private final ModelPart skirt, body, head, eclipseHalo, sunRays, rightArm, leftArm, rightLeg, leftLeg;

    public SolarPharaohModel(ModelPart root) {
        this.skirt = root.getChild("skirt");
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.eclipseHalo = root.getChild("eclipse_halo");
        this.sunRays = root.getChild("sun_rays");
        this.rightArm = this.body.getChild("right_arm");
        this.leftArm = this.body.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData root = modelData.getRoot();
        ModelPartData rightLeg = root.addChild("right_leg", ModelPartBuilder.create().uv(52, 58).cuboid(-2.5F, 0.0F, -2.5F, 5.0F, 10.0F, 5.0F), ModelTransform.of(-4.5F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        rightLeg.addChild("r_greave", ModelPartBuilder.create().uv(102, 91).cuboid(-3.0F, 2.0F, -3.5F, 6.0F, 5.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        rightLeg.addChild("r_sandal", ModelPartBuilder.create().uv(0, 23).cuboid(-3.0F, 9.0F, -3.5F, 6.0F, 3.0F, 5.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData leftLeg = root.addChild("left_leg", ModelPartBuilder.create().uv(0, 76).cuboid(-2.5F, 0.0F, -2.5F, 5.0F, 10.0F, 5.0F), ModelTransform.of(4.5F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        leftLeg.addChild("l_greave", ModelPartBuilder.create().uv(102, 85).cuboid(-3.0F, 2.0F, -3.5F, 6.0F, 5.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        leftLeg.addChild("l_sandal", ModelPartBuilder.create().uv(42, 120).cuboid(-3.0F, 9.0F, -3.5F, 6.0F, 3.0F, 5.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData skirt = root.addChild("skirt", ModelPartBuilder.create().uv(0, 43).cuboid(-8.0F, -2.0F, -4.0F, 16.0F, 3.0F, 8.0F), ModelTransform.of(0.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        skirt.addChild("layer1", ModelPartBuilder.create().uv(52, 31).cuboid(-10.0F, 1.0F, -4.0F, 20.0F, 3.0F, 8.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        skirt.addChild("layer2", ModelPartBuilder.create().uv(48, 16).cuboid(-12.0F, 4.0F, -5.0F, 24.0F, 5.0F, 10.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        skirt.addChild("hem", ModelPartBuilder.create().uv(48, 0).cuboid(-11.0F, 9.0F, -5.0F, 22.0F, 6.0F, 10.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        skirt.addChild("apron", ModelPartBuilder.create().uv(52, 73).cuboid(-3.0F, 1.0F, -6.0F, 6.0F, 18.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        skirt.addChild("tassel_l", ModelPartBuilder.create().uv(94, 79).cuboid(-13.0F, 4.0F, -3.0F, 1.0F, 10.0F, 3.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        skirt.addChild("tassel_r", ModelPartBuilder.create().uv(118, 63).cuboid(12.0F, 4.0F, -3.0F, 1.0F, 10.0F, 3.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-8.0F, -16.0F, -4.0F, 16.0F, 15.0F, 8.0F), ModelTransform.of(0.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        body.addChild("cuirass", ModelPartBuilder.create().uv(0, 65).cuboid(-8.0F, -15.0F, -5.0F, 16.0F, 10.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        body.addChild("abdomen", ModelPartBuilder.create().uv(22, 23).cuboid(-5.0F, -5.0F, -5.0F, 10.0F, 6.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        body.addChild("collar", ModelPartBuilder.create().uv(0, 31).cuboid(-9.0F, -16.0F, -5.5F, 18.0F, 4.0F, 8.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        body.addChild("back_plate", ModelPartBuilder.create().uv(72, 58).cuboid(-5.0F, -14.0F, 4.0F, 10.0F, 10.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData head = body.addChild("head", ModelPartBuilder.create().uv(52, 42).cuboid(-5.0F, -7.0F, -4.0F, 10.0F, 8.0F, 8.0F), ModelTransform.of(0.0F, -16.0F, -1.0F, 0.0F, 0.0F, 0.0F));
        head.addChild("nemes_top", ModelPartBuilder.create().uv(0, 54).cuboid(-7.0F, -9.0F, -5.0F, 14.0F, 3.0F, 8.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        head.addChild("nemes_l", ModelPartBuilder.create().uv(0, 106).cuboid(-9.0F, -6.0F, -5.0F, 4.0F, 10.0F, 7.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        head.addChild("nemes_r", ModelPartBuilder.create().uv(22, 76).cuboid(5.0F, -6.0F, -5.0F, 4.0F, 10.0F, 7.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        head.addChild("brow_band", ModelPartBuilder.create().uv(0, 123).cuboid(-5.0F, -8.0F, -6.0F, 10.0F, 2.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        head.addChild("beard", ModelPartBuilder.create().uv(34, 65).cuboid(-1.5F, 1.0F, -6.5F, 3.0F, 3.0F, 2.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        head.addChild("cobra_hood", ModelPartBuilder.create().uv(34, 70).cuboid(-2.0F, -12.0F, -6.0F, 4.0F, 3.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        head.addChild("cobra_head", ModelPartBuilder.create().uv(118, 81).cuboid(-1.0F, -14.0F, -6.0F, 2.0F, 2.0F, 2.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData rightArm = body.addChild("right_arm", ModelPartBuilder.create().uv(22, 106).cuboid(-4.5F, -4.0F, -3.0F, 9.0F, 6.0F, 6.0F), ModelTransform.of(-11.0F, -13.0F, 0.0F, 0.0F, 0.0F, 0.14F));
        rightArm.addChild("r_upper", ModelPartBuilder.create().uv(52, 105).cuboid(-2.0F, 1.0F, -2.0F, 4.0F, 11.0F, 4.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        rightArm.addChild("r_bracer", ModelPartBuilder.create().uv(66, 73).cuboid(-2.5F, 12.0F, -2.5F, 5.0F, 8.0F, 5.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        rightArm.addChild("r_hand", ModelPartBuilder.create().uv(102, 77).cuboid(-2.0F, 20.0F, -2.0F, 4.0F, 4.0F, 4.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData rightPauldronSpike = rightArm.addChild("right_pauldron_spike", ModelPartBuilder.create().uv(72, 86).cuboid(-1.0F, -6.0F, -2.5F, 2.0F, 6.0F, 5.0F), ModelTransform.of(-3.5F, -3.0F, 0.0F, 0.0F, 0.0F, -0.55F));
        ModelPartData scepter = rightArm.addChild("scepter", ModelPartBuilder.create().uv(44, 54).cuboid(-1.0F, -38.0F, -1.0F, 2.0F, 50.0F, 2.0F), ModelTransform.of(-1.5F, 22.0F, 0.0F, 0.0F, 0.0F, -0.14F));
        scepter.addChild("scepter_orb", ModelPartBuilder.create().uv(22, 118).cuboid(-2.5F, -42.0F, -2.5F, 5.0F, 5.0F, 5.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        scepter.addChild("scepter_wing_l", ModelPartBuilder.create().uv(66, 86).cuboid(-4.0F, -41.0F, -1.0F, 2.0F, 4.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        scepter.addChild("scepter_wing_r", ModelPartBuilder.create().uv(108, 31).cuboid(2.0F, -41.0F, -1.0F, 2.0F, 4.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        scepter.addChild("scepter_tip", ModelPartBuilder.create().uv(118, 76).cuboid(-1.0F, -45.0F, -1.0F, 2.0F, 3.0F, 2.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData leftArm = body.addChild("left_arm", ModelPartBuilder.create().uv(0, 93).cuboid(-4.5F, -4.0F, -3.0F, 9.0F, 6.0F, 6.0F), ModelTransform.of(11.0F, -13.0F, 0.0F, 0.0F, 0.0F, -0.14F));
        leftArm.addChild("l_upper", ModelPartBuilder.create().uv(112, 0).cuboid(-2.0F, 1.0F, -2.0F, 4.0F, 11.0F, 4.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        leftArm.addChild("l_bracer", ModelPartBuilder.create().uv(52, 92).cuboid(-2.5F, 12.0F, -2.5F, 5.0F, 8.0F, 5.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        leftArm.addChild("l_hand", ModelPartBuilder.create().uv(72, 97).cuboid(-2.0F, 20.0F, -2.0F, 4.0F, 4.0F, 4.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData leftPauldronSpike = leftArm.addChild("left_pauldron_spike", ModelPartBuilder.create().uv(30, 93).cuboid(-1.0F, -6.0F, -2.5F, 2.0F, 6.0F, 5.0F), ModelTransform.of(3.5F, -3.0F, 0.0F, 0.0F, 0.0F, 0.55F));
        ModelPartData sunRays = root.addChild("sun_rays", ModelPartBuilder.create(), ModelTransform.of(0.0F, -14.0F, 13.0F, 0.0F, 0.0F, 0.0F));
        ModelPartData rayC = sunRays.addChild("ray_c", ModelPartBuilder.create().uv(120, 15).cuboid(-1.5F, -24.0F, 0.0F, 3.0F, 24.0F, 1.0F), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        ModelPartData rayP1 = sunRays.addChild("ray_p1", ModelPartBuilder.create().uv(120, 40).cuboid(-1.5F, -22.0F, 0.0F, 3.0F, 22.0F, 1.0F), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.42F));
        ModelPartData rayN1 = sunRays.addChild("ray_n1", ModelPartBuilder.create().uv(68, 105).cuboid(-1.5F, -22.0F, 0.0F, 3.0F, 22.0F, 1.0F), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.42F));
        ModelPartData rayP2 = sunRays.addChild("ray_p2", ModelPartBuilder.create().uv(86, 69).cuboid(-1.5F, -20.0F, 0.0F, 3.0F, 20.0F, 1.0F), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.82F));
        ModelPartData rayN2 = sunRays.addChild("ray_n2", ModelPartBuilder.create().uv(94, 58).cuboid(-1.5F, -20.0F, 0.0F, 3.0F, 20.0F, 1.0F), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.82F));
        ModelPartData rayP3 = sunRays.addChild("ray_p3", ModelPartBuilder.create().uv(110, 58).cuboid(-1.5F, -18.0F, 0.0F, 3.0F, 18.0F, 1.0F), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.18F));
        ModelPartData rayN3 = sunRays.addChild("ray_n3", ModelPartBuilder.create().uv(102, 58).cuboid(-1.5F, -18.0F, 0.0F, 3.0F, 18.0F, 1.0F), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.18F));
        ModelPartData eclipseHalo = root.addChild("eclipse_halo", ModelPartBuilder.create().uv(88, 42).cuboid(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 2.0F), ModelTransform.of(0.0F, -27.0F, 10.0F, 0.0F, 0.0F, 0.0F));
        ModelPartData ring0 = eclipseHalo.addChild("ring0", ModelPartBuilder.create().uv(72, 69).cuboid(-2.5F, -1.0F, 0.0F, 5.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, -12.5F, 0.0F, 0.0F, 0.0F, 0.0F));
        ModelPartData ring1 = eclipseHalo.addChild("ring1", ModelPartBuilder.create().uv(88, 92).cuboid(-2.5F, -1.0F, 0.0F, 5.0F, 2.0F, 2.0F), ModelTransform.of(8.84F, -8.84F, 0.0F, 0.0F, 0.0F, 0.7854F));
        ModelPartData ring2 = eclipseHalo.addChild("ring2", ModelPartBuilder.create().uv(88, 96).cuboid(-2.5F, -1.0F, 0.0F, 5.0F, 2.0F, 2.0F), ModelTransform.of(12.5F, 0.0F, 0.0F, 0.0F, 0.0F, 1.5708F));
        ModelPartData ring3 = eclipseHalo.addChild("ring3", ModelPartBuilder.create().uv(102, 97).cuboid(-2.5F, -1.0F, 0.0F, 5.0F, 2.0F, 2.0F), ModelTransform.of(8.84F, 8.84F, 0.0F, 0.0F, 0.0F, 2.3562F));
        ModelPartData ring4 = eclipseHalo.addChild("ring4", ModelPartBuilder.create().uv(88, 100).cuboid(-2.5F, -1.0F, 0.0F, 5.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 12.5F, 0.0F, 0.0F, 0.0F, 3.1416F));
        ModelPartData ring5 = eclipseHalo.addChild("ring5", ModelPartBuilder.create().uv(102, 101).cuboid(-2.5F, -1.0F, 0.0F, 5.0F, 2.0F, 2.0F), ModelTransform.of(-8.84F, 8.84F, 0.0F, 0.0F, 0.0F, 3.927F));
        ModelPartData ring6 = eclipseHalo.addChild("ring6", ModelPartBuilder.create().uv(88, 104).cuboid(-2.5F, -1.0F, 0.0F, 5.0F, 2.0F, 2.0F), ModelTransform.of(-12.5F, 0.0F, 0.0F, 0.0F, 0.0F, 4.7124F));
        ModelPartData ring7 = eclipseHalo.addChild("ring7", ModelPartBuilder.create().uv(102, 105).cuboid(-2.5F, -1.0F, 0.0F, 5.0F, 2.0F, 2.0F), ModelTransform.of(-8.84F, -8.84F, 0.0F, 0.0F, 0.0F, 5.4978F));
        return TexturedModelData.of(modelData, 128, 128);
    }

    @Override
    public void setAngles(T entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        this.head.yaw = headYaw * ((float) Math.PI / 180F);
        this.head.pitch = headPitch * ((float) Math.PI / 180F);
        this.eclipseHalo.roll = animationProgress * 0.02F;
        this.eclipseHalo.pivotY = -27.0F + MathHelper.sin(animationProgress * 0.06F) * 1.0F;
        this.sunRays.roll = MathHelper.sin(animationProgress * 0.04F) * 0.05F;
        this.skirt.roll = MathHelper.sin(animationProgress * 0.05F) * 0.015F;
        this.rightArm.pitch = MathHelper.cos(limbAngle * 0.5F + (float) Math.PI) * 0.15F * limbDistance;
        this.leftArm.pitch = MathHelper.cos(limbAngle * 0.5F) * 0.35F * limbDistance;
        this.rightLeg.pitch = MathHelper.cos(limbAngle * 0.6F) * 0.55F * limbDistance;
        this.leftLeg.pitch = MathHelper.cos(limbAngle * 0.6F + (float) Math.PI) * 0.55F * limbDistance;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float r, float g, float b, float a) {
        rightLeg.render(matrices, vertices, light, overlay, r, g, b, a);
        leftLeg.render(matrices, vertices, light, overlay, r, g, b, a);
        skirt.render(matrices, vertices, light, overlay, r, g, b, a);
        body.render(matrices, vertices, light, overlay, r, g, b, a);
        sunRays.render(matrices, vertices, light, overlay, r, g, b, a);
        eclipseHalo.render(matrices, vertices, light, overlay, r, g, b, a);
    }
}
