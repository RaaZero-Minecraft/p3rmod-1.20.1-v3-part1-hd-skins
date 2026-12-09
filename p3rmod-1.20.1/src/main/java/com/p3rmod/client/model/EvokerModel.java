package com.p3rmod.client.model;

import com.p3rmod.P3RMod;
import com.p3rmod.item.EvokerItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class EvokerModel extends GeoModel<EvokerItem> {
    @Override
    public ResourceLocation getModelResource(EvokerItem animatable) {
        return new ResourceLocation(P3RMod.MODID, "geo/evoker.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(EvokerItem animatable) {
        return new ResourceLocation(P3RMod.MODID, "textures/item/evoker_3d.png");
    }

    @Override
    public ResourceLocation getAnimationResource(EvokerItem animatable) {
        return new ResourceLocation(P3RMod.MODID, "animations/evoker.animation.json");
    }
}
