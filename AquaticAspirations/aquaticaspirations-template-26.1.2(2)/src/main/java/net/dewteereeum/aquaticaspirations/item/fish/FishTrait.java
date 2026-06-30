package net.dewteereeum.aquaticaspirations.item.fish;

import net.dewteereeum.aquaticaspirations.block.entity.fishtank.FishTankBlockEntity;

public abstract class FishTrait {

    private final String name;

    FishTrait(String name){
        this.name = name;
    }

    int getFishSpeed(FishTankBlockEntity fishTank){
        return 5;
    };

}
