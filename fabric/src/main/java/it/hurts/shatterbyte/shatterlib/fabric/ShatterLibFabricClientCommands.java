package it.hurts.shatterbyte.shatterlib.fabric;

import com.mojang.brigadier.CommandDispatcher;
import it.hurts.shatterbyte.shatterlib.module.command.ShatterLibClientCommand;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.commands.arguments.StringArgument;

public final class ShatterLibFabricClientCommands {
    private ShatterLibFabricClientCommands() {
    }

    public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
        dispatcher.register(ClientCommands.literal("shatterlib-client")
                .then(ClientCommands.literal("config")
                        .then(ClientCommands.literal("reload")
                                .then(ClientCommands.literal("all")
                                        .executes(context -> ShatterLibClientCommand.reloadAll(message -> context.getSource().getPlayer().sendOverlayMessage(message))))
                                .then(ClientCommands.argument("path", StringArgument.string())
                                        .suggests(ShatterLibClientCommand.pathSuggestions())
                                        .executes(context -> ShatterLibClientCommand.reloadOne(
                                                StringArgument.getString(context, "path"),
                                                message -> context.getSource().getPlayer().sendOverlayMessage(message)
                                        ))))));
    }
}
