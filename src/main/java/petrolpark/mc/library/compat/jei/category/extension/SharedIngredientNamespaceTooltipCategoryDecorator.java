package petrolpark.mc.library.compat.jei.category.extension;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;

import com.mojang.datafixers.util.Either;

import mezz.jei.api.constants.ModIds;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.ingredients.IIngredientTypeWithSubtypes;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.category.extensions.IRecipeCategoryDecorator;
import mezz.jei.api.runtime.IJeiKeyMapping;
import mezz.jei.common.gui.JeiTooltip;
import mezz.jei.library.config.ModIdFormatConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import petrolpark.mc.library.Petrolpark;
import petrolpark.mc.library.compat.Mods;
import petrolpark.mc.library.shared.ISharedFeature;
import petrolpark.mc.library.util.Lang;

@ParametersAreNonnullByDefault
public class SharedIngredientNamespaceTooltipCategoryDecorator<T> implements IRecipeCategoryDecorator<T> {

    protected final IJeiHelpers helpers;

    public SharedIngredientNamespaceTooltipCategoryDecorator(IJeiHelpers helpers) {
        this.helpers = helpers;
    };

    @Override
    public void decorateTooltips(ITooltipBuilder tooltip, T recipe, IRecipeCategory<T> recipeCategory, IRecipeSlotsView recipeSlotsView, double mouseX, double mouseY) {
        final int index = tooltip.getLines().indexOf(Either.left(helpers.getModIdHelper().getFormattedModNameComponentForModId(Petrolpark.MOD_ID)));
        if (index == -1) return; // Mod ID not being drawn
        
        final IngredientHolder ingredientHolder = new IngredientHolder();
        if (tooltip instanceof JeiTooltip jeiTooltip) jeiTooltip.copyTo(ingredientHolder);
        final ITypedIngredient<?> typedIngredient = ingredientHolder.ingredient;
        if (typedIngredient == null) return;

        getSharedFeature(typedIngredient).ifPresent(feature -> {
            final Component format = ModIdFormatConfig.detectModNameTooltipFormatting(Collections.singletonList(helpers.getModIdHelper().getFormattedModNameComponentForModId(ModIds.MINECRAFT_NAME)));
            tooltip.getLines().set(index, Either.left(ModIdFormatConfig.replaceModNameFormatCode(format, Lang.shortList(feature.getSharedFeatureFlag().streamUsers()
                .map(Mods::getId)
                .map(helpers.getModIdHelper()::getModNameForModId)
                .toArray(String[]::new)
            ))));
        });
    };

    public <I> Optional<ISharedFeature> getSharedFeature(ITypedIngredient<I> typedIngredient) {
        if (typedIngredient.getIngredient() instanceof ISharedFeature sharedFeature)
            return Optional.of(sharedFeature);
        else if (
            typedIngredient.getType() instanceof IIngredientTypeWithSubtypes<?, I> subtypeType &&
            subtypeType.getBase(typedIngredient.getIngredient()) instanceof ISharedFeature sharedFeature
        )
            return Optional.of(sharedFeature);
        else
            return Optional.empty();
    };

    static class IngredientHolder implements ITooltipBuilder {

        public @Nullable ITypedIngredient<?> ingredient = null;

        @Override
        public void add(FormattedText component) {};

        @Override
        public void addAll(Collection<? extends FormattedText> components) {};

        @Override
        public void add(TooltipComponent component) {};

        @Override
        public void addKeyUsageComponent(String translationKey, IJeiKeyMapping keyMapping) {};

        @Override
        public void setIngredient(ITypedIngredient<?> typedIngredient) {
            ingredient = typedIngredient;
        };

        @Override
        public void clearIngredient() {
            ingredient = null;
        };

        @Override
        public List<Either<FormattedText, TooltipComponent>> getLines() {
            return Collections.emptyList();
        };

        @Override
        public List<Component> toLegacyToComponents() {
            return Collections.emptyList();
        };

        @Override
        public void removeAll(List<Component> components) {};

    }
};
