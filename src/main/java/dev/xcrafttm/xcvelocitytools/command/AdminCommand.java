package dev.xcrafttm.xcvelocitytools.command;

import com.velocitypowered.api.command.CommandSource;
import dev.jorel.commandapi.CommandAPICommand;
import dev.xcrafttm.xcvelocitytools.BuildConfig;
import dev.xcrafttm.xcvelocitytools.XCVelocityToolsPlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

public final class AdminCommand {

    private static final String RELOAD_PERMISSION = "xcvelocitytools.admin.reload";

    private AdminCommand() {
    }

    public static CommandAPICommand build(XCVelocityToolsPlugin plugin) {
        return new CommandAPICommand("xcvelocitytools")
            .withAliases("xcvt")
            .withSubcommand(
                new CommandAPICommand("reload")
                    .withPermission(RELOAD_PERMISSION)
                    .executes((source, args) -> {
                        plugin.reload();
                        source.sendMessage(Component.text("XCVelocityTools configuration reloaded.", NamedTextColor.GREEN));
                    })
            )
            .withSubcommand(
                new CommandAPICommand("info")
                    .executes((source, args) -> {
                        sendInfo(source);
                    })
            )
            .executes((source, args) -> {
                sendInfo(source);
            });
    }

    private static void sendInfo(CommandSource source) {
        source.sendMessage(Component.text("XCVelocityTools v" + BuildConfig.VERSION, NamedTextColor.GOLD));
        if (source.hasPermission(RELOAD_PERMISSION)) {
            source.sendMessage(Component.textOfChildren(
                Component.text("  /xcvelocitytools reload", NamedTextColor.GREEN),
                Component.text(" - ", NamedTextColor.DARK_GRAY),
                Component.text("Reload config.yml and modules", NamedTextColor.GRAY)
            ));
        }
    }
}
