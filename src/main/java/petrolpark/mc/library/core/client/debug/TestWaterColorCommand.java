package petrolpark.mc.library.core.client.debug;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;

import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import petrolpark.mc.library.Petrolpark;

public class TestWaterColorCommand {

    public static final int DEFAULT_COLOR = 0xFF3F76E4;

    public static int color = DEFAULT_COLOR;

    private static final DynamicCommandExceptionType ERROR_INVALID_COLOR = new DynamicCommandExceptionType(input -> Component.translatable("commands.petrolpark.water_color.failed", input));

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context) {
        dispatcher.register(
            Commands.literal(Petrolpark.MOD_ID).then(
                Commands.literal("test_water_color").then(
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
        if (hex.isEmpty() || hex.length() > 8) throw ERROR_INVALID_COLOR.create(input);
        try {
            final int parsed = Integer.parseUnsignedInt(hex, 16);
            return hex.length() > 6 ? parsed : parsed | 0xFF000000;
        } catch (NumberFormatException e) {
            throw ERROR_INVALID_COLOR.create(input);
        }
    };

    private static int setColor(CommandSourceStack source, int newColor) {
        color = newColor;
        final String hex = String.format("%08X", newColor);
        source.sendSuccess(() -> Component.translatable("commands.petrolpark.water_color.success", hex), false);
        return 1;
    };
};
