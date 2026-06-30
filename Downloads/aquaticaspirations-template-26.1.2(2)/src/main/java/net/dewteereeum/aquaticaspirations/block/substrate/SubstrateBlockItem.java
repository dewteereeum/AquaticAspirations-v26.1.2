package net.dewteereeum.aquaticaspirations.block.substrate;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;

public class SubstrateBlockItem extends BlockItem {

    private float qualityModifier;

    public SubstrateBlockItem(Block block, Properties properties) {
        super(block, properties);
        if(block instanceof SubstrateBlock subBlock){
            this.qualityModifier = subBlock.getQualityModifier();
        }
    }

    public float getQualityModifier(){
        return qualityModifier;
    }
}
