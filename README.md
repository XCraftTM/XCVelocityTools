# XCVelocityTools

Lightweight, modern proxy utility plugin for **Velocity 3.4+ and 4.x**, built purely against the official Velocity API with zero internal proxy reflection.

## Features

- **Commands** (powered by shaded [CommandAPI](https://github.com/CommandAPI/CommandAPI)):
  - `/xcvelocitytools` (`/xcvt`) — plugin info and `/xcvelocitytools reload`
  - `/alert <message>` — broadcast a proxy-wide announcement
  - `/find <player>` — locate a player's current backend server
  - `/send <player|server|all|current> <target>` — transfer players between backend servers (disabled by default to keep Velocity's built-in `/send`)
  - `/hub` (`/lobby`, configurable aliases) — send players to a configured hub server with cooldown and per-server restrictions
- **Brand Customizer**:
  - Customize server list ping brand (`ProxyPingEvent`)
  - Customize in-game F3 server brand (`minecraft:brand` / `MC|Brand` via official `Player#sendPluginMessage`), supporting `{server}` and `{proxy}` placeholders
- **Hostname Guard**:
  - Allowlist or denylist virtual hostnames on login and/or ping with wildcard (`*`), case-folding, localhost blocking, IP bypass list, and optional debug logging
- **Protocol Guard**:
  - Restrict joins and/or pings by minimum/maximum Minecraft version, explicit version list, or raw protocol numbers
- **Log Noise Filter**:
  - Clean Log4j2 filter to silence noisy legacy ping, invalid protocol, or custom console log patterns

## Permissions

| Permission | Description |
| --- | --- |
| `xcvelocitytools.admin.reload` | Run `/xcvelocitytools reload` |
| `xcvelocitytools.command.alert` | Run `/alert` |
| `xcvelocitytools.command.find` | Run `/find` |
| `xcvelocitytools.command.send` | Run `/send` |
| `xcvelocitytools.command.hub` | Run `/hub` (and configured aliases) |
| `xcvelocitytools.command.hub.bypass.<server>` | Bypass `blocked-servers` check for `/hub` |

## Configuration

Configuration is stored in `plugins/xc-velocity-tools/config.yml` and managed by shaded [Okaeri Configs](https://github.com/OkaeriPoland/okaeri-configs). Supported text formats: `MINIMESSAGE`, `LEGACY_AMPERSAND`, `LEGACY_SECTION`, and `GSON`.

## Building

```bash
./gradlew build
```

The shaded JAR is written to `build/libs/xc-velocity-tools-<version>.jar` (bytecode target: Java 17).

## License

Licensed under the [MIT License](LICENSE).
