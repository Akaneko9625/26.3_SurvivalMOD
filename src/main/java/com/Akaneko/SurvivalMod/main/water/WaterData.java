package com.Akaneko.SurvivalMod.main.water;

import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class WaterData {

    public static final int MAX_WATER = 20;

    private static Map<UUID, Integer> WATER = new HashMap<>();

    public static int get(Player player){
        return WATER.getOrDefault(player.getUUID(), MAX_WATER);
    }

    public static void set(Player player, int value) {
        WATER.put(player.getUUID(), Math.max(0, Math.min(MAX_WATER, value)));
    }
}
