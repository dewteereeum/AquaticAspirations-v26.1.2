package net.dewteereeum.aquaticaspirations.block.entity.renderer;

import com.mojang.blaze3d.vertex.QuadInstance;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.Property;

public class FishTankBlockEntityRenderState extends BlockEntityRenderState {
    public Level level;
    public float rotation;
    public Direction facing;


    public final ItemStackRenderState itemStackRenderState = new ItemStackRenderState();
}
