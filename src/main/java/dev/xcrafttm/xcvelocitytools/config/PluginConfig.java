package dev.xcrafttm.xcvelocitytools.config;

import dev.xcrafttm.xcvelocitytools.BuildConfig;
import eu.okaeri.configs.ConfigManager;
import eu.okaeri.configs.OkaeriConfig;
import eu.okaeri.configs.annotation.Comment;
import eu.okaeri.configs.annotation.CustomKey;
import eu.okaeri.configs.yaml.snakeyaml.YamlSnakeYamlConfigurer;
import java.nio.file.Path;
import java.util.List;

public class PluginConfig extends OkaeriConfig {

    public enum FilterMode {
        ALLOWLIST,
        DENYLIST
    }

    public static PluginConfig loadFrom(Path path) {
        return ConfigManager.create(PluginConfig.class, it -> {
            it.configure(opt -> {
                opt.configurer(new YamlSnakeYamlConfigurer());
                opt.bindFile(path);
                opt.removeOrphans(false);
            });
            it.saveDefaults();
            it.load(true);
        });
    }

    @CustomKey("config-version")
    public String configVersion = BuildConfig.VERSION;

    @Comment("Text formatting engine for messages and MOTDs.")
    @Comment("Supported values: MINIMESSAGE, LEGACY_AMPERSAND, LEGACY_SECTION, GSON")
    @CustomKey("text-format")
    public TextFormat textFormat = TextFormat.MINIMESSAGE;

    @Comment("Proxy utility commands.")
    @CustomKey("commands")
    public CommandsSection commands = new CommandsSection();

    @Comment("Customizes the brand shown in the server list ping and in-game F3 debug screen.")
    @CustomKey("brand")
    public BrandSection brand = new BrandSection();

    @Comment("Restricts client Minecraft versions / protocol numbers on ping and/or join.")
    @CustomKey("protocol-guard")
    public ProtocolGuardSection protocolGuard = new ProtocolGuardSection();

    @Comment("Restricts which hostnames clients may use to ping or connect.")
    @CustomKey("hostname-guard")
    public HostnameGuardSection hostnameGuard = new HostnameGuardSection();

    @Comment("Suppresses noisy Velocity console messages via a Log4j2 filter.")
    @CustomKey("log-filter")
    public LogFilterSection logFilter = new LogFilterSection();

    public static class CommandsSection extends OkaeriConfig {

        @Comment("Cooldown between rate-limited command uses (e.g. /hub), in milliseconds.")
        @CustomKey("cooldown-ms")
        public long cooldownMs = 1000L;

        @CustomKey("cooldown-message")
        public String cooldownMessage = "<red>Please wait a moment before using this command again.";

        @CustomKey("alert")
        public AlertSection alert = new AlertSection();

        @CustomKey("find")
        public FindSection find = new FindSection();

        @CustomKey("send")
        public SendSection send = new SendSection();

        @CustomKey("hub")
        public HubSection hub = new HubSection();
    }

    public static class AlertSection extends OkaeriConfig {

        @CustomKey("enabled")
        public boolean enabled = true;

        @Comment("Placeholder: {message}")
        @CustomKey("format")
        public String format = "<dark_gray>[<dark_red>Alert<dark_gray>] <reset>{message}";

        @CustomKey("missing-message")
        public String missingMessage = "<red>Please provide a message to broadcast.";

        @CustomKey("no-players")
        public String noPlayers = "<red>No players are currently online on the proxy.";
    }

    public static class FindSection extends OkaeriConfig {

        @CustomKey("enabled")
        public boolean enabled = true;

        @CustomKey("missing-player")
        public String missingPlayer = "<red>Please specify a player name.";

        @Comment("Placeholders: {player}, {server}")
        @CustomKey("player-found")
        public String playerFound = "<gold>{player} <white>is currently on <gold>{server}<white>.";

        @Comment("Placeholder: {player}")
        @CustomKey("player-offline")
        public String playerOffline = "<gold>{player} <white>is not online.";
    }

    public static class SendSection extends OkaeriConfig {

        @Comment("Disabled by default so Velocity's built-in /send command stays active.")
        @CustomKey("enabled")
        public boolean enabled = false;

        @CustomKey("console-name")
        public String consoleName = "CONSOLE";

        @CustomKey("usage")
        public String usage = "<white>Usage: <gold>/send <player|server|all|current> <target>";

        @Comment("Placeholders: {target}, {sender}. Leave empty to disable.")
        @CustomKey("transferred-notice")
        public String transferredNotice = "<white>You were sent to <gold>{target} <white>by <gold>{sender}<white>.";

        @Comment("Placeholder: {target}")
        @CustomKey("target-not-found")
        public String targetNotFound = "<red>Could not find player or server <gold>{target}<red>.";

        @Comment("Placeholders: {count}, {target}")
        @CustomKey("summary")
        public String summary = "<green>Sending {count} player(s) to {target}.";

        @CustomKey("not-on-server")
        public String notOnServer = "<red>You are not connected to any backend server.";
    }

    public static class HubSection extends OkaeriConfig {

        @CustomKey("enabled")
        public boolean enabled = true;

