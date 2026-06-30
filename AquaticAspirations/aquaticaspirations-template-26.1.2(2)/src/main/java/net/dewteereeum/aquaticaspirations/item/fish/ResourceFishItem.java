package net.dewteereeum.aquaticaspirations.item.fish;

import net.dewteereeum.aquaticaspirations.block.entity.fishtank.FishTankBlockEntity;
import net.dewteereeum.aquaticaspirations.component.FishSize;
import net.dewteereeum.aquaticaspirations.component.FishSizes;
import net.dewteereeum.aquaticaspirations.component.ModDataComponentTypes;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.jetbrains.annotations.Nullable;

public class ResourceFishItem extends Item {

    private final Item resource;
    private final FishSize defaultSize;
    private final FishTrait trait;
    private final boolean hasReqSub;
    private Block requiredSubstrate;

    public ResourceFishItem(Properties properties, Item resource, FishSize defaultSize, FishTrait trait){
        this(properties, resource, defaultSize, trait, null);
    }

    public ResourceFishItem(Properties properties, Item resource, FishSize defaultSize, FishTrait trait, @Nullable Block reqSub) {
        super(properties.stacksTo(1)
                .durability(100)
                .component(ModDataComponentTypes.FISH_SIZE.get(), defaultSize));

        this.resource = resource;
        this.defaultSize = defaultSize;
        this.trait = trait;
        if(reqSub == null){
            hasReqSub = false;
        } else {
            hasReqSub = true;
            requiredSubstrate = reqSub;
        }
    }

    public Item getResource(){
        return this.resource;
    }

    public FishSize getDefaultSize() {
        return defaultSize;
    }

    public int getFishSpeed(FishTankBlockEntity fishTankBlockEntity){
        return trait.getFishSpeed(fishTankBlockEntity);
    }

    public boolean requiresSubstrate(){
        return hasReqSub;
    }

    public Block getRequiredSubstrate() {
        if(hasReqSub) {
            return requiredSubstrate;
        }
        else return Blocks.SAND;
    }

}
