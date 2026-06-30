package net.dewteereeum.aquaticaspirations.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public class WorldUtil {


    public static boolean canSeeSun(Level level, BlockPos pos) {
        //Courtesy of Mekanism Devs: https://github.com/mekanism/Mekanism/blob/1.21.x/src/main/java/mekanism/common/util/WorldUtils.java
        return level != null && level.dimensionType().hasSkyLight() && level.getSkyDarken() < 4 && level.canSeeSky(pos);
    }

}
