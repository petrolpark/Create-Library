package petrolpark.mc.library.compat.jei.category;

import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

import javax.annotation.ParametersAreNonnullByDefault;

import com.google.common.base.Suppliers;
import com.mojang.datafixers.util.Pair;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import petrolpark.mc.library.Petrolpark;
import petrolpark.mc.library.compat.jei.category.MobEffectConferenceCategory.MobEffectConferenceRecipe;
import petrolpark.mc.library.compat.jei.ingredient.MobEffectIngredientType;
import petrolpark.mc.library.util.Lang;

@ParametersAreNonnullByDefault
public class MobEffectConferenceCategory extends AbstractRecipeCategory<MobEffectConferenceRecipe> {

    public static final RecipeType<MobEffectConferenceRecipe> RECIPE_TYPE = RecipeType.create(Petrolpark.MOD_ID, "mob_effect_conference", MobEffectConferenceRecipe.class);
    public static final Supplier<ItemStack> ICON_STACK = Suppliers.memoize(() -> {
        final ItemStack stack = Items.POTION.getDefaultInstance();
        stack.set(DataComponents.POTION_CONTENTS, new PotionContents(Potions.LUCK));
        return stack;
    });

    public MobEffectConferenceCategory(IJeiHelpers helpers) {
        super(
            RECIPE_TYPE,
            Lang.translate("gui.jei.category.mobEffectConference"),
            helpers.getGuiHelper().createDrawableItemStack(ICON_STACK.get()),
            68,
            18
        );
    };

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, MobEffectConferenceRecipe recipe, IFocusGroup focuses) {
        final IRecipeSlotBuilder inputSlot = builder.addInputSlot(1, 1)
            .setStandardSlotBackground()
            .addTypedIngredients(recipe.ingredients());
        
        final IRecipeSlotBuilder outputSlot = builder.addOutputSlot(48, 0)
            .addIngredients(MobEffectIngredientType.TYPE, recipe.instances().stream().map(Pair::getFirst).toList())
            .setCustomRenderer(MobEffectIngredientType.TYPE, MobEffectIngredientType.FULL_SIZE_RENDERER)
            .addRichTooltipCallback((view, tooltip) -> {
                for (int i = 0; i < recipe.instances().size(); i++) {
                    final int j = i;
                    if (view.getDisplayedIngredient().filter(ingredient -> ingredient.getIngredient() == recipe.instances().get(j).getFirst()).isPresent()) { // Instance comparison allows us to find where we are in the list
                        final float chance = recipe.instances().get(j).getSecond();
                        if (chance < 1f)
                            tooltip.add(Lang.generic("chance", chance < 0.01f ? "<1" : Lang.INT_DF.format(chance * 100)).withStyle(ChatFormatting.GOLD));
                        return;
                    };
                };
            });

        builder.createFocusLink(inputSlot, outputSlot);
    };

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, MobEffectConferenceRecipe recipe, IFocusGroup focuses) {
        builder.addRecipeArrowWidget().setPosition(22, 1);
    };
    
    public record MobEffectConferenceRecipe(List<ITypedIngredient<?>> ingredients, List<Pair<MobEffectInstance, Float>> instances) {

        public MobEffectConferenceRecipe(ITypedIngredient<?> ingredient, MobEffectInstance instance, float chance) {
            this(Collections.singletonList(ingredient), Collections.singletonList(Pair.of(instance, chance)));
        };

        @FunctionalInterface
        public interface Factory {

            public MobEffectConferenceRecipe create(MobEffectInstance instance, float chance);
        };
    };
};
