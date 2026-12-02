package io.turbo.antiAFKZS.command;

import io.turbo.antiAFKZS.AntiAFK;
import io.turbo.antiAFKZS.AntiAFKService;
import io.turbo.antiAFKZS.config.Config;
import io.turbo.antiAFKZS.config.types.IgnoredPlayer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.Permission;
import org.incendo.cloud.paper.util.sender.Source;

import java.time.Duration;
import java.util.Collection;

@Command("antiafk")
public class AntiAFKCommand {
    public static Component PREFIX = AntiAFK.mini.deserialize("<green><bold>ANTIAFK</bold></green>");

    public Component mini(String message) {
        return AntiAFK.mini.deserialize(message);
    }

    public Component prefixed(String message) {
         return PREFIX.appendSpace().append(AntiAFK.mini.deserialize("<white><!bold>" + message + "</white>"));
    }

    @Command("reload")
    @Permission("antiafk.reload")
    public void reload(Source source) {
        Config.i().reload();
        Config.i().save();
        source.source().sendMessage(
               prefixed("Reloaded AntiAFK Config!")
        );
    }

    @Command("list")
    @Permission("antiafk.list")
    public void list(Source source) {
        source.source().sendMessage(prefixed("Indexing all online players..."));

        Component result = mini("<blue>Players</blue>:");

        for (Player player : Bukkit.getOnlinePlayers()) {
            long minutes = Duration.ofMillis(
                    System.currentTimeMillis() - AntiAFKService.instance.timer(player)
            ).toMinutes();

            boolean ignored = Config.i().getIgnoredPlayers().contains(IgnoredPlayer.of(player.getName()));

            String message = ignored ? "<newline>Player <name> - AFK Time spent: <minutes> (minutes) <yellow>(This player is Ignored from AntiAFK!)</yellow>"
                    : "<newline>Player <name> - AFK Time spent: <minutes> (minutes)";

            result = result.append(AntiAFK.mini.deserialize(
                    message,
                    Placeholder.unparsed("name", player.getName()),
                    Placeholder.unparsed("minutes", String.valueOf(minutes))
            ));
        }

        source.source().sendMessage(result);
    }
}
