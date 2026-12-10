package com.Akaneko.SurvivalMod.item.food.drink;

import com.Akaneko.SurvivalMod.main.water.WaterItems;
import net.minecraft.world.item.Item;

public class DrinkItem extends Item implements WaterItems.WaterRestoring {
    private final int waterRestore;

    public DrinkItem(Properties properties, int waterRestore) {
        super(properties);
        this.waterRestore = waterRestore;
    }

    @Override
    public int getWaterRestore() {
        return waterRestore;
    }
}
