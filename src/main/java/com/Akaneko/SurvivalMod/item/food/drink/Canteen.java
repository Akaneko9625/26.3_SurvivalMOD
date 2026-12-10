package com.Akaneko.SurvivalMod.item.food.drink;

import com.Akaneko.SurvivalMod.item.food.SurvivalModFoods;
import com.Akaneko.SurvivalMod.main.water.WaterItems;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;

public class Canteen extends Item implements WaterItems.WaterRestoring {
    private static final int WATER_RESTORE = 10;

    public Canteen(Properties properties) {
        super(properties
                .stacksTo(1)
                .food(SurvivalModFoods.CANTEEN)
        );
    }

    @Override
    public int getWaterRestore() {
        return WATER_RESTORE;
    }

    @Override
    public int getUseDuration(ItemStack itemStack, LivingEntity user) {
        return 20 * 3;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack itemStack) {
        return ItemUseAnimation.DRINK;
    }
}
