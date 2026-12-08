package com.Akaneko.SurvivalMod.main.water;

import com.Akaneko.SurvivalMod.network.ModNetwork;
import com.Akaneko.SurvivalMod.network.WaterSyncPacket;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.Packet;
import com.mojang.logging.LogUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraftforge.event.TickEvent;

import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.network.NetworkDirection;
import org.slf4j.Logger;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class WaterEvents {

    private static final Logger LOGGER = LogUtils.getLogger();

    private static final float EXHAUSTION_THRESHOLD = 4.0F;
    private static final float SPRINT_PER_METER = 0.1F;
    private static final float SWIM_PER_METER = 0.01F;
    private static final float JUMP = 0.05F;
    private static final float SPRINT_JUMP = 0.2F;
    private static final float ATTACK = 0.1F;
    private static final float BLOCK_BREAK = 0.005F;

    private static class Track {
        boolean init = false;
        double x, y, z;
        boolean wasOnGround = true;
        float exhaustion = 0.0F;
    }

    private static final Map<UUID, Track> TRACKS = new HashMap<>();

    public static void register() {
        TickEvent.PlayerTickEvent.Post.BUS.addListener(WaterEvents::onPlayerTick);
        PlayerEvent.PlayerLoggedInEvent.BUS.addListener(WaterEvents::onLogin);
        PlayerEvent.PlayerRespawnEvent.BUS.addListener(WaterEvents::onRespawn);
        PlayerEvent.PlayerChangedDimensionEvent.BUS.addListener(WaterEvents::onChangeDimension);
        LivingEntityUseItemEvent.Finish.BUS.addListener(WaterEvents::onUseFinish);
        PlayerEvent.PlayerLoggedOutEvent.BUS.addListener(e -> TRACKS.remove(e.getEntity().getUUID()));

        AttackEntityEvent.BUS.addListener(event -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                addExhaustion(player, ATTACK);
            }
            return false;
        });
        BlockEvent.BreakEvent.BUS.addListener(event -> {
            if (event.getPlayer() instanceof ServerPlayer player) {
                addExhaustion(player, BLOCK_BREAK);
            }
            return false;
        });
    }

    private static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            sync(player);
        }
    }

    private static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            TRACKS.remove(player.getUUID());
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

    public static void addExhaustion(ServerPlayer player, float amount) {
        if (player.isCreative() || player.isSpectator()) {
            return;
        }
        Track t = TRACKS.computeIfAbsent(player.getUUID(), id -> new Track());
        t.exhaustion += amount;
        applyExhaustion(player, t);
    }

    private static void applyExhaustion(ServerPlayer player, Track t) {
        boolean changed = false;
        while (t.exhaustion >= EXHAUSTION_THRESHOLD) {
            t.exhaustion -= EXHAUSTION_THRESHOLD;
            int water = WaterData.get(player);
            if (water > 0) {
                WaterData.set(player, water - 1);
                changed = true;
            }
        }
        if (changed) {
            sync(player);
        }
    }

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

        Track t = TRACKS.computeIfAbsent(player.getUUID(), id -> new Track());
        double x = player.getX();
        double y = player.getY();
        double z = player.getZ();
        boolean onGround = player.onGround();

        if (t.init) {
            double dx = x - t.x;
            double dz = z - t.z;
            double dist = Math.sqrt(dx * dx + dz * dz);

            if (dist < 10.0) {
                if (player.isInWater()) {
                    t.exhaustion += (float) dist * SWIM_PER_METER;
                } else if (onGround && player.isSprinting()) {
                    t.exhaustion += (float) dist * SPRINT_PER_METER;
                }
            }

            if (t.wasOnGround && !onGround && y > t.y) {
                t.exhaustion += player.isSprinting() ? SPRINT_JUMP : JUMP;
            }
        }

        t.x = x;
        t.y = y;
        t.z = z;
        t.wasOnGround = onGround;
        t.init = true;

        applyExhaustion(player, t);
    }
}
