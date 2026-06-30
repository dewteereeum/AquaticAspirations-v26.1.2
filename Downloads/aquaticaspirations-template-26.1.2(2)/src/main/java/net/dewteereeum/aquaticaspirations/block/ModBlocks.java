package net.dewteereeum.aquaticaspirations.block;


import net.dewteereeum.aquaticaspirations.AquaticAspirations;
import net.dewteereeum.aquaticaspirations.block.substrate.SubstrateBlock;
import net.dewteereeum.aquaticaspirations.block.substrate.SubstrateBlockItem;
import net.dewteereeum.aquaticaspirations.item.ModItems;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Function;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(AquaticAspirations.MODID);

    public static final DeferredBlock<Block> IMPROVED_SUBSTRATE_BLOCK = registerSubstrateBlock("improved_substrate_block",
            properties -> new SubstrateBlock(properties.sound(SoundType.SOUL_SAND), 2.0f));
    public static final DeferredBlock<Block> FISH_TANK_BLOCK = registerBlock("fish_tank_block",
            properties -> new FishTankBlock(properties.sound(SoundType.GLASS).noOcclusion()));


    private static <T extends Block> DeferredBlock<T> registerBlock(String name, Function<BlockBehaviour.Properties, T> function){
        DeferredBlock<T> toReturn = BLOCKS.registerBlock(name, function);
        registerBlockItem(name, toReturn);
        return toReturn;
    }

    private static <T extends Block> DeferredBlock<T> registerSubstrateBlock(String name, Function<BlockBehaviour.Properties, T> function){
        DeferredBlock<T> toReturn = BLOCKS.registerBlock(name, function);
        registerSubstrateBlockItem(name, toReturn);
        return toReturn;
    }

    private static <T extends Block> void registerBlockItem(String name, DeferredBlock<T> block){
        ModItems.ITEMS.registerItem(name,
                properties -> new BlockItem(block.get(), properties.useBlockDescriptionPrefix()));
    }

    private static <T extends Block> void registerSubstrateBlockItem(String name, DeferredBlock<T> block){
        ModItems.ITEMS.registerItem(name,
                properties -> new SubstrateBlockItem(block.get(), properties.useBlockDescriptionPrefix()));
    }

    public static void register(IEventBus eventBus){
        BLOCKS.register(eventBus);
    }
}