        @CustomKey("aliases")
        public List<String> aliases = List.of("hub", "lobby");

        @CustomKey("servers")
        public List<String> servers = List.of("Lobby");

        @Comment("Leave empty to suppress confirmation message.")
        @CustomKey("moved-message")
        public String movedMessage = "<green>Connecting you to the hub...";

        @CustomKey("already-on-hub")
        public String alreadyOnHub = "<yellow>You are already connected to a hub server.";

        @CustomKey("no-hub-available")
        public String noHubAvailable = "<red>No hub server is currently available.";

        @CustomKey("blocked-message")
        public String blockedMessage = "<red>You cannot use this command on this server.";

        @Comment("Players with permission xcvelocitytools.command.hub.bypass.<server> can bypass this list.")
        @CustomKey("blocked-servers")
        public List<String> blockedServers = List.of();
    }

    public static class BrandSection extends OkaeriConfig {

        @CustomKey("ping")
        public PingBrandSection ping = new PingBrandSection();

        @CustomKey("in-game")
        public InGameBrandSection inGame = new InGameBrandSection();
    }

    public static class PingBrandSection extends OkaeriConfig {

        @CustomKey("enabled")
        public boolean enabled = true;

        @CustomKey("text")
        public String text = "MyNetwork";

        @Comment("If true, sets ping protocol to -1 so the custom text is always shown instead of the ping bars.")
        @CustomKey("force-show-version")
        public boolean forceShowVersion = false;
    }

    public static class InGameBrandSection extends OkaeriConfig {

        @CustomKey("enabled")
        public boolean enabled = true;

        @Comment("Placeholders: {server} (current backend server name), {proxy} (Velocity version).")
        @CustomKey("text")
        public String text = "MyNetwork ({server})";

        @Comment("Delay in milliseconds after ServerPostConnectEvent before sending minecraft:brand.")
        @CustomKey("delay-ms")
        public long delayMs = 100L;
    }

    public static class ProtocolGuardSection extends OkaeriConfig {

        @CustomKey("block-join")
        public boolean blockJoin = false;

        @CustomKey("block-ping")
        public boolean blockPing = false;

        @Comment("DENYLIST blocks listed versions/protocols; ALLOWLIST allows only listed versions/protocols.")
        @CustomKey("mode")
        public FilterMode mode = FilterMode.DENYLIST;

        @Comment("Lowest allowed Minecraft version (e.g. 1.20.4) or OLDEST.")
        @CustomKey("min-version")
        public String minVersion = "OLDEST";

        @Comment("Highest allowed Minecraft version (e.g. 1.21.11) or LATEST.")
        @CustomKey("max-version")
        public String maxVersion = "LATEST";

        @Comment("Explicit Minecraft version strings (e.g. 1.7.2, 1.8.9, 1.21.4).")
        @CustomKey("versions")
        public List<String> versions = List.of("1.7.2");

        @Comment("Explicit numeric protocol IDs (e.g. 47 for 1.8.x).")
        @CustomKey("protocols")
        public List<Integer> protocols = List.of();

        @CustomKey("kick-message")
        public String kickMessage = "<red>Your Minecraft version is not supported on this server.";

        @CustomKey("ping-brand")
        public String pingBrand = "Unsupported version";

        @Comment("Leave empty to keep the normal MOTD.")
        @CustomKey("ping-motd")
        public String pingMotd = "<red>Unsupported Minecraft version!";
    }

    public static class HostnameGuardSection extends OkaeriConfig {

        @CustomKey("block-join")
        public boolean blockJoin = false;

        @CustomKey("block-ping")
        public boolean blockPing = false;

        @Comment("ALLOWLIST permits only listed hostnames; DENYLIST blocks listed hostnames.")
        @CustomKey("mode")
        public FilterMode mode = FilterMode.ALLOWLIST;

        @CustomKey("ignore-case")
        public boolean ignoreCase = true;

        @CustomKey("block-localhost")
        public boolean blockLocalhost = false;

        @Comment("Supports wildcards (*) and single-character (?).")
        @CustomKey("hostnames")
        public List<String> hostnames = List.of("play.example.com", "*.example.com");

        @Comment("Client IP patterns that bypass hostname checks.")
        @CustomKey("bypass-ips")
        public List<String> bypassIps = List.of();

        @CustomKey("kick-message")
        public String kickMessage = "<red>Direct IP connections are not allowed.\n<gray>Please connect using our domain.";

        @CustomKey("debug")
        public boolean debug = false;

        @CustomKey("log-blocked-only")
        public boolean logBlockedOnly = false;
    }

    public static class LogFilterSection extends OkaeriConfig {

        @Comment("Suppresses Velocity's '... provided invalid protocol ...' console messages.")
        @CustomKey("suppress-invalid-protocol")
        public boolean suppressInvalidProtocol = true;

        @Comment("Suppresses legacy server list ping console messages.")
        @CustomKey("suppress-legacy-ping")
        public boolean suppressLegacyPing = true;

        @Comment("Optional case-insensitive substrings to suppress from Velocity logs.")
        @CustomKey("blocked-substrings")
        public List<String> blockedSubstrings = List.of();
    }
}
