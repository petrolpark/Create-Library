package petrolpark.mc.library.core.world.item.wooden;

import java.util.stream.Stream;

import javax.annotation.ParametersAreNonnullByDefault;

import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import petrolpark.mc.library.registry.PetrolparkDataComponentTypes;
import petrolpark.mc.library.util.WoodHelper;
import petrolpark.mc.library.util.WoodHelper.Wood;

@ParametersAreNonnullByDefault
public interface IWoodenItem {

    public String getDescriptionId(ItemStack stack);

    public ItemStack getDefaultInstance();

    public default ItemStack of(Wood wood) {
        final ItemStack stack = getDefaultInstance();
        stack.set(PetrolparkDataComponentTypes.WOOD, wood);
        return stack;
    };
    
    public default Stream<ItemStack> streamAll() {
        return WoodHelper.streamAllWoods().map(this::of);
    };

    public default Component getWoodenName(ItemStack stack) {
        return Component.translatable(getDescriptionId(stack), WoodHelper.getName(stack.get(PetrolparkDataComponentTypes.WOOD)));
    };

    @SuppressWarnings("deprecation")
    public default boolean isBurnable(ItemStack itemStack) {
        return WoodHelper.getLogBlockOptional(itemStack.get(PetrolparkDataComponentTypes.WOOD))
            .map(Block::asItem)
            .filter(item -> item.builtInRegistryHolder().is(ItemTags.LOGS_THAT_BURN))
            .isPresent();
    };
};
