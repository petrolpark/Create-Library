package petrolpark.mc.library.compat.jei.category;

import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.helpers.IJeiHelpers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import petrolpark.mc.library.compat.create.RequiresCreate;
import petrolpark.mc.library.compat.jei.PetrolparkJEI;

@RequiresCreate
public abstract class PetrolparkCreateRecipeCategory<T extends Recipe<?>> extends CreateRecipeCategory<T> {

    protected final IJeiHelpers helpers;
    protected final Minecraft mc = Minecraft.getInstance();

    public PetrolparkCreateRecipeCategory(CreateRecipeCategory.Info<T> info, IJeiHelpers helpers) {
        super(info);
        this.helpers = helpers;
    };

    public interface Factory<T extends Recipe<?>> {
		CreateRecipeCategory<T> create(CreateRecipeCategory.Info<T> info, IJeiHelpers helpers);
	};

    public final boolean addOptionalRecipeBookSlot(IRecipeLayoutBuilder builder, RecipeHolder<?> recipeHolder, int x, int y) {
        return PetrolparkJEI.addOptionalRecipeBookSlot(getRecipeType(), builder, recipeHolder, x, y, getRenderedSlot());
    };

    public final boolean addOptionalBiomeAndRecipeBookSlots(IRecipeLayoutBuilder builder, RecipeHolder<?> recipeHolder, int x, int y) {
        return PetrolparkJEI.addOptionalBiomeAndRecipeBookSlots(getRecipeType(), builder, recipeHolder, x, y, getRenderedSlot());
    };

    protected RegistryAccess getRegistryAccess() {
        ClientLevel level = mc.level;
        if (level == null) throw new IllegalStateException("Cannot get Registry Access outside gameplay");
        return level.registryAccess();
    };
    
};
