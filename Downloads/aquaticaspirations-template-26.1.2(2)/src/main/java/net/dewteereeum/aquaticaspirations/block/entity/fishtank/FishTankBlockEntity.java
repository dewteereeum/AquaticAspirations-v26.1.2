package net.dewteereeum.aquaticaspirations.block.entity.fishtank;

import net.dewteereeum.aquaticaspirations.block.substrate.SubstrateBlock;
import net.dewteereeum.aquaticaspirations.block.entity.ModBlockEntities;
import net.dewteereeum.aquaticaspirations.block.substrate.SubstrateBlockItem;
import net.dewteereeum.aquaticaspirations.component.FishSizes;
import net.dewteereeum.aquaticaspirations.component.ModDataComponentTypes;
import net.dewteereeum.aquaticaspirations.item.ModItems;
import net.dewteereeum.aquaticaspirations.item.accessory.FishTankAccessoryItem;
import net.dewteereeum.aquaticaspirations.item.fish.ResourceFishItem;
import net.dewteereeum.aquaticaspirations.menu.FishTankMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

import static java.lang.Math.sin;

public class FishTankBlockEntity extends BlockEntity implements MenuProvider {

    public final ItemStacksResourceHandler inventory = new ItemStacksResourceHandler(6) {
        @Override
        protected void onContentsChanged(int index, ItemStack previousContents) {
            super.onContentsChanged(index, previousContents);

            switch(index){
                case FISH_SLOT -> {
                    progress = 0;
                    progressTickSize = 5;
                    outputCache = null;
                }
                case 1, 2 ->{
                    maxProgress = 10000;
                    qualityModifier = 1.0f;
                }
            }
            FishTankBlockEntity.this.setChanged();
            if(!level.isClientSide()){
                level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
            }
        }

        @Override
        public boolean isValid(int index, ItemResource resource) {
            return switch (index){
                case FISH_SLOT -> resource.getItem() instanceof ResourceFishItem;
                case SUBSTRATE_SLOT -> resource.getItem() instanceof BlockItem;
                case 3, 4, 5 -> false;
                default -> super.isValid(index, resource);
            };

        }

        @Override
        protected int getCapacity(int index, ItemResource resource) {
            return switch(index){
                case 0, 1, 2 -> 1;
                default -> super.getCapacity(index, resource);
            };
        }
    };

    private class FishTankCacheBuilder{ //WIP: considering if worth it to cache at all

        private float getFishFactor(){
            return 1.0f;
        }

        private float getQualityFactor(){
            float accessoryMod = 1.0f;
            float substrateMod = 1.0f;

            if(FishTankBlockEntity.this.inventory.getResource(ACCESSORY_SLOT).getItem() instanceof FishTankAccessoryItem accessory){
                accessoryMod = accessory.getQualityModifier();
            }
            if(FishTankBlockEntity.this.inventory.getResource(SUBSTRATE_SLOT).getItem() instanceof BlockItem blockItem){
                if(blockItem.getBlock() instanceof SubstrateBlock substrateBlock){
                    substrateMod = substrateBlock.getQualityModifier();
                }
            }

            return accessoryMod * substrateMod;
        }

        private List<ItemStack> getOutputs(){
            var fish = inventory.getResource(FISH_SLOT).toStack();
            List<ItemStack> returnList = new ArrayList<>();

            Item item;
            int count;
            if(fish.getItem() instanceof ResourceFishItem fishItem){
                item = fishItem.getResource();
                count = fishItem.getDefaultSize().size();

                returnList.add(new ItemStack(item, count));
            }

            return returnList;

        }

        private void setMaxProgress(){

        }

        private void setTickSpeed(){

        }
        private void setOutputs(){

        }
        void build(){

        }

    }

    private FishTankCacheBuilder cacheBuilder = new FishTankCacheBuilder();
    private boolean validCache = false;
    private int maxProgress = 10000;
    private boolean holdsOutput = false;
    private ItemStack outputCache;
    private int tickPos = 0;
    private int progressTickSize = 5;
    private int defaultTickRate = 5;
    private float qualityModifier = 1.0f;

    private static final int FISH_SLOT = 0;
    private static final int SUBSTRATE_SLOT = 1;
    private static final int ACCESSORY_SLOT = 2;
    private static final int OUTPUT_SLOT1 = 3;
    private static final int OUTPUT_SLOT2 = 4;
    private static final int OUTPUT_SLOT3 = 5;

    private final ContainerData data;
    private int progress = 0;

    private float fishRenderRotation = 0.0f;


