package petrolpark.mc.library.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import net.createmod.ponder.foundation.PonderTooltipHandler;
import net.createmod.ponder.foundation.ui.PonderUI;
import net.minecraft.world.item.ItemStack;
import petrolpark.mc.library.PetrolparkTags;
import petrolpark.mc.library.mixin.accessor.client.PonderUIAccessor;

@Mixin(PonderTooltipHandler.class)
public class PonderTooltipHandlerMixin {

    @Shadow
    static ItemStack trackingStack;
    
    @ModifyExpressionValue(
        method = "deferredTick",
        at = @At(
            value = "INVOKE",
            target = "of"
        )
    )
    private static PonderUI petrolpark$retainComponents(PonderUI original) {
        if (trackingStack != null && PetrolparkTags.Items.PONDER_ICON_RETAINS_COMPONENTS.matches(trackingStack))
            ((PonderUIAccessor)original).setStack(trackingStack.copy());
        return original;
    };
};
