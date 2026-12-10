package com.Akaneko.SurvivalMod.main;

import com.Akaneko.SurvivalMod.main.client.ClientSetup;
import com.Akaneko.SurvivalMod.main.water.WaterEvents;
import com.Akaneko.SurvivalMod.network.ModNetwork;
import com.Akaneko.SurvivalMod.regi.SurvivalModItems;
import com.Akaneko.SurvivalMod.regi.tab.SurvivalModTabs;
import net.minecraftforge.common.crafting.conditions.ICondition;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(SurvivalMod.MOD_ID)
public class SurvivalMod {

    public static final String MOD_ID = "survivalmod";

    public SurvivalMod(FMLJavaModLoadingContext context){
        SurvivalModTabs.MOD_TABS.register(context.getModBusGroup());
        SurvivalModItems.ITEMS.register(context.getModBusGroup());
        ClientSetup.register();
        WaterEvents.register();
        ModNetwork.register();
    }
}
