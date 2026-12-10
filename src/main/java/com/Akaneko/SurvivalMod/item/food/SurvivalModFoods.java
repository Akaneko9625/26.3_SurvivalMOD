package com.Akaneko.SurvivalMod.item.food;

import net.minecraft.world.food.FoodProperties;

public class SurvivalModFoods {

    public static final FoodProperties CANTEEN = new FoodProperties.Builder()
            .nutrition(0)
            .saturationModifier(0)
            //.meat() //狼
            //.fast() //早く
            .alwaysEdible()
            .build();
}
