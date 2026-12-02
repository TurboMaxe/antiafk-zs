package io.turbo.antiAFKZS;

import io.papermc.paper.event.player.AsyncChatEvent;
import io.turbo.antiAFKZS.cache.Cache;
import io.turbo.antiAFKZS.config.Config;
import io.turbo.antiAFKZS.config.types.IgnoredPlayer;
import io.turbo.antiAFKZS.config.types.TimerLength;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.persistence.PersistentDataType;

import java.util.HashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class AntiAFKService implements Listener {
    public static final AntiAFKService instance = new AntiAFKService();
    private final NamespacedKey timerLengthKey = new NamespacedKey("antiafk", "timer");
    private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor(runnable -> {
        Thread thread = new Thread(runnable, "AntiAFK Timer Thread");
        thread.setDaemon(true);
        return thread;
    });
    private static final HashMap<Player, Long> recentlyMovedPlayers = new HashMap<>();

    private AntiAFKService() {}

    public boolean ignored(Player player) {
        return Cache.instance.contains(player);
    }

    public Long timer(Player player) {
        Long time = player.getPersistentDataContainer().get(timerLengthKey, PersistentDataType.LONG);
        if (recentlyMovedPlayers.containsKey(player)) return recentlyMovedPlayers.get(player);
        if (time == null) {
            return System.currentTimeMillis();
        } else {
            return time;
        }
    }

    public void configure() {
        final TimerLength info = Config.i().afkLength;
        executor.scheduleAtFixedRate(() -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                Long timeMoved = timer(player);
                if (Config.i().getIgnoredPlayers().contains(IgnoredPlayer.of(player.getName()))) continue;
                if (recentlyMovedPlayers.containsKey(player)) continue;
                if (System.currentTimeMillis() - timeMoved > info.asMillis()) {
                    handleAFKPlayer(player);
                }
            }
        }, 1, info.value(), info.unit());
    }

    public void handleAFKPlayer(Player player) {
        Bukkit.getScheduler().runTask(AntiAFK.getInstance(), _ -> {
            player.kick(Component.text("Suspected AFK Farming."));
            Bukkit.getConsoleSender().sendMessage("Player %s may be afk-farming. They have been kicked.", player.getName());
        });
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void on(PlayerJoinEvent event) {
        if (Cache.instance.contains(event.getPlayer())) return;
        Player player = event.getPlayer();
        Cache.instance.put(player.getUniqueId(), player);
        event.getPlayer().getPersistentDataContainer().set(timerLengthKey, PersistentDataType.LONG, System.currentTimeMillis());
    }


    @EventHandler(priority = EventPriority.HIGH)
    public void on(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        event.getPlayer().getPersistentDataContainer().set(timerLengthKey, PersistentDataType.LONG, 0L);
        if (Cache.instance.contains(player)) Cache.instance.remove(player.getUniqueId(), player);
        recentlyMovedPlayers.remove(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void on(PlayerMoveEvent event) {
        if (!Cache.instance.contains(event.getPlayer())) return;
        if (ignored(event.getPlayer())) return;
        if (!event.hasChangedOrientation() && !event.hasExplicitlyChangedPosition() && !event.hasExplicitlyChangedBlock())
            return;
        if (timer(event.getPlayer()) == System.currentTimeMillis()) return;

        if (event.getPlayer().isInWaterOrBubbleColumn()) {
            Bukkit.getConsoleSender().sendMessage(
                    AntiAFK.mini.deserialize("Player <name> may be afk farming in a bubble column.")
                            .replaceText(b -> b.match("<name>").replacement(event.getPlayer().name())
                            ));
            return;
        }
        recentlyMovedPlayers.put(event.getPlayer(), System.currentTimeMillis());
        executor.schedule(() -> {
            recentlyMovedPlayers.remove(event.getPlayer());
        }, 30, TimeUnit.MINUTES);

        event.getPlayer().getPersistentDataContainer().set(timerLengthKey, PersistentDataType.LONG,
                System.currentTimeMillis());
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void on(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        if (!Cache.instance.contains(player)) return;
        if (timer(player) == System.currentTimeMillis()) return;
        if (ignored(player)) return;

        if (player.isInWaterOrBubbleColumn() || !recentlyMovedPlayers.containsKey(player)) {
            Bukkit.getConsoleSender().sendMessage(
                    AntiAFK.mini.deserialize("Player <name> may be afk farming in a bubble column.")
                            .replaceText(b -> b.match("<name>").replacement(player.name())
                            ));

        }
    }

    public void on(AsyncChatEvent event) {
        if (recentlyMovedPlayers.containsKey(event.getPlayer())) return;
        if (Cache.instance.contains(event.getPlayer())) return;
        if (timer(event.getPlayer()) == System.currentTimeMillis()) return;
        if (ignored(event.getPlayer())) return;

        Bukkit.getConsoleSender().sendMessage(
                AntiAFK.mini.deserialize("Player <name> may be afk farming using a macro.")
                        .replaceText(b -> b.match("<name>").replacement(event.getPlayer().name()))
        );
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void on(PlayerInteractEvent event) {
        if (!Cache.instance.contains(event.getPlayer())) return;
        if (timer(event.getPlayer()) == System.currentTimeMillis()) return;
        if (ignored(event.getPlayer())) return;

        if (event.getPlayer().isInWaterOrBubbleColumn() || !recentlyMovedPlayers.containsKey(event.getPlayer())) {
            Bukkit.getConsoleSender().sendMessage(
                    AntiAFK.mini.deserialize("Player <name> may be afk farming in a bubble column.")
                            .replaceText(b -> b.match("<name>").replacement(event.getPlayer().name()))
            );
            return;
        }
        recentlyMovedPlayers.put(event.getPlayer(), System.currentTimeMillis());
        executor.schedule(() -> {
            recentlyMovedPlayers.remove(event.getPlayer());
        }, 30, TimeUnit.MINUTES);
        event.getPlayer().getPersistentDataContainer().set(timerLengthKey, PersistentDataType.LONG,
                System.currentTimeMillis());
    }
}
