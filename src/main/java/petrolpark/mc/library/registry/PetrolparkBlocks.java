package petrolpark.mc.library.registry;

import static petrolpark.mc.library.Petrolpark.REGISTRATE;

import com.tterrag.registrate.util.entry.BlockEntry;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import petrolpark.mc.library.core.client.debug.WaterColorCommand;

public class PetrolparkBlocks {

    public static final BlockEntry<Block> WATER_COLOR_TESTING_BLOCK = REGISTRATE.block("water_color_testing_block", Block::new)
        .initialProperties(() -> Blocks.GLASS)
        .properties(p -> p.noOcclusion())
        .blockstate((c, p) -> p.simpleBlock(c.get(), p.models().getBuilder(c.getName())
            .texture("all", p.mcLoc("block/water_still"))
            .texture("particle", p.mcLoc("block/water_still"))
            .renderType("translucent")
            .element()
                .allFaces((direction, face) -> face.texture("#all").cullface(direction).tintindex(0))
                .end()
        )).color(() -> () -> (state, level, pos, tintIndex) -> WaterColorCommand.color)
        .item()
        .color(() -> () -> (stack, tintIndex) -> WaterColorCommand.color)
        .build()
        .register();

    public static final void register() {};
};
