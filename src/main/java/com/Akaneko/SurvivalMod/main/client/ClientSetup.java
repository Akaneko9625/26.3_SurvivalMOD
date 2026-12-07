package com.Akaneko.SurvivalMod.main.client;

import com.Akaneko.SurvivalMod.main.SurvivalMod;
import net.minecraft.resources.Identifier;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.client.gui.overlay.ForgeLayeredDraw;

public class ClientSetup {

    public static void register(){
        AddGuiOverlayLayersEvent.BUS.addListener(ClientSetup::onAddLayers);
    }

    private static void onAddLayers(AddGuiOverlayLayersEvent event){
        event.getLayeredDraw().addAbove(
                ForgeLayeredDraw.HOTBAR_AND_DECOS,
                Identifier.fromNamespaceAndPath(SurvivalMod.MOD_ID, "water_hub"),
                ForgeLayeredDraw.HEALTH_BAR,
                WaterHud::render
        );
    }
}
