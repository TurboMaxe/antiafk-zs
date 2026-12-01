package io.turbo.antiAFKZS;

import io.turbo.antiAFKZS.config.Config;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public final class AntiAFK extends JavaPlugin {
    private static AntiAFK instance;

    public AntiAFK() {
        instance = this;
    }

    public static AntiAFK getInstance() { return instance; }


    @Override
    public void onEnable() {
        Bukkit.getConsoleSender().sendMessage("Started AntiAFK 1.0.0");
        Config.i();
    }
}
