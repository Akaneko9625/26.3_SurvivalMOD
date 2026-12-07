package com.Akaneko.SurvivalMod.main.water;

public class ClientWaterData {

    public static final int MAX_WATER = 20;

    private static int water = 20;

    public static int get() {
        return water;
    }

    public static void set(int value) {
        water = Math.max(0, Math.min(MAX_WATER, value));
    }
}