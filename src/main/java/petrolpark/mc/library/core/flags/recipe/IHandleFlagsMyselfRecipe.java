package petrolpark.mc.library.core.flags.recipe;

import javax.annotation.ParametersAreNonnullByDefault;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.crafting.RecipeInput;
import petrolpark.mc.library.core.flags.IFlagPole;

/**
 * Implement if the recipe {@link IFlagPole#perpetuate propagates} Flags itself
 * TODO javadoc
 */
@ParametersAreNonnullByDefault
public interface IHandleFlagsMyselfRecipe<I extends RecipeInput> {
    
    public default boolean areFlagsHandled(I input, HolderLookup.Provider registries) {
        return true;
    };
};
