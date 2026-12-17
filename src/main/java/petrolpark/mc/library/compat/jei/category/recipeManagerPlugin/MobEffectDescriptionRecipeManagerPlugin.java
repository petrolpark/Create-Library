package petrolpark.mc.library.compat.jei.category.recipeManagerPlugin;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import javax.annotation.ParametersAreNonnullByDefault;

import org.apache.commons.lang3.mutable.MutableBoolean;

import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.advanced.ISimpleRecipeManagerPlugin;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import petrolpark.mc.library.compat.jei.ingredient.MobEffectIngredientType;

@ParametersAreNonnullByDefault
public class MobEffectDescriptionRecipeManagerPlugin implements ISimpleRecipeManagerPlugin<Holder<MobEffect>> {

    protected final Set<Holder<MobEffect>> describedMobEffects;

    public MobEffectDescriptionRecipeManagerPlugin(IJeiHelpers helpers) {
        describedMobEffects = helpers.getIngredientManager().getAllIngredients(MobEffectIngredientType.TYPE).stream()
            .filter(instance -> {
                if (I18n.exists(instance.getDescriptionId() + ".description")) return true;
                final MutableBoolean modifiesAttributes = new MutableBoolean(false);
                instance.getEffect().value().createModifiers(instance.getAmplifier(), (attribute, modifier) -> modifiesAttributes.setTrue());
                return modifiesAttributes.getValue();
            }).map(MobEffectInstance::getEffect)
            .collect(Collectors.toSet());
    };

    @Override
    public boolean isHandledInput(ITypedIngredient<?> input) {
        return input.cast(MobEffectIngredientType.TYPE) != null;
    };

    @Override
    public boolean isHandledOutput(ITypedIngredient<?> output) {
        return isHandledInput(output);
    };

    @Override
    public List<Holder<MobEffect>> getRecipesForInput(ITypedIngredient<?> input) {
        return Optional.ofNullable(input.getCastIngredient(MobEffectIngredientType.TYPE))
            .map(MobEffectInstance::getEffect)
            .filter(describedMobEffects::contains)
            .stream()
            .toList();
    };

    @Override
    public List<Holder<MobEffect>> getRecipesForOutput(ITypedIngredient<?> output) {
        return getRecipesForInput(output);
    };

    @Override
    public List<Holder<MobEffect>> getAllRecipes() {
        return describedMobEffects.stream().toList();
    };
    
};
