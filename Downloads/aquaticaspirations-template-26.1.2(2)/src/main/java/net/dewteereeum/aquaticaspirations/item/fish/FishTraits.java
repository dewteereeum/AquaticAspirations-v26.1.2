package net.dewteereeum.aquaticaspirations.item.fish;

import net.dewteereeum.aquaticaspirations.block.entity.fishtank.FishTankBlockEntity;
import net.dewteereeum.aquaticaspirations.util.WorldUtil;

public class FishTraits {

    public static FishTrait TEST = new FishTrait("test") {
        @Override
        int getFishSpeed(FishTankBlockEntity fishTank) {
            return 5;
        }
    };

    public static FishTrait HELIOPHILE = new FishTrait("heliophile") {
        @Override
        public int getFishSpeed(FishTankBlockEntity fishTank) {
            if(WorldUtil.canSeeSun(fishTank.getLevel(), fishTank.getBlockPos())){
                return 7;
            } else {
                return 2;
            }
        }
    };
}
