package net.daolu.data;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import net.daolu.function.SdlFunctions;
import net.daolu.object.LinhDong;
import java.io.File;
import java.util.*;

public class QuanLyDuLieu {
    private static File file;
    private static YamlConfiguration config;

    public static void taiDuLieu(JavaPlugin plugin) {
        if (!plugin.getDataFolder().exists()) plugin.getDataFolder().mkdirs();
        file = new File(plugin.getDataFolder(), "data.yml");
        if (!file.exists()) { try { file.createNewFile(); } catch (Exception e) { e.printStackTrace(); } }

        config = YamlConfiguration.loadConfiguration(file);
        
        // Load Đạo Lữ
        if (config.contains("users")) {
            for (String uuidStr : config.getConfigurationSection("users").getKeys(false)) {
                UUID id = UUID.fromString(uuidStr);
                SdlFunctions.soLuong.put(id, config.getInt("users." + uuidStr + ".amount"));
                SdlFunctions.tenDaoLu.put(id, config.getString("users." + uuidStr + ".names"));
            }
        }
        // Load Con Cái
        if (config.contains("children")) {
            for (String uuidStr : config.getConfigurationSection("children").getKeys(false)) {
                UUID id = UUID.fromString(uuidStr);
                List<String> rawList = config.getStringList("children." + uuidStr);
                List<LinhDong> conList = new ArrayList<>();
                for (String raw : rawList) conList.add(new LinhDong(raw, true));
                SdlFunctions.khoLinhDong.put(id, conList);
            }
        }
    }

    public static void luuDuLieu(JavaPlugin plugin) {
        for (UUID id : SdlFunctions.soLuong.keySet()) {
            config.set("users." + id + ".amount", SdlFunctions.soLuong.get(id));
            config.set("users." + id + ".names", SdlFunctions.tenDaoLu.get(id));
        }
        for (UUID id : SdlFunctions.khoLinhDong.keySet()) {
            List<String> rawList = new ArrayList<>();
            for (LinhDong con : SdlFunctions.khoLinhDong.get(id)) rawList.add(con.toData());
            config.set("children." + id, rawList);
        }
        try { config.save(file); } catch (Exception e) { e.printStackTrace(); }
    }
}
