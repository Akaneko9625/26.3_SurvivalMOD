package com.Akaneko.SurvivalMod.network;

import com.Akaneko.SurvivalMod.main.SurvivalMod;
import com.Akaneko.SurvivalMod.main.water.ClientWaterData;
import net.minecraft.resources.Identifier;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.SimpleChannel;

public class ModNetwork {

    public static final SimpleChannel CHANNEL = ChannelBuilder
            .named(Identifier.fromNamespaceAndPath(SurvivalMod.MOD_ID, "main"))
            .networkProtocolVersion(1)
            .simpleChannel();

    public static void register() {
        CHANNEL.messageBuilder(WaterSyncPacket.class, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((packet, buf) -> buf.writeInt(packet.water()))
                .decoder(buf -> new WaterSyncPacket(buf.readInt()))
                .consumerMainThread((packet, ctx) -> ClientWaterData.set(packet.water()))
                .add();
        CHANNEL.build();
    }
}
