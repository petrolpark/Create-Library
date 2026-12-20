package petrolpark.mc.library.core.world.item.wooden;

import javax.annotation.ParametersAreNonnullByDefault;

import org.jetbrains.annotations.Nullable;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import petrolpark.mc.library.registry.PetrolparkDataComponentTypes;
import petrolpark.mc.library.util.WoodHelper;

@ParametersAreNonnullByDefault
public class WoodenBlockItem extends BlockItem implements IWoodenItem {

    protected String itemTranslationKey = null;

    public WoodenBlockItem(Block block, Item.Properties properties) {
        super(block, properties.component(PetrolparkDataComponentTypes.WOOD, WoodHelper.OAK));
    };
    
    @Override
    public String getDescriptionId() {
        return getOrCreateDescriptionId();
    };

    @Override
    public Component getWoodenName(ItemStack stack) {
        return IWoodenItem.super.getWoodenName(stack);
    };

    @Override
    public int getBurnTime(ItemStack itemStack, @Nullable RecipeType<?> recipeType) {
        return isBurnable(itemStack) ? super.getBurnTime(itemStack, recipeType) : 0;
    };

    
    
};
