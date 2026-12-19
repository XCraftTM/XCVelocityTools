package dev.xcrafttm.xcvelocitytools;

import com.google.inject.Inject;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.event.proxy.ProxyShutdownEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.proxy.ProxyServer;
import dev.xcrafttm.xcvelocitytools.command.AdminCommand;
import dev.xcrafttm.xcvelocitytools.command.AlertCommand;
import dev.xcrafttm.xcvelocitytools.command.CommandRegistry;
import dev.xcrafttm.xcvelocitytools.command.FindCommand;
import dev.xcrafttm.xcvelocitytools.command.HubCommand;
import dev.xcrafttm.xcvelocitytools.command.SendCommand;
import dev.xcrafttm.xcvelocitytools.config.PluginConfig;
import dev.xcrafttm.xcvelocitytools.config.TextFormat;
import dev.xcrafttm.xcvelocitytools.feature.BrandService;
import dev.xcrafttm.xcvelocitytools.feature.HostnameGuardListener;
import dev.xcrafttm.xcvelocitytools.feature.LogNoiseFilter;
import dev.xcrafttm.xcvelocitytools.feature.ProtocolGuardListener;
import dev.xcrafttm.xcvelocitytools.util.CooldownTracker;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.text.Component;
import org.slf4j.Logger;

@Plugin(
    id = "xc-velocity-tools",
    name = "XCVelocityTools",
    version = BuildConfig.VERSION,
    description = "Lightweight Velocity proxy utility plugin",
    url = "https://github.com/XCraftTM/XCVelocityTools",
    authors = {"XCraftTM"}
)
public final class XCVelocityToolsPlugin {

    private final ProxyServer server;
    private final Path dataDirectory;
    private final Logger logger;
    private final CommandRegistry commandRegistry;
    private final LogNoiseFilter logNoiseFilter = new LogNoiseFilter();
    private final List<Object> activeListeners = new ArrayList<>();

    @Inject
    public XCVelocityToolsPlugin(ProxyServer server, @DataDirectory Path dataDirectory, Logger logger) {
        this.server = server;
        this.dataDirectory = dataDirectory;
        this.logger = logger;
        this.commandRegistry = new CommandRegistry(server, this);
        this.commandRegistry.load();
    }

    @Subscribe
    public void onProxyInitialize(ProxyInitializeEvent event) {
        this.commandRegistry.enable();
        this.logNoiseFilter.attach(this.logger);
        this.reload();
    }

    @Subscribe
    public void onProxyShutdown(ProxyShutdownEvent event) {
        this.unregisterListeners();
        this.logNoiseFilter.detach();
        this.commandRegistry.disable();
    }

    public void reload() {
        this.commandRegistry.unregisterAll();
        this.unregisterListeners();

        PluginConfig config = PluginConfig.loadFrom(this.dataDirectory.resolve("config.yml"));
        if (!BuildConfig.VERSION.equals(config.configVersion)) {
            config.configVersion = BuildConfig.VERSION;
            config.save();
        }

        TextFormat format = config.textFormat != null ? config.textFormat : TextFormat.MINIMESSAGE;
        CooldownTracker cooldownTracker = new CooldownTracker(config.commands.cooldownMs);
        Component cooldownMessage = format.parse(config.commands.cooldownMessage);

        this.commandRegistry.register(AdminCommand.build(this));

        if (config.commands.alert.enabled) {
            this.commandRegistry.register(AlertCommand.build(this.server, config.commands.alert, format));
        }
        if (config.commands.find.enabled) {
            this.commandRegistry.register(FindCommand.build(this.server, config.commands.find, format));
        }
        if (config.commands.send.enabled) {
            this.commandRegistry.register(SendCommand.build(this.server, config.commands.send, format));
        }
        if (config.commands.hub.enabled
            && config.commands.hub.aliases != null
            && config.commands.hub.aliases.stream().anyMatch(a -> a != null && !a.isBlank())) {
            this.commandRegistry.register(
                HubCommand.build(this.server, config.commands.hub, cooldownTracker, cooldownMessage, format)
            );
        }

        if (config.brand.ping.enabled || config.brand.inGame.enabled) {
            this.registerListener(new BrandService(this, this.server, config.brand));
        }
        if (config.hostnameGuard.blockJoin || config.hostnameGuard.blockPing) {
            this.registerListener(new HostnameGuardListener(this.logger, config.hostnameGuard, format));
        }
        if (config.protocolGuard.blockJoin || config.protocolGuard.blockPing) {
            this.registerListener(new ProtocolGuardListener(this.logger, config.protocolGuard, format));
        }

        this.logNoiseFilter.update(config.logFilter);
    }

    private void registerListener(Object listener) {
        this.server.getEventManager().register(this, listener);
        this.activeListeners.add(listener);
    }

    private void unregisterListeners() {
        for (Object listener : this.activeListeners) {
            this.server.getEventManager().unregisterListener(this, listener);
        }
        this.activeListeners.clear();
    }
}