    private final FluidStacksResourceHandler FLUID_TANK = new FluidStacksResourceHandler(1, 1000){
        @Override
        protected void onContentsChanged(int index, FluidStack previousContents) {
            super.onContentsChanged(index, previousContents);
            if(!getLevel().isClientSide()) {
                getLevel().sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
            }
        }

        @Override
        public boolean isValid(int index, FluidResource resource) {
            return true;
        }
    };


    public FishTankBlockEntity(BlockPos worldPosition, BlockState blockState) {
        super(ModBlockEntities.FISH_TANK_BE.get(), worldPosition, blockState);
        this.data = new ContainerData() {
            @Override
            public int get(int dataId) {
                return switch(dataId){
                    case 0 -> FishTankBlockEntity.this.progress;
                    case 1 -> FishTankBlockEntity.this.maxProgress;
                    case 2 -> FishTankBlockEntity.this.tickPos;
                    case 3 -> FishTankBlockEntity.this.defaultTickRate;
                    default -> 0;
                };
            }

            @Override
            public void set(int dataId, int value) {
                switch (dataId){
                    case 0 -> FishTankBlockEntity.this.progress = value;
                    case 1 -> FishTankBlockEntity.this.maxProgress = value;
                    case 2 -> FishTankBlockEntity.this.tickPos = value;
                    case 3 -> FishTankBlockEntity.this.defaultTickRate = value;
                }
            }

            @Override
            public int getCount() { //Number of fields in data
                return 4;
            }
        };
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("fishtank.progress", progress);
        output.putInt("fishtank.max_progress", maxProgress);
        output.putInt("fishtank.tickPos", tickPos);

        output.putChild("inventory", inventory);

        FLUID_TANK.serialize(output);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        progress = input.getIntOr("fishtank.progress", 0);
        maxProgress = input.getIntOr("fishtank.max_progress", 10000);
        tickPos = input.getIntOr("fishtank.tickPos", 0);

        input.child("inventory").ifPresent(inventory::deserialize);

        FLUID_TANK.deserialize(input);
    }

    /* MENU */
    @Override
    public Component getDisplayName() {
        return Component.translatable("block.aquaticaspirations.fish_tank");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new FishTankMenu(containerId, inventory, this, this.inventory, this.data);
    }
    /* END OF MENU */

    public void drops(){
        SimpleContainer inv = new SimpleContainer(inventory.size());
        for(int i = 0; i < inventory.size(); i++){
            ItemAccess itemAccess = ItemAccess.forHandlerIndex(inventory, i);
            inv.setItem(i, new ItemStack(itemAccess.getResource().getItem(), itemAccess.getAmount()));
        }
        Containers.dropContents(this.level, this.worldPosition, inv);
    }

    public float getFishRenderRotation(){
        fishRenderRotation += 0.01f;
        if(fishRenderRotation >= 360) {
            fishRenderRotation = 0;
        }
        return (float) (3 * sin(fishRenderRotation));
    }


    public String debugInfo(){
        StringBuilder builder = new StringBuilder();
        builder.append("maxProgress = ");
        builder.append(this.getMaxProgress());
        builder.append("\n");
        builder.append("progressTickSize = ");
        builder.append(this.getProgressTickSize());
        builder.append("\n");
        builder.append("tickPos = ");
        builder.append(this.getTickPos());
        builder.append("\n");
        builder.append("outputCache = ");
        builder.append(this.outputCache);
        builder.append("\n");
        builder.append("qualityModifier = ");
        builder.append(getQualityModifier());
        if(inventory.getResource(SUBSTRATE_SLOT).getItem() instanceof SubstrateBlockItem substrateBlockItem) {
            builder.append("\n");
            builder.append("substrate factor = ");
            builder.append(substrateBlockItem.getQualityModifier());
        }

        return builder.toString();
    }
    /*FLUID HANDLING*/

    public FluidStacksResourceHandler getFluidTank(@Nullable Direction direction) {
        return FLUID_TANK;
    }
    public FluidStack getFluid(){
        return new FluidStack(FLUID_TANK.getResource(0).getFluid(), FLUID_TANK.getAmountAsInt(0));
    }

    public void setFluid(Fluid fluid){
        FLUID_TANK.set(0, FluidResource.of(new FluidStack(fluid, 1000)), 1000);
    }

