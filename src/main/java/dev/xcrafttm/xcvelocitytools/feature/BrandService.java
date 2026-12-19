package dev.xcrafttm.xcvelocitytools.feature;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.player.ServerPostConnectEvent;
import com.velocitypowered.api.event.proxy.ProxyPingEvent;
import com.velocitypowered.api.network.ProtocolVersion;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.messages.ChannelIdentifier;
import com.velocitypowered.api.proxy.messages.LegacyChannelIdentifier;
import com.velocitypowered.api.proxy.messages.MinecraftChannelIdentifier;
import com.velocitypowered.api.proxy.server.ServerPing;
import dev.xcrafttm.xcvelocitytools.config.PluginConfig;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

public final class BrandService {

    private static final ChannelIdentifier MODERN_BRAND_CHANNEL = MinecraftChannelIdentifier.create("minecraft", "brand");
    private static final ChannelIdentifier LEGACY_BRAND_CHANNEL = new LegacyChannelIdentifier("MC|Brand");

    private final Object plugin;
    private final ProxyServer server;
    private final PluginConfig.BrandSection config;

    public BrandService(Object plugin, ProxyServer server, PluginConfig.BrandSection config) {
        this.plugin = plugin;
        this.server = server;
        this.config = config;
    }

    @Subscribe
    public void onProxyPing(ProxyPingEvent event) {
        if (!this.config.ping.enabled) {
            return;
        }

        ServerPing ping = event.getPing();
        int protocol = this.config.ping.forceShowVersion ? -1 : ping.getVersion().getProtocol();
        event.setPing(
            ping.asBuilder()
                .version(new ServerPing.Version(protocol, this.config.ping.text))
                .build()
        );
    }

    @Subscribe
    public void onServerPostConnect(ServerPostConnectEvent event) {
        if (!this.config.inGame.enabled) {
            return;
        }

        Player player = event.getPlayer();
        long delayMs = Math.max(0L, this.config.inGame.delayMs);
        Runnable sendTask = () -> this.sendBrand(player);

        if (delayMs == 0L) {
            sendTask.run();
        } else {
            this.server.getScheduler()
                .buildTask(this.plugin, sendTask)
                .delay(delayMs, TimeUnit.MILLISECONDS)
                .schedule();
        }
    }

    private void sendBrand(Player player) {
        if (!player.isActive()) {
            return;
        }

        String serverName = player.getCurrentServer()
            .map(conn -> conn.getServerInfo().getName())
            .orElse("");
        String proxyVersion = this.server.getVersion().getName() + " " + this.server.getVersion().getVersion();
        String resolvedBrand = this.config.inGame.text
            .replace("{server}", serverName)
            .replace("{proxy}", proxyVersion);

        ProtocolVersion protocol = player.getProtocolVersion();
        ChannelIdentifier channel = protocol.compareTo(ProtocolVersion.MINECRAFT_1_13) >= 0
            ? MODERN_BRAND_CHANNEL
            : LEGACY_BRAND_CHANNEL;

        player.sendPluginMessage(channel, encodeBrandPayload(resolvedBrand, protocol));
    }

    public static byte[] encodeBrandPayload(String brand, ProtocolVersion protocol) {
        byte[] utf8 = brand.getBytes(StandardCharsets.UTF_8);
        if (protocol.compareTo(ProtocolVersion.MINECRAFT_1_8) < 0) {
            return utf8;
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream(utf8.length + 5);
        int value = utf8.length;
        while ((value & ~0x7F) != 0) {
            out.write((value & 0x7F) | 0x80);
            value >>>= 7;
        }
        out.write(value);
        out.writeBytes(utf8);
        return out.toByteArray();
    }
}
