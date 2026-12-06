package petrolpark.mc.library.core.client.debug;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;

import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import petrolpark.mc.library.Petrolpark;

public class WaterColorCommand {

    public static final int DEFAULT_COLOR = 0x3F76E4;

    public static int color = DEFAULT_COLOR;

    private static final DynamicCommandExceptionType ERROR_INVALID_COLOR = new DynamicCommandExceptionType(input -> Component.translatable("commands.petrolpark.water_color.failed", input));

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context) {
        dispatcher.register(
            Commands.literal(Petrolpark.MOD_ID).then(
                Commands.literal("debugwatercolor").then(
                    Commands.argument("color", StringArgumentType.word()).executes(ctx ->
                        setColor(ctx.getSource(), parseColor(StringArgumentType.getString(ctx, "color")))
                    )
                ).executes(ctx ->
                    setColor(ctx.getSource(), DEFAULT_COLOR)
                )
            )
        );
    };

    private static int parseColor(String input) throws CommandSyntaxException {
        String hex = input.startsWith("0x") || input.startsWith("0X") ? input.substring(2) : input;
        if (hex.isEmpty() || hex.length() > 6) throw ERROR_INVALID_COLOR.create(input);
        try {
            return Integer.parseInt(hex, 16);
        } catch (NumberFormatException e) {
            throw ERROR_INVALID_COLOR.create(input);
        }
    };

    private static int setColor(CommandSourceStack source, int newColor) {
        color = newColor;
        Minecraft.getInstance().levelRenderer.allChanged(); // Re-mesh chunks so the new tint shows
        final String hex = String.format("%06X", newColor);
        source.sendSuccess(() -> Component.translatable("commands.petrolpark.water_color.success", hex), false);
        return 1;
    };
};
