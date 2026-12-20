package petrolpark.mc.library.compat.jei;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import javax.annotation.ParametersAreNonnullByDefault;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IAdvancedRegistration;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IModIngredientRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import mezz.jei.api.registration.IVanillaCategoryExtensionRegistration;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.api.runtime.IJeiRuntime;
import mezz.jei.common.transfer.RecipeTransferService;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import petrolpark.mc.library.Petrolpark;
import petrolpark.mc.library.compat.Mods;
import petrolpark.mc.library.compat.jei.category.ConversionCategory;
import petrolpark.mc.library.compat.jei.category.DecayCategory;
import petrolpark.mc.library.compat.jei.category.FlagInfoCategory;
import petrolpark.mc.library.compat.jei.category.IntrinsicFlagsCategory;
import petrolpark.mc.library.compat.jei.category.MobEffectConferenceCategory;
import petrolpark.mc.library.compat.jei.category.MobEffectInformationCategory;
import petrolpark.mc.library.compat.jei.category.extension.BookRequiredCraftingCategoryExtension;
import petrolpark.mc.library.compat.jei.category.extension.SharedIngredientNamespaceTooltipCategoryDecorator;
import petrolpark.mc.library.compat.jei.category.extension.WoodShapedCraftingCategoryExtension;
import petrolpark.mc.library.compat.jei.category.recipeManagerPlugin.FlagInfoRecipeManagerPlugin;
import petrolpark.mc.library.compat.jei.category.recipeManagerPlugin.MobEffectConferenceRecipeManagerPlugin;
import petrolpark.mc.library.compat.jei.category.recipeManagerPlugin.MobEffectDescriptionRecipeManagerPlugin;
import petrolpark.mc.library.compat.jei.drawable.ItemStackDrawable;
import petrolpark.mc.library.compat.jei.drawable.JEITextureDrawable;
import petrolpark.mc.library.compat.jei.drawable.MobEffectIconDrawable;
import petrolpark.mc.library.compat.jei.ingredient.BlockStateIngredientType;
import petrolpark.mc.library.compat.jei.ingredient.FlagIngredientType;
import petrolpark.mc.library.compat.jei.ingredient.MobEffectIngredientType;
import petrolpark.mc.library.compat.jei.ingredient.biome.BiomeIngredientType;
import petrolpark.mc.library.compat.jei.ingredient.biome.BiomeIngredientType.BiomeHolderHolder;
import petrolpark.mc.library.compat.jei.ingredient.biome.BiomeSpecificTooltipHelper;
import petrolpark.mc.library.compat.jei.recipe.ExampleRecipe;
import petrolpark.mc.library.compat.jei.subtypeInterpreter.RecipeBookItemSubtypeInterpreter;
import petrolpark.mc.library.compat.jei.subtypeInterpreter.RestaurantItemSubtypeInterpreter;
import petrolpark.mc.library.compat.jei.subtypeInterpreter.WoodenItemSubtypeInterpreter;
import petrolpark.mc.library.config.PetrolparkConfigs;
import petrolpark.mc.library.core.client.rendering.PetrolparkGuiTexture;
import petrolpark.mc.library.core.data.recipe.IBiomeSpecificRecipe;
import petrolpark.mc.library.core.flags.Flaggables;
import petrolpark.mc.library.core.world.entity.player.extendedInventory.ExtendedInventoryJeiGuiHandler;
import petrolpark.mc.library.core.world.item.crafting.BookRequiredCraftingRecipe;
import petrolpark.mc.library.core.world.item.crafting.recipeBook.IBookRequiredRecipe;
import petrolpark.mc.library.core.world.item.crafting.recipeBook.RecipeBookItem;
import petrolpark.mc.library.core.world.item.crafting.recipeBook.RecipeBookItemJEICategoryCache;
import petrolpark.mc.library.core.world.item.wooden.IWoodenItem;
import petrolpark.mc.library.core.world.item.wooden.WoodShapedCraftingRecipe;
import petrolpark.mc.library.core.world.restaurant.gui.RestaurantOrderScreen;
import petrolpark.mc.library.core.world.restaurant.gui.RestaurantScreenJEIHandler;
import petrolpark.mc.library.registry.PetrolparkItems;
import petrolpark.mc.library.shared.SharedFeatureFlag;
import petrolpark.mc.library.shared.registry.SharedBlocks;
import petrolpark.mc.library.shared.registry.SharedMobEffects;
import petrolpark.mc.library.shared.registry.SharedRecipeTypes;
import petrolpark.mc.library.util.Lang;

