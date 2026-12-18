package petrolpark.mc.library.core.flags;

import com.simibubi.create.foundation.block.IBE;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import petrolpark.mc.library.compat.create.RequiresCreate;
import petrolpark.mc.library.compat.create.shared.registry.SharedCreateBlockEntityTypes;

@RequiresCreate
public class SimpleFlaggableBlock extends Block implements IBE<FlaggableSmartBlockEntity> {

    public SimpleFlaggableBlock(BlockBehaviour.Properties properties) {
        super(properties);
    };

    @Override
    public <S extends BlockEntity> BlockEntityTicker<S> getTicker(Level p_153212_, BlockState p_153213_, BlockEntityType<S> p_153214_) {
        return null;
    };

    @Override
    public Class<FlaggableSmartBlockEntity> getBlockEntityClass() {
        return FlaggableSmartBlockEntity.class;
    };

    @Override
    public BlockEntityType<? extends FlaggableSmartBlockEntity> getBlockEntityType() {
        return SharedCreateBlockEntityTypes.FLAGGABLE.get();
    };
    
};
