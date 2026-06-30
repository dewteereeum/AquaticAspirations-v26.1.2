package net.dewteereeum.aquaticaspirations.item;

import net.dewteereeum.aquaticaspirations.block.entity.fishtank.FishTankBlockEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;

public class DebugStick extends Item {
    public DebugStick(Properties properties) {
        super(properties);
    }


    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        if(context.getLevel().getBlockEntity(context.getClickedPos()) instanceof FishTankBlockEntity fishTankBlockEntity){
            context.getPlayer().sendSystemMessage(Component.literal(fishTankBlockEntity.debugInfo()));
        }

        return InteractionResult.CONSUME;
    }
}
