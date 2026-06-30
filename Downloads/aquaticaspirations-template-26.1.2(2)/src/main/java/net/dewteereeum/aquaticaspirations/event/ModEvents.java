package net.dewteereeum.aquaticaspirations.event;


import net.dewteereeum.aquaticaspirations.AquaticAspirations;
import net.dewteereeum.aquaticaspirations.block.entity.ModBlockEntities;
import net.dewteereeum.aquaticaspirations.block.entity.fishtank.FishTankBlockEntity;
import net.dewteereeum.aquaticaspirations.block.substrate.SubstrateBlockItem;
import net.dewteereeum.aquaticaspirations.component.FishSizes;
import net.dewteereeum.aquaticaspirations.component.ModDataComponentTypes;
import net.dewteereeum.aquaticaspirations.item.fish.ResourceFishItem;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@EventBusSubscriber(modid = AquaticAspirations.MODID)
public class ModEvents {

    @SubscribeEvent
    public static void addFishToolTips(ItemTooltipEvent event){
        if(event.getItemStack().getItem() instanceof ResourceFishItem){
            var ttstring = event.getItemStack().getOrDefault(ModDataComponentTypes.FISH_SIZE, FishSizes.TINY).getTooltip();
            event.getToolTip().add(Component.translatable(ttstring));
        }
    }

    @SubscribeEvent
    public static void addSubToolTips(ItemTooltipEvent event){
        if(event.getItemStack().getItem() instanceof SubstrateBlockItem substrateBlockItem){
            event.getToolTip().add(Component.literal(String.valueOf(substrateBlockItem.getQualityModifier())));
        }
    }

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event){
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, ModBlockEntities.FISH_TANK_BE.get(), FishTankBlockEntity::getFluidTank);
    }

}
