package petrolpark.mc.library.compat.jei.category;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import javax.annotation.ParametersAreNonnullByDefault;

import com.google.common.base.Suppliers;
import com.mojang.datafixers.util.Pair;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.IFocus;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.neoforged.neoforge.common.util.AttributeUtil;
import petrolpark.mc.library.Petrolpark;
import petrolpark.mc.library.compat.jei.ingredient.MobEffectIngredientType;
import petrolpark.mc.library.util.Lang;

@ParametersAreNonnullByDefault
public class MobEffectInformationCategory extends AbstractRecipeCategory<Holder<MobEffect>> {

    @SuppressWarnings("unchecked")
    public static final RecipeType<Holder<MobEffect>> RECIPE_TYPE = RecipeType.create(Petrolpark.MOD_ID, "mob_effect", (Class<Holder<MobEffect>>)(Class<?>)Holder.class);
    public static final Supplier<ItemStack> ICON_STACK = Suppliers.memoize(() -> {
        final ItemStack stack = Items.POTION.getDefaultInstance();
        stack.set(DataComponents.POTION_CONTENTS, new PotionContents(Potions.REGENERATION));
        return stack;
    });

    public MobEffectInformationCategory(IJeiHelpers helpers) {
        super(
            RECIPE_TYPE,
            Lang.translate("gui.jei.category.mobEffectInformation"),
            helpers.getGuiHelper().createDrawableItemStack(ICON_STACK.get()),
            170,
            80
        );
    };

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, Holder<MobEffect> recipe, IFocusGroup focuses) {
        builder.addInputSlot(76, 0)
            .addIngredient(MobEffectIngredientType.TYPE, getInstance(recipe, focuses))
            .setCustomRenderer(MobEffectIngredientType.TYPE, MobEffectIngredientType.FULL_SIZE_RENDERER);
    };

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, Holder<MobEffect> recipe, IFocusGroup focuses) {
        final MobEffectInstance instance = getInstance(recipe, focuses);
        final List<FormattedText> lines = new ArrayList<>();

        final List<Pair<Holder<Attribute>, AttributeModifier>> attributeModifiers = new ArrayList<>();
        instance.getEffect().value().createModifiers(instance.getAmplifier(), (attribute, modifier) -> attributeModifiers.add(Pair.of(attribute, modifier)));
        AttributeUtil.addPotionTooltip(attributeModifiers, lines::add);

        final String descriptionKey = instance.getDescriptionId() + ".description";
        if (I18n.exists(descriptionKey))
            lines.add(Component.translatable(descriptionKey));

        builder.addScrollBoxWidget(getWidth(), getHeight() - 23, 0, 23)
            .setContents(lines);
    };

    public MobEffectInstance getInstance(Holder<MobEffect> recipe, IFocusGroup foci) {
        return foci.getFocuses(MobEffectIngredientType.TYPE).findAny()
            .map(IFocus::getTypedValue)
            .map(ITypedIngredient::getIngredient)
            .orElse(new MobEffectInstance(recipe));
    };
    
};
