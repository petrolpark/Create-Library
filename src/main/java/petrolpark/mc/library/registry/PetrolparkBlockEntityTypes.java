package petrolpark.mc.library.registry;

import static petrolpark.mc.library.Petrolpark.REGISTRATE;

import com.tterrag.registrate.util.entry.BlockEntityEntry;

import petrolpark.mc.library.core.world.block.waterColorTesting.WaterColorTestingBlockEntity;
import petrolpark.mc.library.core.world.block.waterColorTesting.WaterColorTestingRenderer;

public class PetrolparkBlockEntityTypes {

    public static final BlockEntityEntry<WaterColorTestingBlockEntity> WATER_COLOR_TESTING_BLOCK = REGISTRATE.blockEntity("water_color_testing_block", WaterColorTestingBlockEntity::new)
        .validBlock(PetrolparkBlocks.WATER_COLOR_TESTING_BLOCK)
        .renderer(() -> WaterColorTestingRenderer::new)
        .register();

    public static final void register() {};
};
