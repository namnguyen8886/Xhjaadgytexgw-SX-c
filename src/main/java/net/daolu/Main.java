package net.daolu;

import co.aikar.commands.PaperCommandManager;
import net.daolu.commands.DaoLuCommand;
import net.daolu.data.QuanLyDuLieu;
import net.daolu.events.*;
import net.daolu.gui.LinhDongGUI;
import net.daolu.papi.DaoLuExpansion;
import net.daolu.task.MangThaiTask;
import org.bukkit.plugin.java.JavaPlugin;
import net.daolu.task.MangThaiTask;
public class Main extends JavaPlugin {
    private static Main instance;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        
        // 1. Load Data & Config
        QuanLyDuLieu.taiDuLieu(this);
        
        // 2. Commands
        PaperCommandManager manager = new PaperCommandManager(this);
        manager.registerCommand(new DaoLuCommand());

        // 3. Events
        getServer().getPluginManager().registerEvents(new DaoluKetNap(), this);
        getServer().getPluginManager().registerEvents(new ChonGioiTinh(), this);
        getServer().getPluginManager().registerEvents(new LinhDongGUI(), this);
        new MangThaiTask(this).runTaskTimer(this, 20L, 20L);
        // 4. Hook PAPI
        if (getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new DaoLuExpansion().register();
        }

        // 5. Task
        new MangThaiTask(this).runTaskTimer(this, 20L, 20L);
        
        getLogger().info("DaoLu Premium v4.0 Enabled!");
    }

    @Override
    public void onDisable() {
        QuanLyDuLieu.luuDuLieu(this);
    }
    public static Main getInstance() { return instance; }
}
