package dev.xcrafttm.xcvelocitytools.command;

import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.ServerConnection;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import dev.jorel.commandapi.CommandAPICommand;
import dev.jorel.commandapi.arguments.ArgumentSuggestions;
import dev.jorel.commandapi.arguments.StringArgument;
import dev.xcrafttm.xcvelocitytools.config.PluginConfig;
import dev.xcrafttm.xcvelocitytools.config.TextFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import net.kyori.adventure.text.Component;

public final class SendCommand {

    private SendCommand() {
    }

    public static CommandAPICommand build(ProxyServer server, PluginConfig.SendSection config, TextFormat format) {
        Component usage = format.parse(config.usage);
        Component notOnServer = format.parse(config.notOnServer);

        return new CommandAPICommand("send")
            .withPermission("xcvelocitytools.command.send")
            .withOptionalArguments(
                new StringArgument("selector").replaceSuggestions(
                    ArgumentSuggestions.strings(info -> {
                        List<String> suggestions = new ArrayList<>();
                        suggestions.add("all");
                        suggestions.add("current");
                        server.getAllServers().forEach(s -> suggestions.add(s.getServerInfo().getName()));
                        server.getAllPlayers().forEach(p -> suggestions.add(p.getUsername()));
                        return suggestions.toArray(String[]::new);
                    })
                ),
                new StringArgument("target").replaceSuggestions(
                    ArgumentSuggestions.strings(info -> server.getAllServers().stream()
                        .map(s -> s.getServerInfo().getName())
                        .toArray(String[]::new))
                )
            )
            .executes((source, args) -> {
                String selector = (String) args.get("selector");
                String targetName = (String) args.get("target");
                if (selector == null || targetName == null) {
                    source.sendMessage(usage);
                    return;
                }

                Optional<RegisteredServer> destinationOpt = server.getServer(targetName);
                if (destinationOpt.isEmpty()) {
                    source.sendMessage(format.formatStrings(config.targetNotFound, Map.of("target", targetName)));
                    return;
                }

                RegisteredServer destination = destinationOpt.get();
                Collection<Player> recipients;
                String normalizedSelector = selector.toLowerCase(Locale.ROOT);

                if (normalizedSelector.equals("all")) {
                    recipients = server.getAllPlayers();
                } else if (normalizedSelector.equals("current")) {
                    if (!(source instanceof Player senderPlayer)) {
                        source.sendMessage(notOnServer);
                        return;
                    }
                    Optional<ServerConnection> current = senderPlayer.getCurrentServer();
                    if (current.isEmpty()) {
                        source.sendMessage(notOnServer);
                        return;
                    }
                    recipients = current.get().getServer().getPlayersConnected();
                } else {
                    Optional<RegisteredServer> sourceServer = server.getServer(selector);
                    if (sourceServer.isPresent()) {
                        recipients = sourceServer.get().getPlayersConnected();
                    } else {
                        Optional<Player> targetPlayer = server.getPlayer(selector);
                        if (targetPlayer.isEmpty()) {
                            source.sendMessage(format.formatStrings(config.targetNotFound, Map.of("target", selector)));
                            return;
                        }
                        recipients = List.of(targetPlayer.get());
                    }
                }

                String senderName = source instanceof Player senderPlayer
                    ? senderPlayer.getUsername()
                    : config.consoleName;
                Component notice = config.transferredNotice != null && !config.transferredNotice.isEmpty()
                    ? format.formatStrings(
                        config.transferredNotice,
                        Map.of("target", destination.getServerInfo().getName(), "sender", senderName)
                    )
                    : null;

                int count = 0;
                for (Player recipient : recipients) {
                    recipient.createConnectionRequest(destination).fireAndForget();
                    if (notice != null) {
                        recipient.sendMessage(notice);
                    }
                    count++;
                }

                source.sendMessage(format.formatStrings(
                    config.summary,
                    Map.of("count", Integer.toString(count), "target", destination.getServerInfo().getName())
                ));
            });
    }
}
