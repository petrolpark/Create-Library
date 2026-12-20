package petrolpark.mc.library.compat.jei.category;

import java.util.Optional;
import java.util.stream.Stream;

import javax.annotation.ParametersAreNonnullByDefault;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeSerializer;
import petrolpark.mc.library.Petrolpark;
import petrolpark.mc.library.core.world.item.decay.DecayTime;
import petrolpark.mc.library.core.world.item.decay.IApplyDecayRecipe;
import petrolpark.mc.library.core.world.item.decay.product.IDecayProduct;
import petrolpark.mc.library.registry.PetrolparkDataComponentTypes;
import petrolpark.mc.library.shared.world.item.crafting.ageing.AgeingRecipe;
import petrolpark.mc.library.shared.world.item.crafting.drying.DryingRecipe;

@ParametersAreNonnullByDefault
public class DecayCategory<R extends IApplyDecayRecipe> extends AbstractRecipeCategory<RecipeHolder<R>> {

    public static final RecipeType<RecipeHolder<AgeingRecipe>> AGEING_RECIPE_TYPE = RecipeType.createRecipeHolderType(Petrolpark.asResource("ageing"));
    public static final RecipeType<RecipeHolder<ExampleDecayRecipe>> DECAY_RECIPE_TYPE = RecipeType.createRecipeHolderType(Petrolpark.asResource("decay"));
    public static final RecipeType<RecipeHolder<DryingRecipe>> DRYING_RECIPE_TYPE = RecipeType.createRecipeHolderType(Petrolpark.asResource("drying"));

    public DecayCategory(RecipeType<RecipeHolder<R>> recipeType, Component title, IDrawable icon) {
        super(
            recipeType,
            title, icon,
            68, 18
        );
    };

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<R> recipeHolder, IFocusGroup focuses) {
        final IRecipeSlotBuilder inputSlot = builder.addInputSlot(1, 1)
            .setStandardSlotBackground()
            .addIngredients(recipeHolder.value().ingredient());
        final IRecipeSlotBuilder outputSlot = builder.addOutputSlot(47, 1)
            .setOutputSlotBackground()
            .addItemStacks(Stream.of(recipeHolder.value().ingredient().getItems()).map(recipeHolder.value().decayProduct()::get).toList());
        builder.createFocusLink(inputSlot, outputSlot);
    };

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<R> recipe, IFocusGroup focuses) {
        builder.addAnimatedRecipeArrowWidget((int)(recipe.value().decayTime().lifetime()))
            .setPosition(22, 1)
            .setTooltip(recipe.value().decayTime().getFormatted());
    };

    static int counter = 0;

    public static final Optional<RecipeHolder<ExampleDecayRecipe>> createRecipe(ItemStack stack) {
        final IDecayProduct product = stack.get(PetrolparkDataComponentTypes.DECAY_PRODUCT);
        if (product == null) return Optional.empty();
        final DecayTime time = stack.get(PetrolparkDataComponentTypes.DECAY_TIME);
        return time == null ? Optional.empty() : Optional.of(new RecipeHolder<>(
            ResourceLocation.fromNamespaceAndPath(stack.getItem().getCreatorModId(stack), "decay_" + counter++),
            new ExampleDecayRecipe(Ingredient.of(stack), product, time)
        ));
    };

    public record ExampleDecayRecipe(Ingredient ingredient, IDecayProduct decayProduct, DecayTime decayTime) implements IApplyDecayRecipe {

        @Override
        public RecipeSerializer<?> getSerializer() {
            return null;
        };

        @Override
        public net.minecraft.world.item.crafting.RecipeType<?> getType() {
            return null;
        };


    };
    
};
