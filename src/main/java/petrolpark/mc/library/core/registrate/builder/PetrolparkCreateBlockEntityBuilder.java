package petrolpark.mc.library.core.registrate.builder;

import com.simibubi.create.foundation.data.CreateBlockEntityBuilder;
import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.builders.BuilderCallback;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class PetrolparkCreateBlockEntityBuilder<T extends BlockEntity, P> extends CreateBlockEntityBuilder<T, P> implements IPetrolparkBlockEntityBuilder<T, P, PetrolparkCreateBlockEntityBuilder<T, P>> {

    public static <T extends BlockEntity, P> PetrolparkCreateBlockEntityBuilder<T, P> create(AbstractRegistrate<?> owner, P parent, String name, BuilderCallback callback, BlockEntityFactory<T> factory) {
        return new PetrolparkCreateBlockEntityBuilder<>(owner, parent, name, callback, factory);
    };

    protected PetrolparkCreateBlockEntityBuilder(AbstractRegistrate<?> owner, P parent, String name, BuilderCallback callback, BlockEntityFactory<T> factory) {
        super(owner, parent, name, callback, factory);
    };

    @Override
    public PetrolparkCreateBlockEntityBuilder<T, P> self() {
        return this;
    };

    @Override
    public BlockEntityType<T> getEntry() {
        return super.getEntry();
    };
    
};
