package com.p3rmod.core;

public final class PersonaRosterIntegration {
    public static final int REQUIRED_PERSONA_COUNT = 54;

    public static int getMissingCount(int currentCount) {
        return Math.max(0, REQUIRED_PERSONA_COUNT - currentCount);
    }
}
