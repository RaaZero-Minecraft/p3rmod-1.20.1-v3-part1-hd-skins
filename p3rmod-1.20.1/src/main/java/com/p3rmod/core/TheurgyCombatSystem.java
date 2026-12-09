package com.p3rmod.world;

public class TheurgyCombatSystem {
    public static String[] getAvailableEffects() {
        return new String[]{"HARMAGEDDON", "RED_BLOOMS", "CADENZA"};
    }

    public static boolean isValidTheurgy(String name) {
        if (name == null) return false;
        for (String effect : getAvailableEffects()) {
            if (effect.equalsIgnoreCase(name)) return true;
        }
        return false;
    }
}
