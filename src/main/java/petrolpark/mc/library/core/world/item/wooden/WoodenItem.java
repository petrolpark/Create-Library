package petrolpark.mc.library.core.world.item.wooden;

import javax.annotation.ParametersAreNonnullByDefault;

import org.jetbrains.annotations.Nullable;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import petrolpark.mc.library.registry.PetrolparkDataComponentTypes;
import petrolpark.mc.library.util.WoodHelper;

@ParametersAreNonnullByDefault
public class WoodenItem extends Item implements IWoodenItem {

    public WoodenItem(Item.Properties properties) {
        super(properties.component(PetrolparkDataComponentTypes.WOOD, WoodHelper.OAK));
    };

    @Override
    public Component getName(ItemStack stack) {
        return IWoodenItem.super.getWoodenName(stack);
    };
    
    @Override
    public int getBurnTime(ItemStack itemStack, @Nullable RecipeType<?> recipeType) {
        return isBurnable(itemStack) ? super.getBurnTime(itemStack, recipeType) : 0;
    };
    
};
