package net.dewteereeum.aquaticaspirations.block;

import com.mojang.serialization.MapCodec;
import net.dewteereeum.aquaticaspirations.block.entity.ModBlockEntities;
import net.dewteereeum.aquaticaspirations.block.entity.fishtank.FishTankBlockEntity;
import net.minecraft.WorldVersion;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.BucketResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jspecify.annotations.Nullable;

public class FishTankBlock extends BaseEntityBlock {

    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final MapCodec<FishTankBlock> CODEC = simpleCodec(FishTankBlock::new);

    public FishTankBlock(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    /* BLOCK ENTITY */
    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos worldPosition, BlockState blockState) {
        return new FishTankBlockEntity(worldPosition, blockState);
    }

    @Override
    public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player, ItemStack toolStack, boolean willHarvest, FluidState fluid) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if(blockEntity instanceof FishTankBlockEntity fishTankBlockEntity){
            fishTankBlockEntity.drops();
        }
        return super.onDestroyedByPlayer(state, level, pos, player, toolStack, willHarvest, fluid);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if(!level.isClientSide()){
            BlockEntity entity = level.getBlockEntity(pos);
            if(entity instanceof FishTankBlockEntity fishTankBlockEntity){
                player.openMenu(new SimpleMenuProvider(fishTankBlockEntity, Component.translatable("block.aquaticaspirations.fish_tank")), pos);
            } else {
                throw new IllegalStateException("Container Provider Missing!");
            }
        }
        return InteractionResult.SUCCESS;
    }

    //credit to Direwolf20 for fluid handling
    //https://github.com/Direwolf20-MC/JustDireThings/blob/main/src/main/java/com/direwolf20/justdirethings/common/blocks/FluidPlacerT1.java
    @Override
    protected InteractionResult useItemOn(ItemStack itemStack, BlockState state, Level level, BlockPos blockPos, Player player, InteractionHand hand, BlockHitResult blockHitResult) {
        if (level.isClientSide()) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (itemStack.isEmpty()) return InteractionResult.TRY_WITH_EMPTY_HAND;
        ItemAccess access = ItemAccess.forPlayerInteraction(player, hand);
        ResourceHandler<FluidResource> fluidHandlerItem = access.getCapability(Capabilities.Fluid.ITEM);
        if (fluidHandlerItem != null) {
            ResourceHandler<FluidResource> cap = level.getCapability(Capabilities.Fluid.BLOCK, blockPos, blockHitResult.getDirection());
            if (cap == null) return InteractionResult.TRY_WITH_EMPTY_HAND;
            FluidResource itemResource = fluidHandlerItem.getResource(0);
            int itemAmount = fluidHandlerItem.getAmountAsInt(0);
            int itemCapacity = fluidHandlerItem.getCapacityAsInt(0, itemResource);
            FluidResource blockResource = cap.getResource(0);
            int blockAmount = cap.getAmountAsInt(0);
            if (itemAmount < itemCapacity && blockAmount > 0 && !blockResource.isEmpty()) {
                try (Transaction tx = Transaction.openRoot()) {
                    int extracted = cap.extract(0, blockResource, itemCapacity, tx);
                    if (extracted > 0) {
                        int inserted = fluidHandlerItem.insert(0, blockResource, extracted, tx);
                        if (inserted > 0) {
                            if (inserted < extracted) {
                                cap.insert(0, blockResource, extracted - inserted, tx);
                            }
                            tx.commit();
                            level.playSound(null, blockPos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1F, 1.0F);
                            return InteractionResult.SUCCESS;
                        }
                    }
                }
            } else if (!itemResource.isEmpty() && itemAmount > 0) {
                try (Transaction tx = Transaction.openRoot()) {
                    int extracted = fluidHandlerItem.extract(0, itemResource, itemAmount, tx);
                    if (extracted > 0) {
                        int inserted = cap.insert(0, itemResource, extracted, tx);
                        if (inserted > 0) {
                            if (inserted < extracted) {
                                fluidHandlerItem.insert(0, itemResource, extracted - inserted, tx);
                            }
                            tx.commit();
                            level.playSound(null, blockPos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1F, 1.0F);
                            return InteractionResult.SUCCESS;
                        }
                    }
                }
            }
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState blockState, BlockEntityType<T> type) {
        if(level.isClientSide()){
            return null;
        }

        return createTickerHelper(type, ModBlockEntities.FISH_TANK_BE.get(), (level1, pos, state, entity) ->
                entity.tick(level1, pos, state));
    }
}
