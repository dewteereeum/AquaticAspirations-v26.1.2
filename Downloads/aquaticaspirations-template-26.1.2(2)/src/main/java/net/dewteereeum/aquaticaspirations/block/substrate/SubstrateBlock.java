package net.dewteereeum.aquaticaspirations.block.substrate;

import net.minecraft.world.level.block.Block;

public class SubstrateBlock extends Block {

    private float qualityModifier;

    public SubstrateBlock(Properties properties, float qualityModifier) {
        super(properties);
        this.qualityModifier = qualityModifier;
    }

    public float getQualityModifier(){
        return qualityModifier;
    }
}
