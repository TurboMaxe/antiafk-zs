package io.turbo.antiAFKZS;

import io.turbo.antiAFKZS.command.CommandService;
import io.turbo.antiAFKZS.config.Config;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

public final class AntiAFK extends JavaPlugin {
    private static AntiAFK instance;
    public static MiniMessage mini = MiniMessage.miniMessage();

    public AntiAFK() {
        instance = this;
    }

    public static AntiAFK getInstance() {
        return instance;
    }


    @Override
    public void onEnable() {
        Bukkit.getConsoleSender().sendMessage("Started AntiAFK 1.0.0");
        CommandService.instance.configure();
        AntiAFKService service = AntiAFKService.instance;
        service.configure();
        Config.i().save();
        getServer().getPluginManager().registerEvents(service, this);
    }
}
