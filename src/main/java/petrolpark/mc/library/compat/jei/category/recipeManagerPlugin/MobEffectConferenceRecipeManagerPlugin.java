package petrolpark.mc.library.compat.jei.category.recipeManagerPlugin;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.annotation.ParametersAreNonnullByDefault;

import com.mojang.datafixers.util.Pair;

import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.advanced.ISimpleRecipeManagerPlugin;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentHolder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.SuspiciousStewEffects;
import petrolpark.mc.library.compat.jei.category.MobEffectConferenceCategory.MobEffectConferenceRecipe;

@ParametersAreNonnullByDefault
public class MobEffectConferenceRecipeManagerPlugin implements ISimpleRecipeManagerPlugin<MobEffectConferenceRecipe> {

    protected final Map<Holder<MobEffect>, MobEffectConferenceRecipe> allRecipes;

    public MobEffectConferenceRecipeManagerPlugin(IJeiHelpers helpers, IIngredientType<?> ... effectConferringIngredientTypes) {
        allRecipes = Stream.of(effectConferringIngredientTypes)
            .map(helpers.getIngredientManager()::getAllTypedIngredients)
            .flatMap(Collection::stream)
            .map(this::createRecipes)
            .flatMap(List::stream)
            .collect(Collectors.toMap(
                recipe -> recipe.instances().getFirst().getFirst().getEffect(),
                Function.identity(),
                (r1, r2) -> new MobEffectConferenceRecipe(Stream.concat(r1.ingredients().stream(), r2.ingredients().stream()).toList(), Stream.concat(r1.instances().stream(), r2.instances().stream()).toList())
            ));
    };

    @Override
    public boolean isHandledInput(ITypedIngredient<?> input) {
        return input.getIngredient() instanceof DataComponentHolder;
    };

    @Override
    public boolean isHandledOutput(ITypedIngredient<?> output) {
        return false;
    };

    @Override
    public List<MobEffectConferenceRecipe> getRecipesForInput(ITypedIngredient<?> input) {
        return getOrCreateRecipes(input, (instance, chance) -> {
            final MobEffectConferenceRecipe recipe = allRecipes.get(instance.getEffect());
            return recipe != null && recipe.instances().contains(Pair.of(instance, chance)) ? recipe : new MobEffectConferenceRecipe(input, instance, chance);
        });
    };

    @Override
    public List<MobEffectConferenceRecipe> getRecipesForOutput(ITypedIngredient<?> output) {
        return Collections.emptyList();
    };

    public List<MobEffectConferenceRecipe> createRecipes(ITypedIngredient<?> input) {
        return getOrCreateRecipes(input, (instance, chance) -> new MobEffectConferenceRecipe(input, instance, chance));
    };

    public List<MobEffectConferenceRecipe> getOrCreateRecipes(ITypedIngredient<?> input, MobEffectConferenceRecipe.Factory factory) {
        final List<MobEffectConferenceRecipe> recipes = new ArrayList<>();
        if (input.getIngredient() instanceof DataComponentHolder componentHolder) {

            final FoodProperties food = componentHolder.get(DataComponents.FOOD);
            if (food != null)
                food.effects().forEach(effect -> recipes.add(factory.create(effect.effect(), effect.probability())));

            final PotionContents potionContents = componentHolder.get(DataComponents.POTION_CONTENTS);
            if (potionContents != null)
                potionContents.getAllEffects().forEach(effect -> recipes.add(factory.create(effect, 1f)));
            
            final SuspiciousStewEffects susStew = componentHolder.get(DataComponents.SUSPICIOUS_STEW_EFFECTS);
            if (susStew != null)
                susStew.effects().forEach(entry -> recipes.add(factory.create(entry.createEffectInstance(), 1f)));

            final Integer ominousBottleAmplifier = componentHolder.get(DataComponents.OMINOUS_BOTTLE_AMPLIFIER);
            if (ominousBottleAmplifier != null)
                recipes.add(factory.create(new MobEffectInstance(MobEffects.BAD_OMEN, ominousBottleAmplifier), 1f));
        };

        return recipes;
    };

    @Override
    public List<MobEffectConferenceRecipe> getAllRecipes() {
        return allRecipes.values().stream().toList();
    };
    
};
