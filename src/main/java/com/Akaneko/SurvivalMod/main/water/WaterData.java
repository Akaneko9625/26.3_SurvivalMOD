package com.Akaneko.SurvivalMod.main.water;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class WaterData {

    public static final int MAX_WATER = 20;

    private static WaterSavedData storage(Player player) {
        MinecraftServer server = player.level().getServer();
        if (server == null) {
            return null;
        }
        return server.getDataStorage().computeIfAbsent(WaterSavedData.TYPE);
    }

    public static int get(Player player){
        WaterSavedData data = storage(player);
        return data == null ? MAX_WATER : data.get(player.getUUID());
    }

    public static void set(Player player, int value) {
        WaterSavedData data = storage(player);
        if (data != null) {
            data.set(player.getUUID(), Math.max(0, Math.min(MAX_WATER, value)));
        }
    }
}
