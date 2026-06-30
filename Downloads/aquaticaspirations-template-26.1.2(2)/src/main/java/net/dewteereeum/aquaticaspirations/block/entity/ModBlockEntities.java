package net.dewteereeum.aquaticaspirations.block.entity;

import net.dewteereeum.aquaticaspirations.AquaticAspirations;
import net.dewteereeum.aquaticaspirations.block.ModBlocks;
import net.dewteereeum.aquaticaspirations.block.entity.fishtank.FishTankBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, AquaticAspirations.MODID);

    public static final Supplier<BlockEntityType<FishTankBlockEntity>> FISH_TANK_BE =
            BLOCK_ENTITIES.register("fish_tank_be", () -> new BlockEntityType<>(
                    FishTankBlockEntity::new, ModBlocks.FISH_TANK_BLOCK.get()
            ));



    public static void register(IEventBus eventBus){
        BLOCK_ENTITIES.register(eventBus);
    }
}
