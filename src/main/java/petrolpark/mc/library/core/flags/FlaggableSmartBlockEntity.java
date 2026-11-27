package petrolpark.mc.library.core.flags;

import java.util.Collections;
import java.util.List;

import javax.annotation.Nonnull;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import petrolpark.mc.library.compat.create.RequiresCreate;
import petrolpark.mc.library.compat.create.core.world.block.entity.behaviour.FlagPoleBehaviour;
import petrolpark.mc.library.registry.PetrolparkDataComponentTypes;

@RequiresCreate
public class FlaggableSmartBlockEntity extends SmartBlockEntity {

    protected final FlagPoleBehaviour flagPole = new FlagPoleBehaviour(this);

    public FlaggableSmartBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    };

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        behaviours.add(flagPole);
    };

    @Override
    protected void collectImplicitComponents(@Nonnull DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(PetrolparkDataComponentTypes.ORPHAN_FLAGS, flagPole.streamOrphanExtrinsicFlags().toList());
    };

    @Override
    protected void applyImplicitComponents(@Nonnull DataComponentInput componentInput) {
        super.applyImplicitComponents(componentInput);
        flagPole.clearFlags();
        flagPole.flagAll(componentInput.<List<Holder<Flag>>>getOrDefault(PetrolparkDataComponentTypes.ORPHAN_FLAGS, Collections.emptyList()).stream());
    };
    
};
