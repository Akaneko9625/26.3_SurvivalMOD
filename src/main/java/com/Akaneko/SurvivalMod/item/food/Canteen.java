package com.Akaneko.SurvivalMod.item.food;

import com.Akaneko.SurvivalMod.item.food.drink.DrinkItem;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;

public class Canteen extends Item {
    public Canteen(Properties properties) {
        super(properties
                .stacksTo(1)
                .food(SurvivalModFoods.CANTEEN));
        new DrinkItem(properties, 5);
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
