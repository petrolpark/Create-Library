package petrolpark.mc.library.compat.jei.category.extension;

import java.util.Collections;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.ICraftingGridHelper;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.extensions.vanilla.crafting.ICraftingCategoryExtension;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import petrolpark.mc.library.compat.jei.PetrolparkJEI;
import petrolpark.mc.library.core.world.item.crafting.BookRequiredCraftingRecipe;
import petrolpark.mc.library.registry.PetrolparkRecipeTypes;

@ParametersAreNonnullByDefault
public class BookRequiredCraftingCategoryExtension implements ICraftingCategoryExtension<BookRequiredCraftingRecipe> {

    protected final IJeiHelpers helpers;
    
    public BookRequiredCraftingCategoryExtension(IJeiHelpers helpers) {
        this.helpers = helpers;
    };

    @Override
    public void setRecipe(RecipeHolder<BookRequiredCraftingRecipe> recipeHolder, IRecipeLayoutBuilder builder, ICraftingGridHelper craftingGridHelper, IFocusGroup focuses) {
        ICraftingCategoryExtension.super.setRecipe(recipeHolder, builder, craftingGridHelper, focuses);
        PetrolparkJEI.addOptionalRecipeBookSlot(RecipeTypes.CRAFTING, builder, recipeHolder, 61, 3, helpers.getGuiHelper().getSlotDrawable()); //TODO check position
    };

    public static final List<RecipeHolder<CraftingRecipe>> getAllRecipes() {
        final Minecraft mc = Minecraft.getInstance();
        final ClientLevel level = mc.level;
        if (level == null) return Collections.emptyList();
        return level.getRecipeManager().getAllRecipesFor(PetrolparkRecipeTypes.CRAFTING_BOOK_REQUIRED.get()).stream()
            .map(rh -> new RecipeHolder<CraftingRecipe>(rh.id(), rh.value()))
            .toList();
    };
};
