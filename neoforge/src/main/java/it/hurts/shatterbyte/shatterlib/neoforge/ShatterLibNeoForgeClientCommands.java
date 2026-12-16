package it.hurts.shatterbyte.shatterlib.neoforge;

import com.mojang.brigadier.CommandDispatcher;
import it.hurts.shatterbyte.shatterlib.module.command.ShatterLibClientCommand;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.StringArgument;

public final class ShatterLibNeoForgeClientCommands {
    private ShatterLibNeoForgeClientCommands() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("shatterlib-client")
                .then(Commands.literal("config")
                        .then(Commands.literal("reload")
                                .then(Commands.literal("all")
                                        .executes(context -> ShatterLibClientCommand.reloadAll(message -> context.getSource().sendSuccess(() -> message, false))))
                                .then(Commands.argument("path", StringArgument.string())
                                        .suggests(ShatterLibClientCommand.pathSuggestions())
                                        .executes(context -> ShatterLibClientCommand.reloadOne(
                                                StringArgument.getString(context, "path"),
                                                message -> context.getSource().sendSuccess(() -> message, false)
                                        ))))));
    }
}
