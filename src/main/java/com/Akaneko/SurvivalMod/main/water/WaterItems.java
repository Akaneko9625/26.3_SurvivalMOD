package com.Akaneko.SurvivalMod.main.water;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;

import javax.xml.crypto.Data;
import java.util.HashMap;
import java.util.Map;

public class WaterItems {

    private static final int WATER_BOTTLE = 6;

    private static final Map<Item, Integer> RESTORE = new HashMap<>();

    static {
        RESTORE.put(Items.MELON_SLICE, 2);
        RESTORE.put(Items.APPLE, 1);
        RESTORE.put(Items.SWEET_BERRIES, 1);
        RESTORE.put(Items.MILK_BUCKET, 4);
    }

    public static int getRestore(ItemStack stack) {
        if (stack.getItem() instanceof WaterRestoring restoring) {
            return restoring.getWaterRestore();
        }
        if (stack.is(Items.POTION)) {
            PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
            return contents != null && contents.is(Potions.WATER) ? WATER_BOTTLE : 0;
        }
        return RESTORE.getOrDefault(stack.getItem(), 0);
    }

    public interface WaterRestoring {
        int getWaterRestore();
    }
}