@JeiPlugin
@ParametersAreNonnullByDefault
public class PetrolparkJEI implements IModPlugin {

    public static final RecipeBookItemJEICategoryCache RECIPE_BOOK_ITEM_JEI_CATEGORY_CACHE = new RecipeBookItemJEICategoryCache();

    public static IJeiRuntime JEI_RUNTIME = null;

    protected MobEffectDescriptionRecipeManagerPlugin mobEffectDescriptionPlugin;
    protected MobEffectConferenceRecipeManagerPlugin mobEffectConferencePlugin;

    public static final void ctor(IEventBus modEventBus, IEventBus mainEventBus) {
        mainEventBus.register(RECIPE_BOOK_ITEM_JEI_CATEGORY_CACHE);
    };

    public static final boolean addOptionalRecipeBookSlot(RecipeType<?> recipeType, IRecipeLayoutBuilder builder, RecipeHolder<?> recipeHolder, int x, int y, IDrawable background) {
        final Minecraft mc = Minecraft.getInstance();
        final ClientLevel level = mc.level;
        if (!(recipeHolder.value() instanceof IBookRequiredRecipe bookRecipe) || level == null || !bookRecipe.isBookRequired(level)) return false;
        builder.addInputSlot(x, y)
            .setBackground(background, -1, -1)
            .addItemStack(RecipeBookItem.of(recipeHolder, recipeType.getUid()))
            .addRichTooltipCallback((view, tooltip) -> tooltip.add(Lang.translate("gui.jei.bookRequired").withStyle(ChatFormatting.GOLD)));
        return true;
    };

    public static final boolean addOptionalRequiredBiomeSlot(IRecipeLayoutBuilder builder, Recipe<?> recipe, int x, int y, IDrawable background) {
        if (!(recipe instanceof IBiomeSpecificRecipe biomeRecipe)) return false;
        if (biomeRecipe.getAllowedBiomes().map(HolderSet::size).orElse(0) == 0) return false;
        builder.addSlot(RecipeIngredientRole.RENDER_ONLY, x, y)
            .setBackground(background, -1, -1)
            .addIngredients(BiomeIngredientType.TYPE, BiomeSpecificTooltipHelper.streamAllBiomes(biomeRecipe).map(BiomeHolderHolder::new).toList())
            .addRichTooltipCallback(BiomeSpecificTooltipHelper.getAllowedBiomeList(biomeRecipe)); 
        return true;
    };

    public static final boolean addOptionalBiomeAndRecipeBookSlots(RecipeType<?> recipeType, IRecipeLayoutBuilder builder, RecipeHolder<?> recipeHolder, int x, int y, IDrawable background) {
        final boolean biomeSlotAdded = addOptionalRequiredBiomeSlot(builder, recipeHolder.value(), x, y, background);
        return biomeSlotAdded | addOptionalRecipeBookSlot(recipeType, builder, recipeHolder, biomeSlotAdded ? x + 19 : x, y, background);
    };

