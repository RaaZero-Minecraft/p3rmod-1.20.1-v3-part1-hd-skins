package com.p3rmod.client;

public final class ClientDarkHourState {
    private static volatile boolean active;

    private ClientDarkHourState() {}

    public static void setActive(boolean value) {
        active = value;
    }

    public static boolean isActive() {
        return active;
    }
}
