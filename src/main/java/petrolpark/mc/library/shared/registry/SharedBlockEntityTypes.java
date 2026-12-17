package petrolpark.mc.library.shared.registry;

import static petrolpark.mc.library.Petrolpark.REGISTRATE;

import com.tterrag.registrate.util.entry.BlockEntityEntry;

import petrolpark.mc.library.core.flags.FlaggableSmartBlockEntity;
import petrolpark.mc.library.core.scratch.world.block.ProgrammingBlockEntity;
import petrolpark.mc.library.core.world.block.fertilizedFarm.FertilizedFarmBlockEntity;
import petrolpark.mc.library.shared.SharedFeatureFlag;
import petrolpark.mc.library.shared.world.item.crafting.drying.rack.DryingRackBlockEntity;
import petrolpark.mc.library.shared.world.item.crafting.drying.rack.DryingRackBlockEntityRenderer;

public class SharedBlockEntityTypes {

    public static final BlockEntityEntry<DryingRackBlockEntity> DRYING_RACK = REGISTRATE.sharedBlockEntity(SharedFeatureFlag.DRYING_RACK, "drying_rack", DryingRackBlockEntity::new)
        .registerItemCapability(DryingRackBlockEntity::getItemHandler)
        .validBlock(SharedBlocks.DRYING_RACK)
        .renderer(() -> DryingRackBlockEntityRenderer::new)
        .register();

    public static final BlockEntityEntry<FlaggableSmartBlockEntity> FLAGGABLE = REGISTRATE.blockEntity("flaggable", FlaggableSmartBlockEntity::new)
        .register();

    public static final BlockEntityEntry<FertilizedFarmBlockEntity> SOIL = REGISTRATE.blockEntity("soil", FertilizedFarmBlockEntity::new)
        .register();
  
    public static final BlockEntityEntry<ProgrammingBlockEntity> PROGRAMMING_BLOCK = REGISTRATE.sharedBlockEntity(SharedFeatureFlag.PROGRAMMING_BLOCK, "programming_block", ProgrammingBlockEntity::new)
        .validBlock(SharedBlocks.PROGRAMMING_BLOCK)
        .register();
    
    public static final void register() {};
};
