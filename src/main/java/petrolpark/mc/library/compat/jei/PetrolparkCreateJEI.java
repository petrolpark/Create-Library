package petrolpark.mc.library.compat.jei;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.annotation.ParametersAreNonnullByDefault;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.Create;
import com.simibubi.create.compat.jei.ConversionRecipe;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.content.processing.basin.BasinRecipe;

import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.runtime.IIngredientManager;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.fluids.FluidStack;
import petrolpark.mc.library.Petrolpark;
import petrolpark.mc.library.compat.create.shared.content.processing.basinLid.LiddedBasinRecipe;
import petrolpark.mc.library.compat.create.shared.content.processing.centrifuge.CentrifugationRecipe;
import petrolpark.mc.library.compat.create.shared.content.processing.centrifuge.PotionCentrifugation;
import petrolpark.mc.library.compat.create.shared.content.processing.centrifuge.PotionCentrifugation.PotionCentrifugationRecipe;
import petrolpark.mc.library.compat.create.shared.content.processing.extrusion.ExtrusionRecipe;
import petrolpark.mc.library.compat.create.shared.content.processing.meshBasin.BoilingRecipe;
import petrolpark.mc.library.compat.create.shared.content.redstone.programmer.RedstoneProgrammerScreen;
import petrolpark.mc.library.compat.create.shared.registry.SharedCreateBlocks;
import petrolpark.mc.library.compat.create.shared.registry.SharedCreateFluids;
import petrolpark.mc.library.compat.create.shared.registry.SharedCreateRecipeTypes;
import petrolpark.mc.library.compat.jei.category.DecayingItemCategory;
import petrolpark.mc.library.compat.jei.category.DecayingItemCategory.DecayingItemRecipe;
import petrolpark.mc.library.compat.jei.category.builder.PetrolparkCategoryBuilder;
import petrolpark.mc.library.compat.jei.category.shared.AgeingCategory;
import petrolpark.mc.library.compat.jei.category.shared.BlendingCategory;
import petrolpark.mc.library.compat.jei.category.shared.BoilingCategory;
import petrolpark.mc.library.compat.jei.category.shared.CentrifugationCategory;
import petrolpark.mc.library.compat.jei.category.shared.CropFertilizingCategory;
import petrolpark.mc.library.compat.jei.category.shared.DryingCategory;
import petrolpark.mc.library.compat.jei.category.shared.ExtrusionCategory;
import petrolpark.mc.library.compat.jei.category.shared.FilteringCategory;
import petrolpark.mc.library.compat.jei.category.shared.JuicingCategory;
import petrolpark.mc.library.compat.jei.category.shared.LiddedBasinCategory;
import petrolpark.mc.library.compat.jei.ghost.PetrolparkGhostIngredientHandler;
import petrolpark.mc.library.compat.jei.recipe.ExampleRecipe;
import petrolpark.mc.library.compat.jei.recipe.GenericConversionRecipe;
import petrolpark.mc.library.config.PetrolparkConfigs;
import petrolpark.mc.library.shared.SharedFeatureFlag;
import petrolpark.mc.library.shared.registry.SharedBlocks;
import petrolpark.mc.library.shared.registry.SharedRecipeTypes;
import petrolpark.mc.library.shared.world.item.crafting.CropFertilizingRecipe;
import petrolpark.mc.library.shared.world.item.crafting.ageing.AgeingRecipe;
import petrolpark.mc.library.shared.world.item.crafting.drying.DryingRecipe;

@ParametersAreNonnullByDefault
public class PetrolparkCreateJEI {

    private static final List<CreateRecipeCategory<?>> ALL_CATEGORIES = new ArrayList<>(2);

    static int itemDecayRecipeCount = 0;