    @Override
    public ResourceLocation getPluginUid() {
        return Petrolpark.asResource("jei");
    };

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        registration.registerSubtypeInterpreter(PetrolparkItems.RECIPE_BOOK.get(), RecipeBookItemSubtypeInterpreter.INSTANCE);
        registration.registerSubtypeInterpreter(PetrolparkItems.ORDER_BOOK.get(), RestaurantItemSubtypeInterpreter.INSTANCE);
        if (SharedFeatureFlag.DRYING_RACK.enabled()) registration.registerSubtypeInterpreter(SharedBlocks.DRYING_RACK.asItem(), WoodenItemSubtypeInterpreter.INSTANCE);
    };

    @Override
    public void registerIngredients(IModIngredientRegistration registration) {
        registration.register(BiomeIngredientType.TYPE,
            //BiomeIngredientType.HELPER.streamAll().toList(),
            Collections.emptySet(),
            BiomeIngredientType.HELPER, BiomeIngredientType.RENDERER, BiomeIngredientType.HELPER.codec()
        );
        registration.register(BlockStateIngredientType.TYPE, Collections.emptySet(), BlockStateIngredientType.HELPER, BlockStateIngredientType.RENDERER, BlockState.CODEC);
        registration.register(FlagIngredientType.TYPE, FlagIngredientType.HELPER.streamAll().toList(), FlagIngredientType.HELPER, FlagIngredientType.ICON_RENDERER, FlagIngredientType.HELPER.codec());
        registration.register(MobEffectIngredientType.TYPE, BuiltInRegistries.MOB_EFFECT.holders().map(effect -> new MobEffectInstance(effect, 600)).toList(), MobEffectIngredientType.HELPER, MobEffectIngredientType.RENDERER, MobEffectInstance.CODEC);
    };

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        final IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();

        BiomeIngredientType.HELPER.registerTagInfoCategory(registration);
        FlagIngredientType.HELPER.registerTagInfoCategory(registration);

        registration.addRecipeCategories(
            new FlagInfoCategory(guiHelper),
            new IntrinsicFlagsCategory<>(guiHelper, Registries.ITEM.location(), VanillaTypes.ITEM_STACK, IntrinsicFlagsCategory.ITEM_RECIPE_TYPE),
            new IntrinsicFlagsCategory<>(guiHelper, Registries.FLUID.location(), NeoForgeTypes.FLUID_STACK, IntrinsicFlagsCategory.FLUID_RECIPE_TYPE),
        
            new MobEffectInformationCategory(registration.getJeiHelpers()),
            new MobEffectConferenceCategory(registration.getJeiHelpers()),

            new DecayCategory<>(DecayCategory.AGEING_RECIPE_TYPE, Lang.translate("gui.jei.category.ageing"), new ItemStackDrawable(Items.BARREL)),
            new DecayCategory<>(DecayCategory.DECAY_RECIPE_TYPE, Lang.translate("gui.jei.category.decay"), new ItemStackDrawable(Items.ROTTEN_FLESH))
        );

        if (SharedFeatureFlag.DRYING_RACK.enabled())
            registration.addRecipeCategories(new DecayCategory<>(DecayCategory.DRYING_RECIPE_TYPE, Lang.translate("gui.jei.category.drying"), new ItemStackDrawable(SharedBlocks.DRYING_RACK)));

        if (SharedFeatureFlag.GOLD_CONVERSION.enabled())
            //TODO recipes
            registration.addRecipeCategories(new ConversionCategory(ConversionCategory.GOLD_CONVERSION_RECIPE_TYPE, Lang.translate("gui.jei.category.goldConversion"), new MobEffectIconDrawable(SharedMobEffects.MIDAS_TOUCH), registration.getJeiHelpers()));
        
        if (!Mods.CREATE.isLoaded())
            registration.addRecipeCategories(new ConversionCategory(ConversionCategory.MYSTERIOUS_CONVERSION_RECIPE_TYPE, Lang.translate("gui.jei.category.mysteriousConversion"), JEITextureDrawable.of(PetrolparkGuiTexture.JEI_QUESTION_MARK), registration.getJeiHelpers()));

        Mods.CREATE.executeIfInstalled(() -> () -> PetrolparkCreateJEI.registerCategories(registration));
    };

    @Override
    public void registerVanillaCategoryExtensions(IVanillaCategoryExtensionRegistration registration) {
        registration.getCraftingCategory().addExtension(BookRequiredCraftingRecipe.class, new BookRequiredCraftingCategoryExtension(registration.getJeiHelpers()));
        registration.getCraftingCategory().addExtension(WoodShapedCraftingRecipe.class, new WoodShapedCraftingCategoryExtension());
    };

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        final IIngredientManager ingredients = registration.getIngredientManager();
        final ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection == null) return;
        final RecipeManager recipes = connection.getRecipeManager();

        BiomeIngredientType.HELPER.addTagRecipes(registration);
        FlagIngredientType.HELPER.addTagRecipes(registration);

        FlagInfoCategory.addRecipes(registration);
        registration.addRecipes(IntrinsicFlagsCategory.ITEM_RECIPE_TYPE, IntrinsicFlagsCategory.getAllRecipes(BuiltInRegistries.ITEM, Flaggables.ITEM));
        registration.addRecipes(IntrinsicFlagsCategory.FLUID_RECIPE_TYPE, IntrinsicFlagsCategory.getAllRecipes(BuiltInRegistries.FLUID, Flaggables.FLUID));

        registration.addRecipes(MobEffectInformationCategory.RECIPE_TYPE, mobEffectDescriptionPlugin.getAllRecipes());
        registration.addRecipes(MobEffectConferenceCategory.RECIPE_TYPE, mobEffectConferencePlugin.getAllRecipes());

        registration.addRecipes(DecayCategory.AGEING_RECIPE_TYPE, recipes.getAllRecipesFor(SharedRecipeTypes.AGEING.get()));
        registration.addRecipes(DecayCategory.DECAY_RECIPE_TYPE, ingredients.getAllItemStacks().stream().map(DecayCategory::createRecipe)
            .filter(Optional::isPresent)
            .map(Optional::get)
            .toList()
        );

        if (SharedFeatureFlag.DRYING_RACK.enabled())
            registration.addRecipes(DecayCategory.DRYING_RECIPE_TYPE, recipes.getAllRecipesFor(SharedRecipeTypes.DRYING.get()));

        registration.addRecipes(RecipeTypes.CRAFTING, BookRequiredCraftingCategoryExtension.getAllRecipes());

        final List<ExampleRecipe> mysteriousConversionRecipes = new ArrayList<>(2);
        if (SharedFeatureFlag.CRYING.enabled()) mysteriousConversionRecipes.add(new ExampleRecipe(
            ingredients.createTypedIngredient(SharedMobEffects.CRYING.asInstance(), false).get(),
            ingredients.createTypedIngredient(Items.GHAST_TEAR.getDefaultInstance(), false).get()
        ));

        if (!Mods.CREATE.isLoaded()) registration.addRecipes(ConversionCategory.MYSTERIOUS_CONVERSION_RECIPE_TYPE, mysteriousConversionRecipes);
        Mods.CREATE.executeIfInstalled(() -> () -> PetrolparkCreateJEI.registerRecipes(registration, mysteriousConversionRecipes));
    };

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        if (PetrolparkConfigs.server().ageingInVanillaBarrels.get())
            registration.addRecipeCatalyst(Items.BARREL, DecayCategory.AGEING_RECIPE_TYPE);

        if (SharedFeatureFlag.DRYING_RACK.enabled())
            registration.addRecipeCatalysts(DecayCategory.DRYING_RECIPE_TYPE, VanillaTypes.ITEM_STACK, ((IWoodenItem)SharedBlocks.DRYING_RACK.asItem()).streamAll().toList());

        Mods.CREATE.executeIfInstalled(() -> () -> PetrolparkCreateJEI.registerRecipeCatalysts(registration));
    };

    @Override
	public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGlobalGuiHandler(new ExtendedInventoryJeiGuiHandler());

        registration.addGuiScreenHandler(RestaurantOrderScreen.class, new RestaurantScreenJEIHandler<>(registration.getJeiHelpers().getIngredientManager()));

        Mods.CREATE.executeIfInstalled(() -> () -> PetrolparkCreateJEI.registerGuiHandlers(registration));
	};

    @Override
    public void registerAdvanced(IAdvancedRegistration registration) {
        registration.getJeiHelpers().getAllRecipeTypes().forEach(type -> registration.addRecipeCategoryDecorator(type, new SharedIngredientNamespaceTooltipCategoryDecorator<>(registration.getJeiHelpers())));

        registration.addTypedRecipeManagerPlugin(FlagInfoCategory.RECIPE_TYPE, new FlagInfoRecipeManagerPlugin<>(Flaggables.ITEM, VanillaTypes.ITEM_STACK));
        registration.addTypedRecipeManagerPlugin(FlagInfoCategory.RECIPE_TYPE, new FlagInfoRecipeManagerPlugin<>(Flaggables.FLUID, NeoForgeTypes.FLUID_STACK));

        registration.addTypedRecipeManagerPlugin(MobEffectInformationCategory.RECIPE_TYPE, mobEffectDescriptionPlugin = new MobEffectDescriptionRecipeManagerPlugin(registration.getJeiHelpers()));
        registration.addTypedRecipeManagerPlugin(MobEffectConferenceCategory.RECIPE_TYPE, mobEffectConferencePlugin = new MobEffectConferenceRecipeManagerPlugin(registration.getJeiHelpers(), VanillaTypes.ITEM_STACK, registration.getJeiHelpers().getPlatformFluidHelper().getFluidIngredientType()));
    };

    @Override
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
        JEI_RUNTIME = jeiRuntime;
        RECIPE_BOOK_ITEM_JEI_CATEGORY_CACHE.recipeTransferService = new RecipeTransferService(jeiRuntime.getRecipeTransferManager());
    };
    
};
