package dev.xcrafttm.xcvelocitytools.command;

import com.velocitypowered.api.command.CommandMeta;
import com.velocitypowered.api.proxy.ProxyServer;
import dev.jorel.commandapi.CommandAPI;
import dev.jorel.commandapi.CommandAPICommand;
import dev.jorel.commandapi.CommandAPIVelocityConfig;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class CommandRegistry {

    private final ProxyServer server;
    private final Object plugin;
    private final Set<String> registeredNames = new LinkedHashSet<>();

    public CommandRegistry(ProxyServer server, Object plugin) {
        this.server = server;
        this.plugin = plugin;
    }

    public void load() {
        CommandAPI.onLoad(new CommandAPIVelocityConfig(this.server, this.plugin).silentLogs(true));
    }

    public void enable() {
        CommandAPI.onEnable();
    }

    public void disable() {
        this.unregisterAll();
        CommandAPI.onDisable();
    }

    public void register(CommandAPICommand command) {
        List<String> names = new ArrayList<>();
        names.add(command.getName());
        for (String alias : command.getAliases()) {
            if (!alias.equalsIgnoreCase(command.getName())) {
                names.add(alias);
            }
        }

        for (String name : names) {
            CommandMeta existing = this.server.getCommandManager().getCommandMeta(name);
            if (existing != null) {
                this.server.getCommandManager().unregister(name);
            }
            CommandAPI.unregister(name, true);
        }

        command.register(this.plugin);
        this.registeredNames.addAll(names);
    }

    public void unregisterAll() {
        for (String name : this.registeredNames) {
            CommandAPI.unregister(name, true);
        }
        this.registeredNames.clear();
    }
}
