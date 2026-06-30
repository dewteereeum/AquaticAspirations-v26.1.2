package net.dewteereeum.aquaticaspirations.item;

import net.dewteereeum.aquaticaspirations.AquaticAspirations;
import net.dewteereeum.aquaticaspirations.component.FishSizes;
import net.dewteereeum.aquaticaspirations.item.fish.FishTraits;
import net.dewteereeum.aquaticaspirations.item.fish.ResourceFishItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(AquaticAspirations.MODID);
    public static final DeferredRegister.Items FISH_ITEMS = DeferredRegister.createItems(AquaticAspirations.MODID);

    // FISH ITEMS
    public static final DeferredItem<Item> DIAMOND_FISH = FISH_ITEMS.registerItem("diamond_fish",
            properties -> new ResourceFishItem(properties, Items.DIAMOND, FishSizes.SMALL, FishTraits.TEST));
    public static final DeferredItem<Item> GOLD_FISH = FISH_ITEMS.registerItem("gold_fish",
            properties -> new ResourceFishItem(properties, Items.GOLD_INGOT, FishSizes.SMALL, FishTraits.HELIOPHILE));

    //ITEMS
    public static final DeferredItem<Item> DEBUG_STICK = ITEMS.registerItem("debug_stick",
            DebugStick::new);

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
        FISH_ITEMS.register(eventBus);
    }
}
