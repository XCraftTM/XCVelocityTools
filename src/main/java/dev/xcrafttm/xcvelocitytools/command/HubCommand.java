package dev.xcrafttm.xcvelocitytools.command;

import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.ServerConnection;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import dev.jorel.commandapi.CommandAPICommand;
import dev.xcrafttm.xcvelocitytools.config.PluginConfig;
import dev.xcrafttm.xcvelocitytools.config.TextFormat;
import dev.xcrafttm.xcvelocitytools.util.CooldownTracker;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

public final class HubCommand {

    private HubCommand() {
    }

    public static CommandAPICommand build(
        ProxyServer server,
        PluginConfig.HubSection config,
        CooldownTracker cooldownTracker,
        Component cooldownMessage,
        TextFormat format
    ) {
        List<String> aliases = config.aliases.stream()
            .filter(a -> a != null && !a.isBlank())
            .toList();
        String primary = aliases.get(0);
        String[] extraAliases = aliases.size() > 1
            ? aliases.subList(1, aliases.size()).toArray(String[]::new)
            : new String[0];

        Set<String> blockedServers = new HashSet<>();
        if (config.blockedServers != null) {
            for (String blocked : config.blockedServers) {
                if (blocked != null && !blocked.isBlank()) {
                    blockedServers.add(blocked.toLowerCase(Locale.ROOT));
                }
            }
        }

        Component movedMessage = config.movedMessage != null && !config.movedMessage.isEmpty()
            ? format.parse(config.movedMessage)
            : null;
        Component alreadyOnHub = format.parse(config.alreadyOnHub);
        Component noHubAvailable = format.parse(config.noHubAvailable);
        Component blockedMessage = format.parse(config.blockedMessage);

        return new CommandAPICommand(primary)
            .withAliases(extraAliases)
            .withPermission("xcvelocitytools.command.hub")
            .executesConsole((console, args) -> {
                console.sendMessage(Component.text("Only players can run this command.", NamedTextColor.RED));
            })
            .executesPlayer((player, args) -> {
                String currentServerName = player.getCurrentServer()
                    .map(ServerConnection::getServerInfo)
                    .map(info -> info.getName())
                    .orElse(null);

                if (currentServerName != null
                    && blockedServers.contains(currentServerName.toLowerCase(Locale.ROOT))
                    && !player.hasPermission("xcvelocitytools.command.hub.bypass." + currentServerName)) {
                    player.sendMessage(blockedMessage);
                    return;
                }

                if (!cooldownTracker.tryAcquire(player.getUniqueId())) {
                    player.sendMessage(cooldownMessage);
                    return;
                }

                List<RegisteredServer> allHubs = new ArrayList<>();
                if (config.servers != null) {
                    for (String hubName : config.servers) {
                        server.getServer(hubName).ifPresent(allHubs::add);
                    }
                }

                if (allHubs.isEmpty()) {
                    player.sendMessage(noHubAvailable);
                    return;
                }

                List<RegisteredServer> candidates = allHubs.stream()
                    .filter(hub -> currentServerName == null || !hub.getServerInfo().getName().equalsIgnoreCase(currentServerName))
                    .toList();

                if (candidates.isEmpty()) {
                    player.sendMessage(alreadyOnHub);
                    return;
                }

                RegisteredServer destination = candidates.get(ThreadLocalRandom.current().nextInt(candidates.size()));
                player.createConnectionRequest(destination).fireAndForget();
                if (movedMessage != null) {
                    player.sendMessage(movedMessage);
                }
            });
    }
}
