package petrolpark.mc.library.core.world.item.wooden;

import javax.annotation.ParametersAreNonnullByDefault;

import org.jetbrains.annotations.Nullable;

import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import petrolpark.mc.library.registry.PetrolparkDataComponentTypes;
import petrolpark.mc.library.util.WoodHelper;

@ParametersAreNonnullByDefault
public class WoodenBlockItem extends BlockItem {

    protected String itemTranslationKey = null;

    public WoodenBlockItem(Block block, Item.Properties properties) {
        super(block, properties.component(PetrolparkDataComponentTypes.WOOD, WoodHelper.OAK));
    };
    
    @Override
    public String getDescriptionId() {
        return getOrCreateDescriptionId();
    };

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable(getDescriptionId(), WoodHelper.getName(stack.get(PetrolparkDataComponentTypes.WOOD)));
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