    /* TICK LOGIC*/
    public void tick(Level level, BlockPos pos, BlockState state){
//        if(hasRecipe()){
//            ItemStack output = getRecipeOutput();
//            if(hasReceivableOutput(output)) {
//                increaseCraftingProgress();
//                setChanged(level, pos, state);
//
//                if (finishedCrafting()) {
//                    craftOutput(output);
//                    resetProgress();
//                }
//            }
//        } else {
//            resetProgress();
//        }

        getTickPos();
        //tank only works every 5 ticks, each tank has one of 5 tick positions, which spreads out the tank working ticks
        //fish traits affect progress per working tick
        if((level.getGameTime() + tickPos) % defaultTickRate == 0) {
            getMaxProgress();
            if (!inventory.getResource(FISH_SLOT).isEmpty()) {
                if (hasReceivableOutput(getOutputCache())) {
                    increaseCraftingProgress();
                    setChanged(level, pos, state);

                    if (finishedCrafting()) {
                        craftOutput(getOutputCache());
                        resetProgress();
                    }
                }
            } else resetProgress();
        }

    }

    private int getMaxProgress(){
        if(maxProgress >= 10000){
            maxProgress = (int)(100 / getQualityModifier());
        }
        return maxProgress;
    }

    private float getSubFactor(){
        if(inventory.getResource(SUBSTRATE_SLOT).getItem() instanceof SubstrateBlockItem substrateBlockItem){
            return substrateBlockItem.getQualityModifier();
        } else return 1.0f;
    }

    private float getAccFactor(){
        if(inventory.getResource(ACCESSORY_SLOT).getItem() instanceof FishTankAccessoryItem accessoryItem){
            return accessoryItem.getQualityModifier();
        } else return 1.0f;
    }
    private float getQualityModifier(){
        if(qualityModifier == 1){
            qualityModifier = getSubFactor() * getAccFactor();
        }
        return qualityModifier;
    }

    private int getTickPos(){
        if(tickPos == 0){
            tickPos = level.getRandom().nextIntBetweenInclusive(1, 5);
        }
        return tickPos;
    }

    private int getProgressTickSize(){
        if(inventory.getResource(FISH_SLOT).getItem() instanceof ResourceFishItem fishItem){
            return fishItem.getFishSpeed(this);
        } else return 2;
    }

    private ItemStack getOutputCache(){
        if(this.outputCache == null){
            var fishStack = inventory.getResource(FISH_SLOT).toStack();
            if(fishStack.getItem() instanceof ResourceFishItem fishItem){
                outputCache = new ItemStack(fishItem.getResource().asItem(),
                        fishStack.getComponents().getOrDefault(ModDataComponentTypes.FISH_SIZE, FishSizes.TINY).size());
            } else return ItemStack.EMPTY;
        }
        return outputCache;
    }

    private void craftOutput(ItemStack output) {

        try (Transaction transaction = Transaction.openRoot()){
            int slot = getReceivableOutputSlot(output);
            ItemAccess itemAccess = ItemAccess.forHandlerIndex(inventory, slot);
            inventory.set(slot, ItemResource.of(output), itemAccess.getAmount() + output.getCount());
            transaction.commit();
            }
    }

    private boolean hasRecipe() {
        return inventory.getResource(FISH_SLOT).toStack().is(ModItems.DIAMOND_FISH.get());
    }

    private ItemStack getRecipeOutput() {
        if(inventory.getResource(FISH_SLOT).toStack().is(ModItems.DIAMOND_FISH.get())){
            return new ItemStack(Items.DIAMOND, 1);
        }
        else return ItemStack.EMPTY;
    }

    private int getReceivableOutputSlot(ItemStack outputStack) {
        for (int i = OUTPUT_SLOT1; i <= OUTPUT_SLOT3; i++){
            if(i != OUTPUT_SLOT1) break; //TAKE THIS LINE OUT AFTER TESTING!!!!!!!
            var slotItem = inventory.getResource(i);
            var slotCount = inventory.getAmountAsInt(i);
            if(
                    slotItem.isEmpty() ||
                    slotItem.test(slotStack -> ItemStack.isSameItemSameComponents(slotStack, outputStack)) &&
                    slotCount + outputStack.count() <= slotItem.getMaxStackSize()
            ){
                return i;
            }
        }
        return -1;
    }

    private static boolean canCombine(ItemStack currentStack, ItemStack addedStack){
        return (currentStack.isEmpty() || (
                ItemStack.isSameItem(currentStack, addedStack) &&
                ItemStack.isSameItemSameComponents(currentStack, addedStack) &&
                currentStack.count() + addedStack.count() <= currentStack.getMaxStackSize()));
    }


    private boolean hasReceivableOutput(ItemStack outputStack) {
        return getReceivableOutputSlot(outputStack) > 0;
    }

    private void increaseCraftingProgress() {
        progress = progress + getProgressTickSize();
    }

    private boolean finishedCrafting() {
        return this.progress >= getMaxProgress();
    }

    private void resetProgress() {
        this.progress = 0;
    }

    /* END OF TICK LOGIC */


    /* SYNC */

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }
}
