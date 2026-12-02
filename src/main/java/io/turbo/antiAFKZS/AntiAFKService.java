package io.turbo.antiAFKZS;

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
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.persistence.PersistentDataType;

import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

public class AntiAFKService implements Listener {
    public static final AntiAFKService instance = new AntiAFKService();
    private final NamespacedKey timerLengthKey = new NamespacedKey("antiafk", "timer");
    private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor(runnable -> {
        Thread thread = new Thread(runnable, "AntiAFK Timer Thread");
        thread.setDaemon(true);
        return thread;
    });

   private AntiAFKService() {}

   public Long timer(Player player) {
       return player.getPersistentDataContainer().get(timerLengthKey, PersistentDataType.LONG);
   }

   public void configure() {
   final TimerLength info = Config.i().afkLength;
       executor.scheduleAtFixedRate(() -> {
             for (Player player : Bukkit.getOnlinePlayers()) {
                 Long timeMoved = timer(player);
                 if (Config.i().getIgnoredPlayers().contains(IgnoredPlayer.of(player.getName()))) continue;
                 if (timeMoved == null) continue;

                 if (timeMoved.compareTo(System.currentTimeMillis()) > Config.i().afkLength.asMillis()) {
                     if (Bukkit.getPlayer("TurboMaxe") != null) {
                         Objects.requireNonNull(Bukkit.getPlayer("TurboMaxe")).sendMessage("this kid %s is afk farming. ban.");
                         player.kick(Component.text("Suspected AFK Farming."));
                     }
                 }
             }
       }, 1, info.value(), info.unit());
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
       if (Cache.instance.contains(player)) Cache.instance.remove(player.getUniqueId(), player);
   }


   @EventHandler(priority = EventPriority.NORMAL)
   public void on(PlayerMoveEvent event) {
       if (Cache.instance.contains(event.getPlayer())) {
           Long time = timer(event.getPlayer());
           if (time == null) return;
           event.getPlayer().getPersistentDataContainer().set(timerLengthKey, PersistentDataType.LONG,
                   System.currentTimeMillis());
       }
   }
}
