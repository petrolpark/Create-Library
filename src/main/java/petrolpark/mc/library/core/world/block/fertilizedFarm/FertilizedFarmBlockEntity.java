package petrolpark.mc.library.core.world.block.fertilizedFarm;

import org.jetbrains.annotations.ApiStatus;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.ItemStackHandler;
import petrolpark.mc.library.core.world.block.entity.BlockEntityBase;
import petrolpark.mc.library.shared.registry.SharedBlockEntityTypes;

@ApiStatus.Experimental
@EventBusSubscriber
public class FertilizedFarmBlockEntity extends BlockEntityBase {

    public final ItemStackHandler fertilizer = new ItemStackHandler(1) {

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        };

        // @Override
        // public ItemStack extractItem(int slot, int amount, boolean simulate) {
        //     return ItemStack.EMPTY;
        // };
    };

    public FertilizedFarmBlockEntity(BlockEntityType<FertilizedFarmBlockEntity> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
    };

    public ItemStackHandler getItemHandler(Direction face) {
        return fertilizer;
    };

    @SubscribeEvent
    public static final void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SharedBlockEntityTypes.SOIL.get(), FertilizedFarmBlockEntity::getItemHandler);
    };

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
    };

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
    };
    
};
