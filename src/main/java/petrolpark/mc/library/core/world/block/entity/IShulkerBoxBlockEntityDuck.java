package petrolpark.mc.library.core.world.block.entity;

import java.util.stream.Stream;

import net.minecraft.core.Holder;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import petrolpark.mc.library.core.flags.Flag;
import petrolpark.mc.library.core.flags.GenericFlagPole;

public interface IShulkerBoxBlockEntityDuck {
    
    public GenericFlagPole<ShulkerBoxBlockEntity> getFlagPole();

    public void flagAll(Stream<Holder<Flag>> flags);
};
