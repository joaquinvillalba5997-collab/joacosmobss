package com.joaco.joacosmobs.client;

import com.joaco.joacosmobs.JoacosMobs;
import com.joaco.joacosmobs.entity.FreezerCamelEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class FreezerCamelRenderer extends MobRenderer<FreezerCamelEntity, FreezerCamelModel> {
    private static final ResourceLocation NORMAL = new ResourceLocation(JoacosMobs.MODID, "textures/entity/freezer_camel.png");
    private static final ResourceLocation GOLDEN = new ResourceLocation(JoacosMobs.MODID, "textures/entity/freezer_camel_golden.png");

    public FreezerCamelRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new FreezerCamelModel(ctx.bakeLayer(FreezerCamelModel.LAYER)), 1.2F);
    }

    @Override
    public ResourceLocation getTextureLocation(FreezerCamelEntity entity) {
        return entity.getForm() >= 5 ? GOLDEN : NORMAL;
    }
}
