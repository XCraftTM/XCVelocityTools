package dev.xcrafttm.xcvelocitytools.feature;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.velocitypowered.api.network.ProtocolVersion;
import dev.xcrafttm.xcvelocitytools.config.PluginConfig;
import dev.xcrafttm.xcvelocitytools.config.TextFormat;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.slf4j.LoggerFactory;

class FeatureLogicTest {

    @Test
    void encodesBrandPayloadForModernAndLegacyProtocols() {
        byte[] modern = BrandService.encodeBrandPayload("XC Labs", ProtocolVersion.MINECRAFT_1_21_4);
        assertEquals(7, modern[0]);
        assertEquals("XC Labs", new String(modern, 1, modern.length - 1, StandardCharsets.UTF_8));

        byte[] pre18 = BrandService.encodeBrandPayload("XC Labs", ProtocolVersion.MINECRAFT_1_7_6);
        assertArrayEquals("XC Labs".getBytes(StandardCharsets.UTF_8), pre18);
    }

    @Test
    void hostnameGuardEvaluatesAllowlistDenylistAndBypass() {
        PluginConfig.HostnameGuardSection cfg = new PluginConfig.HostnameGuardSection();
        cfg.mode = PluginConfig.FilterMode.ALLOWLIST;
        cfg.hostnames = List.of("xcrafttm.dev", "*.xcrafttm.dev");
        cfg.bypassIps = List.of("10.0.*");
        cfg.blockLocalhost = true;

        HostnameGuardListener guard = new HostnameGuardListener(
            LoggerFactory.getLogger("test"),
            cfg,
            TextFormat.MINIMESSAGE
        );

        assertFalse(guard.evaluate("xcrafttm.dev", "1.2.3.4"));
        assertFalse(guard.evaluate("PLAY.XCRAFTTM.DEV", "1.2.3.4"));
        assertTrue(guard.evaluate("direct.ip.invalid", "1.2.3.4"));
        assertTrue(guard.evaluate("localhost", "1.2.3.4"));
        assertFalse(guard.evaluate("direct.ip.invalid", "10.0.0.5"));
        assertEquals("xcrafttm.dev", HostnameGuardListener.normalizeHost("xcrafttm.dev.\0FML2\0"));
    }

    @Test
    void protocolGuardBlocksVersionsAndRanges() {
        PluginConfig.ProtocolGuardSection cfg = new PluginConfig.ProtocolGuardSection();
        cfg.mode = PluginConfig.FilterMode.DENYLIST;
        cfg.minVersion = "1.8";
        cfg.maxVersion = "LATEST";
        cfg.versions = List.of("1.12.2");

        ProtocolGuardListener guard = new ProtocolGuardListener(
            LoggerFactory.getLogger("test"),
            cfg,
            TextFormat.MINIMESSAGE
        );

        assertTrue(guard.isBlocked(ProtocolVersion.MINECRAFT_1_7_2));
        assertTrue(guard.isBlocked(ProtocolVersion.MINECRAFT_1_12_2));
        assertFalse(guard.isBlocked(ProtocolVersion.MINECRAFT_1_21_4));
    }

    @Test
    void logNoiseFilterMatchesConfiguredPatterns() {
        PluginConfig.LogFilterSection cfg = new PluginConfig.LogFilterSection();
        cfg.suppressInvalidProtocol = true;
        cfg.suppressLegacyPing = true;
        cfg.blockedSubstrings = List.of("noisy-scanner");

        LogNoiseFilter filter = new LogNoiseFilter();
        filter.update(cfg);

        assertTrue(filter.shouldSuppress("[initial connection] /1.2.3.4:12345 provided invalid protocol 99"));
        assertTrue(filter.shouldSuppress("/1.2.3.4:12345 is pinging the server with version legacy"));
        assertTrue(filter.shouldSuppress("Connection dropped from NOISY-SCANNER"));
        assertFalse(filter.shouldSuppress("Player XCraftTM has connected"));
    }

    @Test
    void configRoundTripsViaOkaeriYaml(@TempDir Path tempDir) {
        Path file = tempDir.resolve("config.yml");
        PluginConfig created = PluginConfig.loadFrom(file);
        created.brand.ping.text = "XC Labs";
        created.commands.hub.servers = List.of("Lobby");
        created.save();

        PluginConfig reloaded = PluginConfig.loadFrom(file);
        assertEquals("XC Labs", reloaded.brand.ping.text);
        assertEquals(List.of("Lobby"), reloaded.commands.hub.servers);
    }

    @Test
    void textFormatRendersPlaceholdersSafely() {
        String rendered = PlainTextComponentSerializer.plainText().serialize(
            TextFormat.MINIMESSAGE.formatStrings("<gold>{player}</gold> on <green>{server}</green>", Map.of("player", "<red>Steve", "server", "Lobby"))
        );
        assertEquals("<red>Steve on Lobby", rendered);
    }
}
