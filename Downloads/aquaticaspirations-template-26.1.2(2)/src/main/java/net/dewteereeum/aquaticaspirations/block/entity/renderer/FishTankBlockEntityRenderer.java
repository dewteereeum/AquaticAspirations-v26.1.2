package net.dewteereeum.aquaticaspirations.block.entity.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.dewteereeum.aquaticaspirations.block.FishTankBlock;
import net.dewteereeum.aquaticaspirations.block.entity.fishtank.FishTankBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;

public class FishTankBlockEntityRenderer implements BlockEntityRenderer<FishTankBlockEntity, FishTankBlockEntityRenderState> {

    private final ItemModelResolver itemModelResolver;


    public FishTankBlockEntityRenderer(BlockEntityRendererProvider.Context context){
        itemModelResolver = context.itemModelResolver();

    }

    @Override
    public FishTankBlockEntityRenderState createRenderState() {
        return new FishTankBlockEntityRenderState();
    }

    @Override
    public void extractRenderState(FishTankBlockEntity blockEntity, FishTankBlockEntityRenderState state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);

        state.level = blockEntity.getLevel();
        state.rotation = blockEntity.getFishRenderRotation();
        state.facing = blockEntity.getBlockState().getValue(FishTankBlock.FACING);

        itemModelResolver.updateForTopItem(state.itemStackRenderState,
                blockEntity.inventory.getResource(0).toStack(), ItemDisplayContext.FIXED, blockEntity.getLevel(), null, 0);

    }

    @Override
    public void submit(FishTankBlockEntityRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {


        poseStack.pushPose();



        //FISH
        poseStack.pushPose();
        poseStack.translate(0.5f, 0.6f, 0.5f);
        poseStack.scale(0.5f, 0.5f, 0.5f);
        poseStack.mulPose(Axis.YP.rotationDegrees(switch (state.facing){
            case NORTH -> 180;
            case EAST -> -90;
            case SOUTH -> 0;
            case WEST -> 90;
            default -> 0;
        }));
        poseStack.mulPose(Axis.ZN.rotationDegrees(state.rotation));
        state.itemStackRenderState.submit(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        poseStack.popPose();

    }
}
