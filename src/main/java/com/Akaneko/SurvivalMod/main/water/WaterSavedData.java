package com.Akaneko.SurvivalMod.main.water;

import com.Akaneko.SurvivalMod.main.SurvivalMod;
import com.Akaneko.SurvivalMod.regi.tab.SurvivalMain;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class WaterSavedData extends SavedData {

    public static final Codec<WaterSavedData> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.unboundedMap(Codec.STRING, Codec.INT)
                            .fieldOf("waters")
                            .forGetter(data -> data.waters)
            ).apply(instance, WaterSavedData::new));

    public static final SavedDataType<WaterSavedData> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(SurvivalMod.MOD_ID, "water"),
            WaterSavedData::new,
            CODEC,
            null
    );

    private final Map<String, Integer> waters;

    public WaterSavedData() {
        this.waters = new HashMap<>();
    }

    private WaterSavedData(Map<String, Integer> loaded) {
        this.waters = new HashMap<>(loaded);
    }

    public int get(UUID uuid) {
        return waters.getOrDefault(uuid.toString(), WaterData.MAX_WATER);
    }

    public void set(UUID uuid, int value) {
        waters.put(uuid.toString(), value);
        setDirty();
    }
}
