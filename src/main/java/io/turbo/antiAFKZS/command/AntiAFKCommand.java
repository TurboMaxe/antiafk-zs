package io.turbo.antiAFKZS.command;

import io.turbo.antiAFKZS.AntiAFK;
import io.turbo.antiAFKZS.AntiAFKService;
import io.turbo.antiAFKZS.config.Config;
import io.turbo.antiAFKZS.config.types.IgnoredPlayer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.Permission;
import org.incendo.cloud.paper.util.sender.Source;

import java.time.Duration;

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
        Component message = Component.text("<blue>Players</blue>:");
        Component result = null;
        source.source().sendMessage(prefixed("Indexing all online players..."));
        for (Player player : Bukkit.getOnlinePlayers()) {
           Long timeSpentForPlayer = Duration.ofMillis(System.currentTimeMillis() - AntiAFKService.instance.timer(player)).toMinutes();
           if (Config.i().getIgnoredPlayers().contains(IgnoredPlayer.of(player.getName()))) {
               result = message.append(mini("<newline>Player %s - AFK Time spent: %d (minutes) <yellow>(This player is Ignored from AntiAFK!)</yellow>".formatted(player.getName(), timeSpentForPlayer)));
               continue;
           }
            result = message.append(mini("<newline>Player %s - AFK Time spent: %d (minutes)".formatted(player.getName(), timeSpentForPlayer)));
        }
        if (result != null) source.source().sendMessage(result);
    }
}
