package dev.xcrafttm.xcvelocitytools.feature;

import com.velocitypowered.api.event.ResultedEvent;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.PreLoginEvent;
import com.velocitypowered.api.event.proxy.ProxyPingEvent;
import com.velocitypowered.api.proxy.InboundConnection;
import dev.xcrafttm.xcvelocitytools.config.PluginConfig;
import dev.xcrafttm.xcvelocitytools.config.TextFormat;
import dev.xcrafttm.xcvelocitytools.util.WildcardMatcher;
import java.net.InetSocketAddress;
import java.util.List;
import java.util.regex.Pattern;
import net.kyori.adventure.text.Component;
import org.slf4j.Logger;

public final class HostnameGuardListener {

    private final Logger logger;
    private final PluginConfig.HostnameGuardSection config;
    private final List<Pattern> hostnamePatterns;
    private final List<Pattern> bypassIpPatterns;
    private final Component kickComponent;

    public HostnameGuardListener(Logger logger, PluginConfig.HostnameGuardSection config, TextFormat format) {
        this.logger = logger;
        this.config = config;
        this.hostnamePatterns = WildcardMatcher.compileAll(config.hostnames, config.ignoreCase);
        this.bypassIpPatterns = WildcardMatcher.compileAll(config.bypassIps, true);
        this.kickComponent = format.parse(config.kickMessage);
    }

    @Subscribe(priority = Short.MAX_VALUE - 1)
    public void onPreLogin(PreLoginEvent event) {
        if (!this.config.blockJoin) {
            return;
        }
        if (this.shouldBlock(event.getConnection(), "join")) {
            event.setResult(PreLoginEvent.PreLoginComponentResult.denied(this.kickComponent));
        }
    }

    @Subscribe(priority = Short.MAX_VALUE - 1)
    public void onProxyPing(ProxyPingEvent event) {
        if (!this.config.blockPing) {
            return;
        }
        if (this.shouldBlock(event.getConnection(), "ping")) {
            event.setResult(ResultedEvent.GenericResult.denied());
        }
    }

    private boolean shouldBlock(InboundConnection connection, String phase) {
        InetSocketAddress remoteAddress = connection.getRemoteAddress();
        String clientIp = remoteAddress.getAddress() != null
            ? remoteAddress.getAddress().getHostAddress()
            : remoteAddress.getHostString();

        String rawHost = connection.getVirtualHost()
            .map(InetSocketAddress::getHostString)
            .orElse("");
        String host = normalizeHost(rawHost);

        boolean blocked = this.evaluate(host, clientIp);
        if (this.config.debug && (!this.config.logBlockedOnly || blocked)) {
            this.logger.info(
                "[HostnameGuard] {} {} via '{}' -> {}",
                clientIp,
                phase,
                host,
                blocked ? "BLOCKED" : "ALLOWED"
            );
        }
        return blocked;
    }

    boolean evaluate(String host, String clientIp) {
        if (WildcardMatcher.matchesAny(this.bypassIpPatterns, clientIp)) {
            return false;
        }

        if (this.config.blockLocalhost && isLocalhost(host)) {
            return true;
        }

        boolean matched = WildcardMatcher.matchesAny(this.hostnamePatterns, host);
        PluginConfig.FilterMode mode = this.config.mode != null ? this.config.mode : PluginConfig.FilterMode.ALLOWLIST;
        return mode == PluginConfig.FilterMode.ALLOWLIST ? !matched : matched;
    }

    static String normalizeHost(String rawHost) {
        if (rawHost == null || rawHost.isEmpty()) {
            return "";
        }
        String host = rawHost;
        int nulIdx = host.indexOf('\0');
        if (nulIdx >= 0) {
            host = host.substring(0, nulIdx);
        }
        while (host.endsWith(".")) {
            host = host.substring(0, host.length() - 1);
        }
        return host.trim();
    }

    private static boolean isLocalhost(String host) {
        return host.equalsIgnoreCase("localhost")
            || host.startsWith("127.")
            || host.equals("::1")
            || host.equals("0:0:0:0:0:0:0:1");
    }
}
