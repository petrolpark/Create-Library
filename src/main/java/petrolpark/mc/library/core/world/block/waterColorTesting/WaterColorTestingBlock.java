package petrolpark.mc.library.core.world.block.waterColorTesting;

import javax.annotation.Nonnull;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import petrolpark.mc.library.registry.PetrolparkBlockEntityTypes;

public class WaterColorTestingBlock extends Block implements EntityBlock {

    public WaterColorTestingBlock(Properties properties) {
        super(properties);
    };

    @Override
    public BlockEntity newBlockEntity(@Nonnull BlockPos pos, @Nonnull BlockState state) {
        return PetrolparkBlockEntityTypes.WATER_COLOR_TESTING_BLOCK.create(pos, state);
    };

    @Override
    protected RenderShape getRenderShape(@Nonnull BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    };
};
