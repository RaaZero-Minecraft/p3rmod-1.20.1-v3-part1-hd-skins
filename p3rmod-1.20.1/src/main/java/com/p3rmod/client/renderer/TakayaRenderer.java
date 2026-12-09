package com.p3rmod.client.renderer;

import com.p3rmod.client.model.TakayaModel;
import com.p3rmod.entity.TakayaEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class TakayaRenderer extends GeoEntityRenderer<TakayaEntity> {
    public TakayaRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new TakayaModel());
    }
}
