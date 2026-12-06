package petrolpark.mc.library.registry;

import static petrolpark.mc.library.Petrolpark.REGISTRATE;

import com.tterrag.registrate.util.entry.BlockEntry;

import net.minecraft.world.level.block.Blocks;
import petrolpark.mc.library.core.client.debug.TestWaterColorCommand;
import petrolpark.mc.library.core.world.block.waterColorTesting.WaterColorTestingBlock;
import petrolpark.mc.library.core.world.block.waterColorTesting.WaterColorTestingRenderer;

public class PetrolparkBlocks {

    public static final BlockEntry<WaterColorTestingBlock> WATER_COLOR_TESTING_BLOCK = REGISTRATE.block("water_color_testing_block", WaterColorTestingBlock::new)
        .initialProperties(() -> Blocks.GLASS)
        .properties(p -> p.noOcclusion())
        .blockstate((c, p) -> p.simpleBlock(c.get(), p.models().getBuilder(c.getName())
            .texture("particle", WaterColorTestingRenderer.WATER_STILL)
        )).item()
        .model((c, p) -> p.generated(c, WaterColorTestingRenderer.WATER_STILL))
        .color(() -> () -> (stack, tintIndex) -> TestWaterColorCommand.color)
        .build()
        .register();

    public static final void register() {};
};
