package com.joaco.joacosmobs.client;

import com.joaco.joacosmobs.JoacosMobs;
import com.joaco.joacosmobs.entity.DeathBallEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/** La esfera se dibuja con partículas (ver DeathBallEntity.tick), así que acá no se renderiza nada. */
public class DeathBallRenderer extends EntityRenderer<DeathBallEntity> {
    private static final ResourceLocation TEX = new ResourceLocation(JoacosMobs.MODID, "textures/entity/freezer_camel.png");

    public DeathBallRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public void render(DeathBallEntity e, float yaw, float partialTick, PoseStack pose, MultiBufferSource buf, int light) {
        // nada
    }

    @Override
    public ResourceLocation getTextureLocation(DeathBallEntity e) {
        return TEX;
    }
}
