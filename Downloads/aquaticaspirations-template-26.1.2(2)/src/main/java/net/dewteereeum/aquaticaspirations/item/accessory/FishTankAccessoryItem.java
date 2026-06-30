package net.dewteereeum.aquaticaspirations.item.accessory;

import net.minecraft.world.item.Item;

public class FishTankAccessoryItem extends Item {

    private float qualityModifier;
    public FishTankAccessoryItem(Properties properties, float qualityModifier) {
        super(properties);
        this.qualityModifier = qualityModifier;
    }

    public float getQualityModifier(){
        return qualityModifier;
    }
}
