package com.Akaneko.SurvivalMod.main.client;

import com.Akaneko.SurvivalMod.main.SurvivalMod;
import com.Akaneko.SurvivalMod.main.water.ClientWaterData;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class WaterHud {

    private static final Identifier EMPTY = tex("water_empty");
    private static final Identifier HALF = tex("water_half");
    private static final Identifier FULL = tex("water_full");

    private static Identifier tex(String name) {
        return Identifier.fromNamespaceAndPath(
                SurvivalMod.MOD_ID, "textures/gui/" + name + ".png"
        );
    }

    public static void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker){
        Minecraft mc = Minecraft.getInstance();
        Hud hud = mc.gui.hud;
        LivingEntity vehicle = hud.getPlayerVehicleWithHealth();

        if (mc.gameMode == null || !mc.gameMode.canHurtPlayer()){
            return;
        }

        if (hud.getVehicleMaxHearts(vehicle) > 0) {
            return;
        }

        int width = graphics.guiWidth();
        int height = graphics.guiHeight();

        int right = width / 2 + 91;
        int y = height - 39 - 10;

        Player player = mc.player;
        if (player != null) {
            boolean airShown = player.isEyeInFluid(FluidTags.WATER) || player.getAirSupply() < player.getMaxAirSupply();
            if (airShown) {
                y -= 10;
            }
        }

        int water = ClientWaterData.get();

        for (int i = 0; i < 10; i++){
            int x = right - i * 8 - 9;
            int value = water - i * 2;

            Identifier icon = value >= 2 ? FULL : (value == 1 ? HALF : EMPTY);
            graphics.blit(RenderPipelines.GUI_TEXTURED, icon, x, y, 0f, 0f, 9, 9, 9, 9);
        }
    }
}
