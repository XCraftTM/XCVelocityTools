package dev.xcrafttm.xcvelocitytools.feature;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.PreLoginEvent;
import com.velocitypowered.api.event.proxy.ProxyPingEvent;
import com.velocitypowered.api.network.ProtocolVersion;
import com.velocitypowered.api.proxy.server.ServerPing;
import dev.xcrafttm.xcvelocitytools.config.PluginConfig;
import dev.xcrafttm.xcvelocitytools.config.TextFormat;
import dev.xcrafttm.xcvelocitytools.util.ProtocolVersions;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import net.kyori.adventure.text.Component;
import org.slf4j.Logger;

public final class ProtocolGuardListener {

    private final PluginConfig.ProtocolGuardSection config;
    private final ProtocolVersion minVersion;
    private final ProtocolVersion maxVersion;
    private final Set<ProtocolVersion> listedVersions;
    private final Set<Integer> listedProtocols;
    private final Component kickComponent;
    private final Component pingMotdComponent;

    public ProtocolGuardListener(Logger logger, PluginConfig.ProtocolGuardSection config, TextFormat format) {
        this.config = config;
        this.minVersion = ProtocolVersions.resolve(config.minVersion).orElseGet(() -> {
            logger.warn("[ProtocolGuard] Unknown min-version '{}', falling back to OLDEST.", config.minVersion);
            return ProtocolVersion.MINIMUM_VERSION;
        });
        this.maxVersion = ProtocolVersions.resolve(config.maxVersion).orElseGet(() -> {
            logger.warn("[ProtocolGuard] Unknown max-version '{}', falling back to LATEST.", config.maxVersion);
            return ProtocolVersion.MAXIMUM_VERSION;
        });

        this.listedVersions = EnumSet.noneOf(ProtocolVersion.class);
        if (config.versions != null) {
            for (String entry : config.versions) {
                Optional<ProtocolVersion> resolved = ProtocolVersions.resolve(entry);
                if (resolved.isPresent()) {
                    this.listedVersions.add(resolved.get());
                } else {
                    logger.warn("[ProtocolGuard] Ignoring unknown version '{}' in protocol-guard.versions.", entry);
                }
            }
        }

        this.listedProtocols = config.protocols != null ? new HashSet<>(config.protocols) : Set.of();
        this.kickComponent = format.parse(config.kickMessage);
        this.pingMotdComponent = config.pingMotd != null && !config.pingMotd.isEmpty()
            ? format.parse(config.pingMotd)
            : null;
    }

    @Subscribe(priority = 16383)
    public void onPreLogin(PreLoginEvent event) {
        if (!this.config.blockJoin) {
            return;
        }
        if (this.isBlocked(event.getConnection().getProtocolVersion())) {
            event.setResult(PreLoginEvent.PreLoginComponentResult.denied(this.kickComponent));
        }
    }

    @Subscribe(priority = Short.MIN_VALUE + 1)
    public void onProxyPing(ProxyPingEvent event) {
        if (!this.config.blockPing) {
            return;
        }
        ProtocolVersion version = event.getConnection().getProtocolVersion();
        if (!this.isBlocked(version)) {
            return;
        }

        ServerPing.Builder builder = event.getPing().asBuilder()
            .version(new ServerPing.Version(version.getProtocol() + 1, this.config.pingBrand));
        if (this.pingMotdComponent != null) {
            builder.description(this.pingMotdComponent);
        }
        event.setPing(builder.build());
    }

    boolean isBlocked(ProtocolVersion version) {
        if (version == null || version.isUnknown()) {
            return false;
        }

        if (version.compareTo(this.minVersion) < 0 || version.compareTo(this.maxVersion) > 0) {
            return true;
        }

        boolean inList = this.listedVersions.contains(version) || this.listedProtocols.contains(version.getProtocol());
        PluginConfig.FilterMode mode = this.config.mode != null ? this.config.mode : PluginConfig.FilterMode.DENYLIST;
        return mode == PluginConfig.FilterMode.ALLOWLIST ? !inList : inList;
    }
}
