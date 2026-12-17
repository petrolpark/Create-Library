package petrolpark.mc.library.core.world.block.fertilizedFarm;

import java.util.function.Supplier;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;

import org.jetbrains.annotations.ApiStatus;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import petrolpark.mc.library.shared.registry.SharedBlockEntityTypes;

@ApiStatus.Experimental
@ParametersAreNonnullByDefault
public class FertilizedFarmBlock<B extends FarmBlock> extends FarmBlock implements EntityBlock {

    private final Supplier<B> wrappedBlock;

    public FertilizedFarmBlock(Supplier<B> wrappedBlock, BlockBehaviour.Properties properties) {
        super(properties);
        this.wrappedBlock = wrappedBlock;
    };

    public B getWrappedBlock() {
        return wrappedBlock.get();
    };

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        for (Property<?> property : getWrappedBlock().getStateDefinition().getProperties())
            builder.add(property);
    };

    @Override
    protected BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
        //return getWrappedBlock().updateShape(state, facing, facingState, level, currentPos, facingPos);
        return state;
    };

    @Override
    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@Nonnull Level level, @Nonnull BlockState state, @Nonnull BlockEntityType<T> blockEntityType) {
        return null;
    };

    @Override
    @Nullable
    public BlockEntity newBlockEntity(@Nonnull BlockPos pos, @Nonnull BlockState state) {
        return new FertilizedFarmBlockEntity(SharedBlockEntityTypes.SOIL.get(), pos, state);
    };
    
};
