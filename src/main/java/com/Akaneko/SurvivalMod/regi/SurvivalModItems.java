package com.Akaneko.SurvivalMod.regi;

import com.Akaneko.SurvivalMod.item.food.drink.Canteen;
import com.Akaneko.SurvivalMod.main.SurvivalMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Function;

public class SurvivalModItems {

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, SurvivalMod.MOD_ID);

    public static RegistryObject<Item> register(String name, Function<Item.Properties, Item> itemFunction) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(SurvivalMod.MOD_ID, name));
        return ITEMS.register(name, () -> itemFunction.apply(new Item.Properties().setId(key)));
    }

    public static final RegistryObject<Item> CANTEEN =
            register("canteen", Canteen::new);
}
