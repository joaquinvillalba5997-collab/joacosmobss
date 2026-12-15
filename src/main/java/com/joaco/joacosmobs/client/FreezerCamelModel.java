package com.joaco.joacosmobs.client;

import com.joaco.joacosmobs.JoacosMobs;
import com.joaco.joacosmobs.entity.FreezerCamelEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Generado desde camel_freezer.bbmodel (Blockbench). Textura 256x256. */
public class FreezerCamelModel extends EntityModel<FreezerCamelEntity> {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(new ResourceLocation(JoacosMobs.MODID, "freezer_camel"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart tail;
    private final ModelPart legFl;
    private final ModelPart legFr;
    private final ModelPart legBl;
    private final ModelPart legBr;

    public FreezerCamelModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.tail = root.getChild("tail");
        this.legFl = root.getChild("leg_fl");
        this.legFr = root.getChild("leg_fr");
        this.legBl = root.getChild("leg_bl");
        this.legBr = root.getChild("leg_br");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-7.000F, -30.000F, -11.000F, 14.000F, 14.000F, 22.000F)
                .texOffs(72, 0).addBox(-7.000F, -30.000F, -11.000F, 14.000F, 4.000F, 22.000F, new CubeDeformation(1.000F))
                .texOffs(144, 0).addBox(-4.000F, -36.000F, -4.000F, 8.000F, 6.000F, 8.000F)
                .texOffs(176, 0).addBox(-3.000F, -38.000F, -3.000F, 6.000F, 2.000F, 6.000F)
                .texOffs(0, 37).addBox(-6.000F, -16.000F, -9.000F, 12.000F, 1.000F, 18.000F)
                .texOffs(60, 37).addBox(-7.300F, -26.000F, -4.000F, 0.300F, 6.000F, 6.000F)
                .texOffs(74, 37).addBox(7.000F, -26.000F, -4.000F, 0.300F, 6.000F, 6.000F)
                .texOffs(88, 37).addBox(-3.000F, -42.000F, -16.000F, 6.000F, 14.000F, 7.000F)
                .texOffs(114, 37).addBox(-3.000F, -42.000F, -16.000F, 6.000F, 4.000F, 7.000F, new CubeDeformation(1.000F))
                , PartPose.offset(0.000F, 24.000F, 0.000F));

        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(140, 37).addBox(-4.000F, -7.000F, -11.000F, 8.000F, 7.000F, 13.000F)
                .texOffs(182, 37).addBox(-3.000F, -5.000F, -16.000F, 6.000F, 5.000F, 5.000F)
                .texOffs(204, 37).addBox(-2.000F, -5.000F, -16.500F, 4.000F, 2.000F, 0.500F)
                .texOffs(214, 37).addBox(-2.000F, -1.000F, -15.000F, 4.000F, 0.800F, 3.000F)
                .texOffs(228, 37).addBox(-3.000F, -10.000F, -7.000F, 6.000F, 3.000F, 7.000F)
                .texOffs(0, 59).addBox(-6.000F, -7.000F, -6.000F, 2.000F, 2.000F, 4.000F)
                .texOffs(12, 59).addBox(-8.000F, -10.000F, -6.000F, 2.000F, 3.000F, 4.000F)
                .texOffs(24, 59).addBox(-9.000F, -13.000F, -6.000F, 2.000F, 3.000F, 3.000F)
                .texOffs(34, 59).addBox(4.000F, -7.000F, -6.000F, 2.000F, 2.000F, 4.000F)
                .texOffs(46, 59).addBox(6.000F, -10.000F, -6.000F, 2.000F, 3.000F, 4.000F)
                .texOffs(58, 59).addBox(7.000F, -13.000F, -6.000F, 2.000F, 3.000F, 3.000F)
                .texOffs(68, 59).addBox(-4.200F, -6.000F, -9.000F, 0.200F, 3.000F, 4.000F)
                .texOffs(78, 59).addBox(4.000F, -6.000F, -9.000F, 0.200F, 3.000F, 4.000F)
                .texOffs(88, 59).addBox(-6.000F, -7.000F, -2.000F, 2.000F, 3.000F, 2.000F)
                .texOffs(96, 59).addBox(4.000F, -7.000F, -2.000F, 2.000F, 3.000F, 2.000F)
                , PartPose.offset(0.000F, -16.000F, -12.000F));

        root.addOrReplaceChild("leg_fl", CubeListBuilder.create()
                .texOffs(104, 59).addBox(-2.000F, 0.000F, -2.500F, 4.000F, 16.000F, 5.000F)
                .texOffs(122, 59).addBox(-2.000F, 0.000F, -2.500F, 4.000F, 7.000F, 5.000F, new CubeDeformation(1.000F))
                , PartPose.offset(-5.000F, 8.000F, -8.500F));

        root.addOrReplaceChild("leg_fr", CubeListBuilder.create()
                .texOffs(140, 59).addBox(-2.000F, 0.000F, -2.500F, 4.000F, 16.000F, 5.000F)
                .texOffs(158, 59).addBox(-2.000F, 0.000F, -2.500F, 4.000F, 7.000F, 5.000F, new CubeDeformation(1.000F))
                , PartPose.offset(5.000F, 8.000F, -8.500F));

        root.addOrReplaceChild("leg_bl", CubeListBuilder.create()
                .texOffs(176, 59).addBox(-2.000F, 0.000F, -2.500F, 4.000F, 16.000F, 5.000F)
                .texOffs(194, 59).addBox(-2.000F, 0.000F, -2.500F, 4.000F, 7.000F, 5.000F, new CubeDeformation(1.000F))
                , PartPose.offset(-5.000F, 8.000F, 8.500F));

        root.addOrReplaceChild("leg_br", CubeListBuilder.create()
                .texOffs(212, 59).addBox(-2.000F, 0.000F, -2.500F, 4.000F, 16.000F, 5.000F)
                .texOffs(230, 59).addBox(-2.000F, 0.000F, -2.500F, 4.000F, 7.000F, 5.000F, new CubeDeformation(1.000F))
                , PartPose.offset(5.000F, 8.000F, 8.500F));

        root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(0, 81).addBox(-1.500F, -2.000F, 0.000F, 3.000F, 4.000F, 9.000F)
                .texOffs(24, 81).addBox(-1.200F, -2.000F, 9.000F, 2.400F, 8.000F, 5.000F)
                .texOffs(40, 81).addBox(-1.500F, 2.000F, 13.000F, 3.000F, 6.000F, 4.000F)
                , PartPose.offset(0.000F, 0.000F, 11.000F));

        return LayerDefinition.create(mesh, 256, 256);
    }

    @Override
    public void setupAnim(FreezerCamelEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        head.yRot = netHeadYaw * Mth.DEG_TO_RAD * 0.7F;
        head.xRot = headPitch * Mth.DEG_TO_RAD * 0.7F;

        float swing = Mth.cos(limbSwing * 0.5F) * 1.1F * limbSwingAmount;
        legFl.xRot = swing;
        legBr.xRot = swing;
        legFr.xRot = -swing;
        legBl.xRot = -swing;

        tail.yRot = Mth.cos(ageInTicks * 0.1F) * 0.2F;
        tail.xRot = -0.2F + Mth.sin(ageInTicks * 0.07F) * 0.05F;
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay,
                               float r, float g, float b, float a) {
        root.render(pose, buffer, light, overlay, r, g, b, a);
    }
}
