package com.p3rmod.client.model;

import com.p3rmod.P3RMod;
import com.p3rmod.entity.ChidoriEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class ChidoriModel extends GeoModel<ChidoriEntity> {
    @Override
    public ResourceLocation getModelResource(ChidoriEntity animatable) {
        return new ResourceLocation(P3RMod.MODID, "geo/strega_chidori.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(ChidoriEntity animatable) {
        return new ResourceLocation(P3RMod.MODID, "textures/entity/strega_chidori.png");
    }

    @Override
    public ResourceLocation getAnimationResource(ChidoriEntity animatable) {
        return new ResourceLocation(P3RMod.MODID, "animations/strega.animation.json");
    }
}
