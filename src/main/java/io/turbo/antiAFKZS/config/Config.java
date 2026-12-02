package io.turbo.antiAFKZS.config;

import de.exlll.configlib.Comment;
import de.exlll.configlib.Configuration;
import de.exlll.configlib.NameFormatters;
import de.exlll.configlib.YamlConfigurationProperties;
import de.exlll.configlib.YamlConfigurations;
import io.turbo.antiAFKZS.AntiAFK;
import io.turbo.antiAFKZS.config.types.IgnoredPlayer;
import io.turbo.antiAFKZS.config.types.TimerLength;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Configuration
public class Config {
    private static Config instance;

    private static final String CONFIG_HEADER = """
            #########################################
            #               ANTI AFK                #
            #########################################
            """;

    private static final YamlConfigurationProperties PROPERTIES = YamlConfigurationProperties.newBuilder()
            .charset(StandardCharsets.UTF_8)
            .setNameFormatter(NameFormatters.LOWER_KEBAB_CASE)
            .header(CONFIG_HEADER).build();

   @Comment("What players should be ignored by the Anti-AFK thread.")
   public List<IgnoredPlayer> ignoredPlayers = List.of(new IgnoredPlayer("Notch"));

    @Comment("Max afk length before a player gets kicked.")
   public TimerLength afkLength = new TimerLength(1, TimeUnit.HOURS);

   public List<IgnoredPlayer> getIgnoredPlayers() {
        return ignoredPlayers;
    }

   public void save() {
        YamlConfigurations.save(new File(AntiAFK.getInstance().getDataFolder(), "config.yml").toPath(), Config.class, this);
   }

   public static void reload() {
        instance = YamlConfigurations.load(new File(AntiAFK.getInstance().getDataFolder(), "config.yml").toPath(), Config.class, PROPERTIES);
   }

   public static Config i() {
        if (instance != null) {
            return instance;
        }

        return instance = YamlConfigurations.update(new File(AntiAFK.getInstance().getDataFolder(), "config.yml").toPath(), Config.class, PROPERTIES);
   }
}