    @SuppressWarnings({"null", "unused"})
    private static final void loadCategories(IJeiHelpers helpers) {
        ALL_CATEGORIES.clear();

        CreateRecipeCategory<?>

        ageing = builder(AgeingRecipe.class)
            .addTypedRecipes(SharedRecipeTypes.AGEING::get)
            .catalyst(() -> Items.BARREL)
            .itemIcon(Items.BARREL)
            .emptyBackground(125, 20)
            .build("ageing", AgeingCategory::new),

        // manualCrafting = builder(CraftingRecipe.class)
        //     .addTypedRecipesIf(() -> RecipeType.CRAFTING, rh -> rh.value() instanceof ManualOnlyCraftingRecipe)
        //     .catalyst(() -> Blocks.CRAFTING_TABLE)
        //     .doubleItemIcon(
        //         () -> new ItemStack(Items.CRAFTING_TABLE),
        //         () -> {
        //             Minecraft mc = Minecraft.getInstance();
        //             ItemStack head = new ItemStack(Items.PLAYER_HEAD);
        //             if (mc.player != null) head.set(DataComponents.PROFILE, new ResolvableProfile(mc.player.getGameProfile()));
        //             return head;
        //         }
        //     )
        //     .emptyBackground(116, 56)
        //     .build("manual_crafting", ManualOnlyCategory::new),

        itemDecay = builder(DecayingItemRecipe.class)
            .addRecipes(helpers.getIngredientManager().getAllItemStacks().stream()
                .map(DecayingItemCategory::createRecipe)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .map(r -> new RecipeHolder<DecayingItemRecipe>(Petrolpark.asResource("decay_"+itemDecayRecipeCount++), r))
                ::toList
            ).itemIcon(Items.ROTTEN_FLESH)
            .emptyBackground(125, 20)
            .build("item_decay", DecayingItemCategory::new),

        cropFertilizing = builder(CropFertilizingRecipe.class)
            .addTypedRecipes(SharedRecipeTypes.CROP_FERTILIZING::get)
            .itemIcon(Items.BONE_MEAL)
            .emptyBackground(120, 125)
            .build("crop_fertilizing", CropFertilizingCategory::new);

        //TEMP
        // goldConversion = builder(ExampleRecipe.class)
        //     .addRecipes(() -> GoldHelper.streamAllConversions(helpers.getIngredientManager().getAllIngredients(VanillaTypes.ITEM_STACK), Minecraft.getInstance().level).toList())
        //     .emptyBackground(122, 20)
        //     .build("gold_conversion", ItemsExampleCategory::new);

        CreateRecipeCategory<?> blending, centrifugation, potionCentrifugation, boiling, juicing, filtering, drying, extrusion, lidded_basin;

        if (SharedFeatureFlag.BLENDER.enabled()) {

            blending = builder(BasinRecipe.class)
                .addTypedRecipes(SharedCreateRecipeTypes.BLENDING)
                .catalyst(SharedCreateBlocks.BLENDER::get)
                .catalyst(AllBlocks.BASIN::get)
                .itemIcon(SharedCreateBlocks.BLENDER)
                .emptyBackground(177, 85)
                .build("blending", BlendingCategory::new);
        };

        if (SharedFeatureFlag.CENTRIFUGE.enabled()) {

            centrifugation = builder(CentrifugationRecipe.class)
                .addTypedRecipes(SharedCreateRecipeTypes.CENTRIFUGATION)
                .catalyst(SharedCreateBlocks.CENTRIFUGE::get)
                .itemIcon(SharedCreateBlocks.CENTRIFUGE)
                .emptyBackground(120, 115)
                .build("centrifugation", CentrifugationCategory::new);

            if (PetrolparkConfigs.server().potionCentrifugation.get()) potionCentrifugation = builder(PotionCentrifugationRecipe.class)
                .addRecipes(PotionCentrifugation.streamAllRecipes(Minecraft.getInstance().getConnection().potionBrewing())::toList)
                .catalyst(SharedCreateBlocks.CENTRIFUGE::get)
                .doubleItemIcon(SharedCreateBlocks.CENTRIFUGE::asStack, () -> PotionContents.createItemStack(Items.POTION, Potions.HEALING))
                .emptyBackground(120, 115)
                .build("potion_centrifugation", CentrifugationCategory::new);
        };

        if (SharedFeatureFlag.MESH_BASIN.enabled()) {

            boiling = builder(BoilingRecipe.class)
                .addTypedRecipes(SharedCreateRecipeTypes.BOILING)
                .catalyst(SharedCreateBlocks.MESH_BASIN::get)
                .itemIcon(SharedCreateBlocks.MESH_BASIN.get())
                .emptyBackground(177, 81)
                .build("boiling", BoilingCategory::new);

            juicing = builder(BasinRecipe.class)
                .addTypedRecipes(SharedCreateRecipeTypes.JUICING)
                .catalyst(AllBlocks.MECHANICAL_PRESS::get)
                .catalyst(SharedCreateBlocks.MESH_BASIN::get)
                .doubleItemIcon(AllBlocks.MECHANICAL_PRESS.get(), SharedCreateBlocks.MESH_BASIN.get())
				.emptyBackground(177, 103)
				.build("juicing", JuicingCategory::new);

            filtering = builder(BasinRecipe.class)
                .addTypedRecipes(SharedCreateRecipeTypes.FILTERING)
                .catalyst(AllBlocks.SPOUT::get)
                .catalyst(SharedCreateBlocks.MESH_BASIN::get)
                .doubleItemIcon(AllBlocks.SPOUT.get(), SharedCreateBlocks.MESH_BASIN.get())
				.emptyBackground(177, 103)
				.build("filtering", FilteringCategory::new);
        };

        if (SharedFeatureFlag.DRYING_RACK.enabled()) drying = builder(DryingRecipe.class)
            .addTypedRecipes(SharedRecipeTypes.DRYING::get)
            .catalyst(SharedBlocks.DRYING_RACK::get)
            .itemIcon(SharedBlocks.DRYING_RACK.get())
            .emptyBackground(125, 20)
            .build("drying", DryingCategory::new);

        if (SharedFeatureFlag.EXTRUSION.enabled()) extrusion = builder(ExtrusionRecipe.class)
            .addTypedRecipes(SharedCreateRecipeTypes.EXTRUSION)
            .catalyst(SharedCreateBlocks.EXTRUSION_DIE::get)
            .itemIcon(SharedCreateBlocks.EXTRUSION_DIE.get())
            .emptyBackground(177, 55)
            .build("extrusion", ExtrusionCategory::new);

        if (SharedFeatureFlag.BASIN_LID.enabled()) lidded_basin = builder(LiddedBasinRecipe.class)
            .addTypedRecipes(SharedCreateRecipeTypes.LIDDED_BASIN)
            .catalyst(SharedCreateBlocks.BASIN_LID::get)
            .catalyst(AllBlocks.BASIN::get)
            .doubleItemIcon(SharedCreateBlocks.BASIN_LID.get(), AllBlocks.BASIN.get())
            .emptyBackground(177, 81)
            .build("lidded_basin", LiddedBasinCategory::new);
    };

