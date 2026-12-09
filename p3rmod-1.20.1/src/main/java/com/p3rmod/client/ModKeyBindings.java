package com.p3rmod.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public class ModKeyBindings {
    public static final String CATEGORY = "key.categories.p3rmod";

    public static final KeyMapping SUMMON_KEY = new KeyMapping(
            "key.p3rmod.summon", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, CATEGORY);
    public static final KeyMapping CAST_SKILL_KEY = new KeyMapping(
            "key.p3rmod.cast_skill", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, CATEGORY);
    public static final KeyMapping CYCLE_SKILL_KEY = new KeyMapping(
            "key.p3rmod.cycle_skill", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_X, CATEGORY);
    public static final KeyMapping CYCLE_PERSONA_KEY = new KeyMapping(
            "key.p3rmod.cycle_persona", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, CATEGORY);
    public static final KeyMapping THEURGY_KEY = new KeyMapping(
            "key.p3rmod.theurgy", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, CATEGORY);
}
