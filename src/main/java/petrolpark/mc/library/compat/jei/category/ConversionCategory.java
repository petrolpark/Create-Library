package petrolpark.mc.library.compat.jei.category;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.network.chat.Component;
import petrolpark.mc.library.Petrolpark;
import petrolpark.mc.library.compat.jei.recipe.ExampleRecipe;

@ParametersAreNonnullByDefault
public class ConversionCategory extends AbstractRecipeCategory<ExampleRecipe> {

    public static final RecipeType<ExampleRecipe>
    
    GOLD_CONVERSION_RECIPE_TYPE = createRecipeType("gold_conversion"),
    MYSTERIOUS_CONVERSION_RECIPE_TYPE = createRecipeType("mysterious_conversion");

    public static final List<ExampleRecipe> RECIPES = new ArrayList<>();

    public ConversionCategory(RecipeType<ExampleRecipe> recipeType, Component title, IDrawable icon, IJeiHelpers helpers) {
        super(
            MYSTERIOUS_CONVERSION_RECIPE_TYPE,
            title,
            icon,
            68,
            18
        );
    };

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, ExampleRecipe recipe, IFocusGroup focuses) {
        builder.addInputSlot(1, 1)
            .setStandardSlotBackground()
            .addTypedIngredient(recipe.input());
        builder.addOutputSlot(47, 1)
            .setOutputSlotBackground()
            .addTypedIngredient(recipe.output());
    };

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, ExampleRecipe recipe, IFocusGroup focuses) {
        builder.addRecipeArrowWidget().setPosition(22, 1);
    };
  
    private static final RecipeType<ExampleRecipe> createRecipeType(String name) {
        return RecipeType.create(Petrolpark.MOD_ID, name, ExampleRecipe.class);
    };
};