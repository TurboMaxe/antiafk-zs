package io.turbo.antiAFKZS.cache;

import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class Cache {
   public static final Cache instance = new Cache();
   private final Map<UUID, Player> players = new ConcurrentHashMap<>();

   public boolean contains(Player player) {
       return this.players.get(player.getUniqueId()) != null;
   }

   public List<Player> all() {
       return new ArrayList<>(players.values());
   }

   public void put(UUID key, Player player) {
       players.put(key, player);
   }

   public Player get(UUID key) {
       return players.get(key);
   }

   public void remove(UUID key, Player player) {
        players.remove(key, player);
   }
}
