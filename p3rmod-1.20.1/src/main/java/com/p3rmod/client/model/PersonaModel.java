package com.p3rmod.client.model;

import com.p3rmod.P3RMod;
import com.p3rmod.core.PersonaSpecies;
import com.p3rmod.entity.PersonaEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class PersonaModel extends GeoModel<PersonaEntity> {
    @Override
    public ResourceLocation getModelResource(PersonaEntity animatable) {
        String safeId = PersonaSpecies.byId(animatable.getSpeciesId()).getId();
        return new ResourceLocation(P3RMod.MODID, "geo/persona/" + safeId + ".geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(PersonaEntity animatable) {
        String safeId = PersonaSpecies.byId(animatable.getSpeciesId()).getId();
        return new ResourceLocation(P3RMod.MODID, "textures/entity/persona/" + safeId + ".png");
    }

    @Override
    public ResourceLocation getAnimationResource(PersonaEntity animatable) {
        return new ResourceLocation(P3RMod.MODID, "animations/persona.animation.json");
    }
}
