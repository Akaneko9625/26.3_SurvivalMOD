package com.Akaneko.SurvivalMod.main.water;

import com.Akaneko.SurvivalMod.network.ModNetwork;
import com.Akaneko.SurvivalMod.network.WaterSyncPacket;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.Packet;
import com.mojang.logging.LogUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraftforge.event.TickEvent;

import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.network.NetworkDirection;
import org.slf4j.Logger;

public class WaterEvents {

    private static final Logger LOGGER = LogUtils.getLogger();

    private static final int DECREASE_INTERVAL = 20 * 5;

    public static void register() {
        TickEvent.PlayerTickEvent.Post.BUS.addListener(WaterEvents::onPlayerTick);
        PlayerEvent.PlayerLoggedInEvent.BUS.addListener(WaterEvents::onLogin);
        PlayerEvent.PlayerRespawnEvent.BUS.addListener(WaterEvents::onRespawn);
        PlayerEvent.PlayerChangedDimensionEvent.BUS.addListener(WaterEvents::onChangeDimension);
        LivingEntityUseItemEvent.Finish.BUS.addListener(WaterEvents::onUseFinish);
    }

    private static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            sync(player);
        }
    }

    private static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            if (!event.isEndConquered()) {
                WaterData.set(player, WaterData.MAX_WATER);
            }
            sync(player);
        }
    }

    private static void onChangeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            sync(player);
        }
    }

    private static final int WATER_BOTTOLE_RESTORE = 6;

    private static void onUseFinish(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (!isWaterBottole(event.getItem())) {
            return;
        }

        int newWater = WaterData.get(player) + WATER_BOTTOLE_RESTORE;
        WaterData.set(player, newWater);
        LOGGER.info("water bottole: now {}", WaterData.get(player));
        sync(player);
    }

    private static boolean isWaterBottole(ItemStack stack) {
        if (!stack.is(Items.POTION)) {
            return false;
        }
        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        return contents != null && contents.is(Potions.WATER);
    }

    public static void sync(ServerPlayer player) {
        Packet<?> packet = NetworkDirection.PLAY_TO_CLIENT.buildPacket(
                ModNetwork.CHANNEL, new WaterSyncPacket(WaterData.get(player))
        );
        player.connection.send(packet);
    }

    private static final int DAMAGE_INTERVAL = 80;

    private static void onPlayerTick(TickEvent.PlayerTickEvent.Post event) {
        // サーバー側のプレイヤーだけ処理する
        if (!(event.player() instanceof ServerPlayer player)) {
            return;
        }

        // クリエイティブとスペクテイターでは減らさない
        if (player.isCreative() || player.isSpectator()) {
            return;
        }

        if (WaterData.get(player) <= 0 && player.tickCount % DAMAGE_INTERVAL == 0) {
            if (player.level() instanceof ServerLevel serverLevel) {
                player.hurtServer(serverLevel, player.damageSources().starve(), 1.0F);
            }
        }

        // 5秒(100tick)ごとにだけ減らす
        if (player.tickCount % DECREASE_INTERVAL != 0) {
            return;
        }

        int water = WaterData.get(player);
        if (water > 0) {
            int newWater = water - 1;
            WaterData.set(player, newWater);
            LOGGER.info("water: {} -> {}", water, newWater);
            sync(player);
        }
    }
}
