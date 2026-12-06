package petrolpark.mc.library.mixin.accessor.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.createmod.ponder.foundation.ui.PonderUI;
import net.minecraft.world.item.ItemStack;

@Mixin(PonderUI.class)
public interface PonderUIAccessor {
    
    @Accessor("stack")
    public void setStack(ItemStack stack);
};