    public static final void registerCategories(IRecipeCategoryRegistration registration) {
        loadCategories(registration.getJeiHelpers());
        PetrolparkCategoryBuilder.helpers = registration.getJeiHelpers();
        registration.addRecipeCategories(ALL_CATEGORIES.toArray(IRecipeCategory[]::new));
    };

	public static final void registerRecipes(IRecipeRegistration registration, List<ExampleRecipe> mysteriousConversionRecipes) {
        final IIngredientManager ingredients = registration.getIngredientManager();

        ALL_CATEGORIES.forEach(c -> c.registerRecipes(registration));

        if (SharedFeatureFlag.BLOOD.enabled() && SharedFeatureFlag.BLENDER.enabled())
            mysteriousConversionRecipes.add(new ExampleRecipe(
                ingredients.createTypedIngredient(SharedCreateBlocks.BLENDER.asStack(), false).get(),
                ingredients.createTypedIngredient(new FluidStack(SharedCreateFluids.BLOOD.get(), 1000), false).get()
            ));

        final RecipeType<RecipeHolder<ConversionRecipe>> conversionRecipeType = RecipeType.createRecipeHolderType(Create.asResource("mysterious_conversion"));
        registration.addRecipes(conversionRecipeType, mysteriousConversionRecipes.stream().map(GenericConversionRecipe::create).toList());
	};

	public static final void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
		ALL_CATEGORIES.forEach(c -> c.registerCatalysts(registration));
	};

    public static final void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGhostIngredientHandler(RedstoneProgrammerScreen.class, new PetrolparkGhostIngredientHandler<>());
    };

    private static final <T extends Recipe<?>> CategoryBuilderImpl<T> builder(Class<? extends T> recipeClass) {
        return new CategoryBuilderImpl<>(recipeClass);
    };

    private static class CategoryBuilderImpl<R extends Recipe<?>> extends PetrolparkCategoryBuilder<R, CategoryBuilderImpl<R>> {

        public CategoryBuilderImpl(Class<? extends R> recipeClass) {
            super(Petrolpark.MOD_ID, recipeClass, ALL_CATEGORIES::add);
        };

    };

};
