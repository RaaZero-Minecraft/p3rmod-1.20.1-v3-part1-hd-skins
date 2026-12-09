package com.p3rmod.client.renderer;

import com.p3rmod.client.model.SeesMemberModel;
import com.p3rmod.entity.SeesMemberEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class SeesMemberRenderer extends GeoEntityRenderer<SeesMemberEntity> {
    public SeesMemberRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new SeesMemberModel());
    }
}
