package dev.xcrafttm.xcvelocitytools.command;

import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import dev.jorel.commandapi.CommandAPICommand;
import dev.jorel.commandapi.arguments.ArgumentSuggestions;
import dev.jorel.commandapi.arguments.StringArgument;
import dev.xcrafttm.xcvelocitytools.config.PluginConfig;
import dev.xcrafttm.xcvelocitytools.config.TextFormat;
import java.util.Map;
import java.util.Optional;
import net.kyori.adventure.text.Component;

public final class FindCommand {

    private FindCommand() {
    }

    public static CommandAPICommand build(ProxyServer server, PluginConfig.FindSection config, TextFormat format) {
        Component missingPlayer = format.parse(config.missingPlayer);

        return new CommandAPICommand("find")
            .withPermission("xcvelocitytools.command.find")
            .withOptionalArguments(
                new StringArgument("player").replaceSuggestions(
                    ArgumentSuggestions.strings(info -> server.getAllPlayers().stream()
                        .map(Player::getUsername)
                        .toArray(String[]::new))
                )
            )
            .executes((source, args) -> {
                String playerName = (String) args.get("player");
                if (playerName == null || playerName.isBlank()) {
                    source.sendMessage(missingPlayer);
                    return;
                }

                Optional<Player> found = server.getPlayer(playerName);
                if (found.isEmpty()) {
                    source.sendMessage(format.formatStrings(config.playerOffline, Map.of("player", playerName)));
                    return;
                }

                Player target = found.get();
                String serverName = target.getCurrentServer()
                    .map(conn -> conn.getServerInfo().getName())
                    .orElse("unknown");

                source.sendMessage(format.formatStrings(
                    config.playerFound,
                    Map.of("player", target.getUsername(), "server", serverName)
                ));
            });
    }
}
