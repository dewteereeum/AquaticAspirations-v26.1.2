package net.dewteereeum.aquaticaspirations.creativetab;

import net.dewteereeum.aquaticaspirations.AquaticAspirations;
import net.dewteereeum.aquaticaspirations.block.ModBlocks;
import net.dewteereeum.aquaticaspirations.item.ModItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModCreativeModTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, AquaticAspirations.MODID);

    public static final Supplier<CreativeModeTab> AQUATICASPIRATIONS_ITEMS_TAB = CREATIVE_MODE_TABS
            .register("aquaticaspirations_items_tab", () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModItems.DIAMOND_FISH.get()))
                    .title(Component.translatable("creativetab.aquaticaspirations.items"))
                    .displayItems((itemDisplayParameters, output) -> {
                        output.accept(ModItems.DIAMOND_FISH);
                        output.accept(ModItems.GOLD_FISH);
                        output.accept(ModItems.DEBUG_STICK);

                    }).build());

    public static final Supplier<CreativeModeTab> AQUATICASPIRATIONS_BLOCKS_TAB = CREATIVE_MODE_TABS
            .register("aquaticaspirations_blocks_tab", () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(Blocks.GOLD_BLOCK))
                    .title(Component.translatable("creativetab.aquaticaspirations.blocks"))
                    .displayItems((itemDisplayParameters, output) -> {
                        output.accept(ModBlocks.FISH_TANK_BLOCK);
                        output.accept(ModBlocks.IMPROVED_SUBSTRATE_BLOCK);

                    })
                    .build());

    public static void register(IEventBus eventBus){
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
