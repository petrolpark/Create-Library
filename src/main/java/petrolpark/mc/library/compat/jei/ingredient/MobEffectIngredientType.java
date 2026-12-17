package petrolpark.mc.library.compat.jei.ingredient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import javax.annotation.ParametersAreNonnullByDefault;

import org.jetbrains.annotations.Nullable;

import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.ingredients.IIngredientRenderer;
import mezz.jei.api.ingredients.IIngredientTypeWithSubtypes;
import mezz.jei.api.ingredients.subtypes.UidContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.alchemy.PotionContents;

@ParametersAreNonnullByDefault
public class MobEffectIngredientType implements IIngredientTypeWithSubtypes<MobEffect, MobEffectInstance> {

    public static final MobEffectIngredientType TYPE = new MobEffectIngredientType();
    public static final MobEffectIngredientType.Helper HELPER = new MobEffectIngredientType.Helper();
    public static final MobEffectIngredientType.Renderer RENDERER = new MobEffectIngredientType.Renderer();
    public static final MobEffectIngredientType.FullSizeRenderer FULL_SIZE_RENDERER = new MobEffectIngredientType.FullSizeRenderer();

    @Override
    public Class<MobEffectInstance> getIngredientClass() {
        return MobEffectInstance.class;
    };

    @Override
    public Class<MobEffect> getIngredientBaseClass() {
        return MobEffect.class;
    };

    @Override
    public MobEffect getBase(MobEffectInstance ingredient) {
        return ingredient.getEffect().value();
    };

    public static class Helper implements IIngredientHelper<MobEffectInstance> {

        @Override
        public IIngredientTypeWithSubtypes<MobEffect, MobEffectInstance> getIngredientType() {
            return TYPE;
        };

        @Override
        public String getDisplayName(MobEffectInstance ingredient) {
            return getName(ingredient).getString();
        };

        public Component getName(MobEffectInstance ingredient) {
            MutableComponent name = Component.translatable(ingredient.getDescriptionId());
            if (ingredient.getAmplifier() > 0)
                name = Component.translatable("potion.withAmplifier", name, Component.translatable("potion.potency." + ingredient.getAmplifier()));
            return name;
        };

        @Override
        public String getUniqueId(MobEffectInstance ingredient, UidContext context) {
            return getResourceLocation(ingredient).toString() + "_amplifier_" + ingredient.getAmplifier();
        };

        @Override
        public Object getUid(MobEffectInstance ingredient, UidContext context) {
            return List.of(ingredient.getEffect(), ingredient.getAmplifier());
        };

        @Override
        public Holder<MobEffect> getGroupingUid(MobEffectInstance ingredient) {
            return ingredient.getEffect();
        };

        @Override
        public long getAmount(MobEffectInstance ingredient) {
            return ingredient.getDuration();
        };

        @Override
        public MobEffectInstance copyWithAmount(MobEffectInstance ingredient, long amount) {
            return new MobEffectInstance(ingredient.getEffect(), Math.toIntExact(amount), ingredient.getAmplifier(), ingredient.isAmbient(), ingredient.isVisible(), ingredient.showIcon());
        };

        @Override
        public Iterable<Integer> getColors(MobEffectInstance ingredient) {
            return Collections.singletonList(getColor(ingredient));
        };

        public int getColor(MobEffectInstance ingredient) {
            return ingredient.getEffect().value().getColor();
        };

        @Override
        public ResourceLocation getResourceLocation(MobEffectInstance ingredient) {
            return ingredient.getEffect().getKey().location();
        };

        @Override
        public ItemStack getCheatItemStack(MobEffectInstance ingredient) {
            final ItemStack potion = Items.POTION.getDefaultInstance();
            potion.set(DataComponents.POTION_CONTENTS, new PotionContents(Optional.empty(), Optional.of(getColor(ingredient)), Collections.singletonList(ingredient)));
            return potion;
        };

        @Override
        public MobEffectInstance copyIngredient(MobEffectInstance ingredient) {
            return new MobEffectInstance(ingredient);
        };

        @Override
        public MobEffectInstance normalizeIngredient(MobEffectInstance ingredient) {
            return copyWithAmount(ingredient, 0);
        };

        @Override
        public String getErrorInfo(@Nullable MobEffectInstance ingredient) {
            return "";
        };

    };

    public static class Renderer implements IIngredientRenderer<MobEffectInstance> {

        @Override
        public void render(GuiGraphics guiGraphics, MobEffectInstance ingredient) {
            guiGraphics.blit(0, 0, 0, 16, 16, Minecraft.getInstance().getMobEffectTextures().get(ingredient.getEffect()));
            renderAmplifier(guiGraphics, ingredient, 17, 9);
        };

        public void renderAmplifier(GuiGraphics guiGraphics, MobEffectInstance ingredient, int x, int y) {
            if (ingredient.getAmplifier() == 0) return;
            final String s = Component.translatable("potion.potency." + ingredient.getAmplifier()).getString();
            guiGraphics.drawString(Minecraft.getInstance().font, s, x - Minecraft.getInstance().font.width(s), y, 16777215, true);
        };

        @Override
        public List<Component> getTooltip(MobEffectInstance ingredient, TooltipFlag tooltipFlag) {
            final List<Component> tooltip = new ArrayList<>(2);
            tooltip.add(HELPER.getName(ingredient));
            if (!ingredient.endsWithin(20))
                tooltip.add(MobEffectUtil.formatDuration(ingredient, 1f, TooltipContext.EMPTY.tickRate()));
            return tooltip;
        };

    };

    public static class FullSizeRenderer extends MobEffectIngredientType.Renderer {

        @Override
        public int getWidth() {
            return 18;
        };

        @Override
        public int getHeight() {
            return 18;
        };

        @Override
        public void render(GuiGraphics guiGraphics, MobEffectInstance ingredient) {
            guiGraphics.blit(0, 0, 0, 18, 18, Minecraft.getInstance().getMobEffectTextures().get(ingredient.getEffect()));
            renderAmplifier(guiGraphics, ingredient, 19, 11);
        };
    };
    
};
