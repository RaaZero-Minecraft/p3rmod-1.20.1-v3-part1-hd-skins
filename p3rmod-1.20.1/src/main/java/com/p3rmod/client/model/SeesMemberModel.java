package com.p3rmod.client.model;

import com.p3rmod.P3RMod;
import com.p3rmod.entity.SeesMemberEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class SeesMemberModel extends GeoModel<SeesMemberEntity> {
    @Override
    public ResourceLocation getModelResource(SeesMemberEntity animatable) {
        return new ResourceLocation(P3RMod.MODID, "geo/sees/sees_" + animatable.getRole().id + ".geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(SeesMemberEntity animatable) {
        return new ResourceLocation(P3RMod.MODID, "textures/entity/sees/sees_" + animatable.getRole().id + ".png");
    }

    @Override
    public ResourceLocation getAnimationResource(SeesMemberEntity animatable) {
        return new ResourceLocation(P3RMod.MODID, "animations/strega.animation.json");
    }
}
