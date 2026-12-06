package petrolpark.mc.library.core.event;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import petrolpark.mc.library.core.client.debug.TestWaterColorCommand;
import petrolpark.mc.library.core.flags.ItemFlagPole;
import petrolpark.mc.library.core.world.item.decay.ItemDecay;
import petrolpark.mc.library.util.Lang;

@EventBusSubscriber(Dist.CLIENT)
public class ClientEvents {

    @SubscribeEvent
    public static void registerClientCommands(RegisterClientCommandsEvent event) {
        TestWaterColorCommand.register(event.getDispatcher(), event.getBuildContext());
    };

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {

        // Decay Times
        ItemDecay.getTooltip(event.getItemStack()).ifPresent(event.getToolTip()::add);

        // Item Flags
        if (event.getEntity() == null) return; // Don't populate the Intrinsics map before the world has been loaded, as the Tags have not been loaded
        Lang.addFlags(event.getToolTip()::add, ItemFlagPole.get(event.getItemStack()));
    };

    public static boolean isGameActive() {
        Minecraft mc = Minecraft.getInstance();
		return !(mc.level == null || mc.player == null);
	};
};
