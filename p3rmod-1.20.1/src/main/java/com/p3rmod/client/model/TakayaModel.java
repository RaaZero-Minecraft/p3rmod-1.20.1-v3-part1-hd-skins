package com.p3rmod.client.model;

import com.p3rmod.P3RMod;
import com.p3rmod.entity.TakayaEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class TakayaModel extends GeoModel<TakayaEntity> {
    @Override
    public ResourceLocation getModelResource(TakayaEntity animatable) {
        return new ResourceLocation(P3RMod.MODID, "geo/strega_takaya.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(TakayaEntity animatable) {
        return new ResourceLocation(P3RMod.MODID, "textures/entity/strega_takaya.png");
    }

    @Override
    public ResourceLocation getAnimationResource(TakayaEntity animatable) {
        return new ResourceLocation(P3RMod.MODID, "animations/strega.animation.json");
    }
}
