package petrolpark.mc.library.compat.jei.recipe;

import mezz.jei.api.ingredients.ITypedIngredient;

public record ExampleRecipe(ITypedIngredient<?> input, ITypedIngredient<?> output) {
};

