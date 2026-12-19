package petrolpark.mc.library.compat.jei.recipe;

import com.simibubi.create.compat.jei.ConversionRecipe;

import mezz.jei.api.ingredients.ITypedIngredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import petrolpark.mc.library.Petrolpark;
import petrolpark.mc.library.compat.create.RequiresCreate;
import petrolpark.mc.library.compat.create.core.data.recipe.AdvancedProcessingRecipeParams;

@RequiresCreate
public class GenericConversionRecipe extends ConversionRecipe {

    static int counter = 0;

    public final ITypedIngredient<?> input, output;

    public GenericConversionRecipe(ITypedIngredient<?> input, ITypedIngredient<?> output) {
        super(AdvancedProcessingRecipeParams.empty());
        this.input = input;
        this.output = output;
    };

    public static final RecipeHolder<ConversionRecipe> create(ExampleRecipe exampleRecipe) {
        return create(exampleRecipe.input(), exampleRecipe.output());  
    };

    public static final RecipeHolder<ConversionRecipe> create(ITypedIngredient<?> input, ITypedIngredient<?> output) {
        return new RecipeHolder<>(Petrolpark.asResource("conversion_" + counter), new GenericConversionRecipe(input, output));
    };
    
};
