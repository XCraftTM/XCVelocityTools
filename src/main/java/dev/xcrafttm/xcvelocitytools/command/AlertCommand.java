package dev.xcrafttm.xcvelocitytools.command;

import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import dev.jorel.commandapi.CommandAPICommand;
import dev.jorel.commandapi.arguments.GreedyStringArgument;
import dev.xcrafttm.xcvelocitytools.config.PluginConfig;
import dev.xcrafttm.xcvelocitytools.config.TextFormat;
import java.util.Collection;
import java.util.Map;
import net.kyori.adventure.text.Component;

public final class AlertCommand {

    private AlertCommand() {
    }

    public static CommandAPICommand build(ProxyServer server, PluginConfig.AlertSection config, TextFormat format) {
        Component missingMessage = format.parse(config.missingMessage);
        Component noPlayers = format.parse(config.noPlayers);

        return new CommandAPICommand("alert")
            .withPermission("xcvelocitytools.command.alert")
            .withOptionalArguments(new GreedyStringArgument("message"))
            .executes((source, args) -> {
                String rawMessage = (String) args.get("message");
                if (rawMessage == null || rawMessage.isBlank()) {
                    source.sendMessage(missingMessage);
                    return;
                }

                Collection<Player> players = server.getAllPlayers();
                if (players.isEmpty()) {
                    source.sendMessage(noPlayers);
                    return;
                }

                Component formatted = format.format(config.format, Map.of("message", format.parse(rawMessage)));
                for (Player player : players) {
                    player.sendMessage(formatted);
                }
                if (!(source instanceof Player)) {
                    source.sendMessage(formatted);
                }
            });
    }
}
