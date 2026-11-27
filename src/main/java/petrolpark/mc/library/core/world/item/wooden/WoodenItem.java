package petrolpark.mc.library.core.world.item.wooden;

import javax.annotation.ParametersAreNonnullByDefault;

import org.jetbrains.annotations.Nullable;

import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import petrolpark.mc.library.registry.PetrolparkDataComponentTypes;
import petrolpark.mc.library.util.WoodHelper;
import petrolpark.mc.library.util.WoodHelper.Wood;

@ParametersAreNonnullByDefault
public class WoodenItem extends Item {

    public WoodenItem(Item.Properties properties) {
        super(properties.component(PetrolparkDataComponentTypes.WOOD, WoodHelper.OAK));
    };

    public ItemStack of(Wood wood) {
        final ItemStack stack = new ItemStack(this);
        stack.set(PetrolparkDataComponentTypes.WOOD, wood);
        return stack;
    };

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable(getDescriptionId(stack), WoodHelper.getName(stack.get(PetrolparkDataComponentTypes.WOOD)));
    };
    
    @Override
    @SuppressWarnings("deprecation")
    public int getBurnTime(ItemStack itemStack, @Nullable RecipeType<?> recipeType) {
        return WoodHelper.getLogBlockOptional(itemStack.get(PetrolparkDataComponentTypes.WOOD))
            .map(Block::asItem)
            .filter(item -> item.builtInRegistryHolder().is(ItemTags.LOGS_THAT_BURN))
            .isPresent()
                ? super.getBurnTime(itemStack, recipeType)
                : 0;
    };
    
};
