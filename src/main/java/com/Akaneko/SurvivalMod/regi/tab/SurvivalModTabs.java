package com.Akaneko.SurvivalMod.regi.tab;

import com.Akaneko.SurvivalMod.main.SurvivalMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class SurvivalModTabs {

    public static final DeferredRegister<CreativeModeTab> MOD_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SurvivalMod.MOD_ID);

    public static final RegistryObject<CreativeModeTab> SURVIVAL_MAIN = MOD_TABS.register("survival",
            () -> {return CreativeModeTab.builder()
                    .icon(() -> new ItemStack(Items.IRON_SWORD))
                    .title(Component.translatable("itemGroup.survival_main"))
                    .displayItems((parameters, output) -> {
                        for (Item item:SurvivalMain.items){
                            output.accept(item);
                        }
                    })
                    .build();
            }
    );
}
